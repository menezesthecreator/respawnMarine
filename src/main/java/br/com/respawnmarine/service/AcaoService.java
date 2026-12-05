package br.com.respawnmarine.service;

import br.com.respawnmarine.model.*;
import br.com.respawnmarine.model.enums.*;
import br.com.respawnmarine.dto.request.*;
import br.com.respawnmarine.dto.response.*;
import br.com.respawnmarine.estrutura.BuscaBinaria;
import br.com.respawnmarine.estrutura.Ordenacao;
import br.com.respawnmarine.exception.ApiException;
import br.com.respawnmarine.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class AcaoService {

    public static final int GRUPO_MINIMO = 2;

    private final AcaoRepository acoes;
    private final ParticipacaoRepository participacoes;

    /** RF02: o criador vira responsável e participante (correção: Participacao criada automaticamente). */
    public AcaoResponse criar(Usuario criador, CriarAcaoRequest r) {
        if (r.data().isBefore(LocalDate.now())) throw ApiException.regra("A data deve ser hoje ou futura");
        AcaoLimpeza a = new AcaoLimpeza();
        a.setCriador(criador);
        a.setResponsavelAtual(criador);
        a.setLocal(r.local().trim());
        a.setData(r.data());
        a.setHorario(r.horario());
        a.setStatus(StatusAcao.ABERTA);
        acoes.save(a);
        participacoes.save(novaParticipacao(criador, a));
        atualizarGrupoMinimo(a);
        return resposta(a);
    }

    /** RF03 */
    public AcaoResponse demonstrarInteresse(Usuario usuario, Long acaoId) {
        AcaoLimpeza a = buscarEntidade(acaoId);
        if (!aberta(a)) throw ApiException.regra("A ação não está aberta para novos interessados");
        if (a.getData().isBefore(LocalDate.now())) throw ApiException.regra("A data da ação já passou");

        Optional<Participacao> existente = participacoes.findByUsuarioIdAndAcaoId(usuario.getId(), acaoId);
        if (existente.isPresent()) {
            Participacao p = existente.get();
            if (p.getStatus() == StatusParticipacao.ATIVA) {
                throw ApiException.conflito("Você já demonstrou interesse nesta ação");
            }
            p.setStatus(StatusParticipacao.ATIVA); // reativa em vez de duplicar
        } else {
            participacoes.save(novaParticipacao(usuario, a));
        }
        atualizarGrupoMinimo(a);
        return resposta(a);
    }

    public AcaoResponse sairDaAcao(Usuario usuario, Long acaoId) {
        AcaoLimpeza a = buscarEntidade(acaoId);
        Participacao p = participacoes.findByUsuarioIdAndAcaoId(usuario.getId(), acaoId)
                .filter(x -> x.getStatus() == StatusParticipacao.ATIVA)
                .orElseThrow(() -> ApiException.regra("Você não participa desta ação"));
        if (a.getResponsavelAtual().getId().equals(usuario.getId())) {
            throw ApiException.regra("O responsável deve transferir a responsabilidade ou solicitar cancelamento antes de sair");
        }
        p.setStatus(StatusParticipacao.CANCELADA);
        participacoes.flush();
        atualizarGrupoMinimo(a);
        return resposta(a);
    }

    /** Correção (ciclo de vida): só o responsável encerra a ação, depois da data, com grupo mínimo atingido. */
    public AcaoResponse concluir(Usuario usuario, Long acaoId) {
        AcaoLimpeza a = buscarEntidade(acaoId);
        if (!a.getResponsavelAtual().getId().equals(usuario.getId())) {
            throw ApiException.proibido("Somente o responsável pode concluir a ação");
        }
        if (a.getStatus() != StatusAcao.GRUPO_MINIMO_ATINGIDO) {
            throw ApiException.regra("A ação precisa estar com o grupo mínimo atingido para ser concluída");
        }
        if (a.getData().isAfter(LocalDate.now())) {
            throw ApiException.regra("A ação só pode ser concluída a partir da data marcada");
        }
        a.setStatus(StatusAcao.CONCLUIDA);
        return resposta(a);
    }

    /** PUT: o responsável atual edita local, data e horário (reaproveita o CriarAcaoRequest). */
    public AcaoResponse editar(Usuario usuario, Long acaoId, CriarAcaoRequest r) {
        AcaoLimpeza a = buscarEntidade(acaoId);
        if (!a.getResponsavelAtual().getId().equals(usuario.getId())) {
            throw ApiException.proibido("Somente o responsável pode editar a ação");
        }
        if (a.getStatus() == StatusAcao.CONCLUIDA || a.getStatus() == StatusAcao.CANCELADA) {
            throw ApiException.regra("Uma ação concluída ou cancelada não pode ser editada");
        }
        if (r.data().isBefore(LocalDate.now())) throw ApiException.regra("A data deve ser hoje ou futura");
        a.setLocal(r.local().trim());
        a.setData(r.data());
        a.setHorario(r.horario());
        return resposta(a);
    }

    /** RF04 */
    public void atualizarGrupoMinimo(AcaoLimpeza a) {
        int total = participantesAtivos(a).size();
        if (a.getStatus() == StatusAcao.ABERTA && total >= GRUPO_MINIMO) {
            a.setStatus(StatusAcao.GRUPO_MINIMO_ATINGIDO);
        } else if (a.getStatus() == StatusAcao.GRUPO_MINIMO_ATINGIDO && total < GRUPO_MINIMO) {
            a.setStatus(StatusAcao.ABERTA);
        }
    }

    @Transactional(readOnly = true)
    public List<AcaoResponse> listarAbertas() {
        return acoes.findByStatusInOrderByDataAscHorarioAsc(
                List.of(StatusAcao.ABERTA, StatusAcao.GRUPO_MINIMO_ATINGIDO)).stream().map(this::resposta).toList();
    }

    /** Ações abertas ordenadas por Merge Sort. Critério: data (padrão), local ou participantes. */
    @Transactional(readOnly = true)
    public List<AcaoResponse> listarOrdenadas(String por) {
        return Ordenacao.mergeSort(listarAbertas(), criterio(por));
    }

    /** Busca binária por local (sem diferenciar maiúsculas): ordena por local e busca na lista ordenada. */
    @Transactional(readOnly = true)
    public List<AcaoResponse> buscarPorLocal(String local) {
        if (local == null || local.isBlank()) throw ApiException.regra("Informe o local da busca");
        List<AcaoResponse> ordenadas = Ordenacao.mergeSort(listarAbertas(),
                Comparator.comparing(AcaoResponse::local, String.CASE_INSENSITIVE_ORDER));
        return BuscaBinaria.buscarTodos(ordenadas, local.trim(), AcaoResponse::local, String.CASE_INSENSITIVE_ORDER);
    }

    private Comparator<AcaoResponse> criterio(String por) {
        if (por == null || por.isBlank() || por.equalsIgnoreCase("data")) {
            return Comparator.comparing(AcaoResponse::data).thenComparing(AcaoResponse::horario);
        }
        if (por.equalsIgnoreCase("local")) {
            return Comparator.comparing(AcaoResponse::local, String.CASE_INSENSITIVE_ORDER);
        }
        if (por.equalsIgnoreCase("participantes")) {
            return Comparator.comparingInt(AcaoResponse::quantidadeParticipantes).reversed();
        }
        throw ApiException.regra("Critério inválido. Use: data, local ou participantes");
    }

    /** Ações em que o usuário participa (qualquer status), da mais recente para a mais antiga. */
    @Transactional(readOnly = true)
    public List<AcaoResponse> listarMinhas(Usuario usuario) {
        return participacoes.findByUsuarioIdAndStatus(usuario.getId(), StatusParticipacao.ATIVA).stream()
                .map(Participacao::getAcao)
                .sorted(Comparator.comparing(AcaoLimpeza::getData).reversed())
                .map(this::resposta).toList();
    }

    @Transactional(readOnly = true)
    public AcaoResponse detalhar(Long id) {
        return resposta(buscarEntidade(id));
    }

    // ---- auxiliares usados por outros serviços ----
    @Transactional(readOnly = true)
    public AcaoLimpeza buscarEntidade(Long id) {
        return acoes.findById(id).orElseThrow(() -> ApiException.naoEncontrado("Ação não encontrada"));
    }

    @Transactional(readOnly = true)
    public List<Participacao> participantesAtivos(AcaoLimpeza a) {
        return participacoes.findByAcaoIdAndStatus(a.getId(), StatusParticipacao.ATIVA);
    }

    @Transactional(readOnly = true)
    public boolean participaAtivamente(Long usuarioId, Long acaoId) {
        return participacoes.findByUsuarioIdAndAcaoId(usuarioId, acaoId)
                .filter(p -> p.getStatus() == StatusParticipacao.ATIVA).isPresent();
    }

    public boolean aberta(AcaoLimpeza a) {
        return a.getStatus() == StatusAcao.ABERTA || a.getStatus() == StatusAcao.GRUPO_MINIMO_ATINGIDO;
    }

    @Transactional(readOnly = true)
    public AcaoResponse resposta(AcaoLimpeza a) {
        List<ParticipanteResponse> ps = participantesAtivos(a).stream()
                .map(p -> new ParticipanteResponse(p.getUsuario().getId(), p.getUsuario().getNome())).toList();
        return new AcaoResponse(a.getId(), a.getLocal(), a.getData(), a.getHorario(), a.getStatus(),
                a.getCriador().getId(), a.getResponsavelAtual().getId(), ps.size(), GRUPO_MINIMO,
                ps.size() >= GRUPO_MINIMO, ps);
    }

    private Participacao novaParticipacao(Usuario u, AcaoLimpeza a) {
        Participacao p = new Participacao();
        p.setUsuario(u);
        p.setAcao(a);
        return p;
    }
}
