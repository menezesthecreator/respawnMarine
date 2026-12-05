package br.com.respawnmarine.service;

import br.com.respawnmarine.model.*;
import br.com.respawnmarine.model.enums.*;
import br.com.respawnmarine.dto.response.ConfirmacaoResponse;
import br.com.respawnmarine.estrutura.FilaEncadeada;
import br.com.respawnmarine.exception.ApiException;
import br.com.respawnmarine.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

/** RF07: confirmação de participação por foto privada (3 tentativas, validação automática + manual). */
@Service
@RequiredArgsConstructor
@Transactional
public class ConfirmacaoService {

    public static final int MAX_TENTATIVAS = 3;

    private final ConfirmacaoRepository confirmacoes;
    private final ParticipacaoRepository participacoes;
    private final AcaoService acaoService;
    private final GamificacaoService gamificacao;
    private final ArmazenamentoService armazenamento;

    @Value("${respawn.confirmacao.janela-dias:7}")
    private int janelaDias;

    public ConfirmacaoResponse enviar(Usuario usuario, Long acaoId, MultipartFile foto) {
        AcaoLimpeza a = acaoService.buscarEntidade(acaoId);
        if (a.getStatus() != StatusAcao.CONCLUIDA) {
            throw ApiException.regra("A confirmação só é liberada depois que a ação for concluída");
        }
        if (LocalDate.now().isAfter(a.getData().plusDays(janelaDias))) {
            throw ApiException.regra("O prazo de " + janelaDias + " dias para confirmar já terminou");
        }
        Participacao p = participacoes.findByUsuarioIdAndAcaoId(usuario.getId(), acaoId)
                .filter(x -> x.getStatus() == StatusParticipacao.ATIVA)
                .orElseThrow(() -> ApiException.regra("Você não está inscrito nesta ação"));

        // Correção #7: cada reenvio é um novo registro; o histórico é preservado.
        List<Confirmacao> historico = confirmacoes.findByParticipacaoIdOrderByTentativaAsc(p.getId());
        if (historico.stream().anyMatch(c -> c.getStatus() == StatusValidacao.APROVADA)) {
            throw ApiException.conflito("Sua participação já foi aprovada");
        }
        if (historico.stream().anyMatch(c -> c.getStatus() == StatusValidacao.PENDENTE_MANUAL)) {
            throw ApiException.regra("Aguarde a análise manual do envio anterior");
        }
        if (historico.size() >= MAX_TENTATIVAS) {
            throw ApiException.regra("Limite de " + MAX_TENTATIVAS + " tentativas atingido");
        }

        armazenamento.validar(foto);   // formato/tamanho inválidos NÃO consomem tentativa
        String hash = armazenamento.sha256(foto);

        Confirmacao c = new Confirmacao();
        c.setParticipacao(p);
        c.setTentativa(historico.size() + 1);
        c.setHashFoto(hash);
        c.setCaminhoFoto(armazenamento.salvar(foto, "privado"));

        // Validação automática (heurísticas simples, a refinar com o cliente):
        boolean mesmaFotoReenviada = historico.stream().anyMatch(h -> hash.equals(h.getHashFoto()));
        boolean fotoDeOutroUsuario = confirmacoes.existsByHashFotoAndParticipacaoUsuarioIdNot(hash, usuario.getId());
        if (mesmaFotoReenviada) {
            c.setStatus(StatusValidacao.REJEITADA);
            c.setMotivoRejeicao("Esta foto já foi enviada em uma tentativa anterior");
        } else if (fotoDeOutroUsuario) {
            c.setStatus(StatusValidacao.PENDENTE_MANUAL);   // suspeita: segue para um moderador
        } else {
            c.setStatus(StatusValidacao.APROVADA);
        }
        confirmacoes.save(c);
        if (c.getStatus() == StatusValidacao.APROVADA) {
            gamificacao.atribuirEstrelas(usuario, a);
        }
        return resposta(c);
    }

    /** Correção #4: revisor é moderador ou responsável da ação, e nunca o próprio participante. */
    public ConfirmacaoResponse revisar(Usuario revisor, Long confirmacaoId, boolean aprovar, String motivo) {
        Confirmacao c = confirmacoes.findById(confirmacaoId)
                .orElseThrow(() -> ApiException.naoEncontrado("Confirmação não encontrada"));
        if (c.getStatus() != StatusValidacao.PENDENTE_MANUAL) {
            throw ApiException.regra("Esta confirmação não está aguardando análise manual");
        }
        AcaoLimpeza a = c.getParticipacao().getAcao();
        Usuario autor = c.getParticipacao().getUsuario();
        boolean moderador = revisor.getPerfil() == PerfilUsuario.MODERADOR;
        boolean responsavel = a.getResponsavelAtual().getId().equals(revisor.getId());
        if (!moderador && !responsavel) throw ApiException.proibido("Você não pode analisar esta confirmação");
        if (autor.getId().equals(revisor.getId())) {
            throw ApiException.proibido("Não é permitido validar a própria participação");
        }
        c.setRevisor(revisor);
        if (aprovar) {
            c.setStatus(StatusValidacao.APROVADA);
            gamificacao.atribuirEstrelas(autor, a);
        } else {
            if (motivo == null || motivo.isBlank()) throw ApiException.regra("Informe o motivo da rejeição");
            c.setStatus(StatusValidacao.REJEITADA);
            c.setMotivoRejeicao(motivo.trim());
        }
        return resposta(c);
    }

    /** Pendentes na ordem da fila: quem enviou primeiro aparece primeiro. */
    @Transactional(readOnly = true)
    public List<ConfirmacaoResponse> pendentes(Usuario revisor) {
        return montarFila(revisor).paraLista().stream().map(this::resposta).toList();
    }

    /** Primeira da fila de análise (só olha, não tira). */
    @Transactional(readOnly = true)
    public ConfirmacaoResponse proximaDaFila(Usuario revisor) {
        FilaEncadeada<Confirmacao> fila = montarFila(revisor);
        if (fila.estaVazia()) throw ApiException.naoEncontrado("Não há confirmações aguardando análise");
        return resposta(fila.espiar());
    }

    /** Tira a primeira da fila (desenfileirar) e aplica a revisão nela. */
    public ConfirmacaoResponse revisarProxima(Usuario revisor, boolean aprovar, String motivo) {
        FilaEncadeada<Confirmacao> fila = montarFila(revisor);
        if (fila.estaVazia()) throw ApiException.naoEncontrado("Não há confirmações aguardando análise");
        Confirmacao primeira = fila.desenfileirar();
        return revisar(revisor, primeira.getId(), aprovar, motivo);
    }

    /**
     * Monta a fila FIFO de análises manuais que este revisor pode ver. A fila é reconstruída do
     * banco (por data de envio) a cada chamada, então continua certa mesmo se a aplicação reiniciar.
     */
    private FilaEncadeada<Confirmacao> montarFila(Usuario revisor) {
        boolean moderador = revisor.getPerfil() == PerfilUsuario.MODERADOR;
        FilaEncadeada<Confirmacao> fila = new FilaEncadeada<>();
        confirmacoes.findByStatusOrderByDataEnvioAsc(StatusValidacao.PENDENTE_MANUAL).stream()
                .filter(c -> !c.getParticipacao().getUsuario().getId().equals(revisor.getId()))
                .filter(c -> moderador
                        || c.getParticipacao().getAcao().getResponsavelAtual().getId().equals(revisor.getId()))
                .forEach(fila::enfileirar);
        return fila;
    }

    /** Foto privada: só o dono, um moderador ou o responsável da ação. */
    @Transactional(readOnly = true)
    public Resource carregarFoto(Usuario usuario, Long confirmacaoId) {
        Confirmacao c = confirmacoes.findById(confirmacaoId)
                .orElseThrow(() -> ApiException.naoEncontrado("Confirmação não encontrada"));
        boolean dono = c.getParticipacao().getUsuario().getId().equals(usuario.getId());
        boolean moderador = usuario.getPerfil() == PerfilUsuario.MODERADOR;
        boolean responsavel = c.getParticipacao().getAcao().getResponsavelAtual().getId().equals(usuario.getId());
        if (!dono && !moderador && !responsavel) throw ApiException.proibido("Foto privada");
        return armazenamento.carregar(c.getCaminhoFoto());
    }

    /** Histórico de tentativas do próprio usuário nesta ação. */
    @Transactional(readOnly = true)
    public List<ConfirmacaoResponse> minhas(Usuario usuario, Long acaoId) {
        return participacoes.findByUsuarioIdAndAcaoId(usuario.getId(), acaoId)
                .map(p -> confirmacoes.findByParticipacaoIdOrderByTentativaAsc(p.getId())
                        .stream().map(this::resposta).toList())
                .orElse(List.of());
    }

    private ConfirmacaoResponse resposta(Confirmacao c) {
        long usadas = confirmacoes.countByParticipacaoId(c.getParticipacao().getId());
        AcaoLimpeza a = c.getParticipacao().getAcao();
        return new ConfirmacaoResponse(c.getId(), a.getId(), a.getLocal(),
                c.getParticipacao().getUsuario().getNome(), c.getTentativa(),
                Math.max(0, MAX_TENTATIVAS - usadas), c.getStatus(), c.getMotivoRejeicao(), c.getDataEnvio());
    }
}
