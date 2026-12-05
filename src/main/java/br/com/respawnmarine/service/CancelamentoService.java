package br.com.respawnmarine.service;

import br.com.respawnmarine.model.*;
import br.com.respawnmarine.model.enums.*;
import br.com.respawnmarine.dto.response.CancelamentoDetalheResponse;
import br.com.respawnmarine.dto.response.CancelamentoResponse;
import br.com.respawnmarine.exception.ApiException;
import br.com.respawnmarine.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * RF06. Regras:
 *  - até 3 interessados: oferecer transferência antes de cancelar;
 *  - mais de 3: votação (MANTER x CANCELAR); empate => ação continua e inicia transferência;
 *  - se ninguém aceitar a responsabilidade, a ação é cancelada.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class CancelamentoService {

    public static final int LIMITE_PARA_VOTACAO = 3;
    private static final List<StatusSolicitacao> EM_ANDAMENTO =
            List.of(StatusSolicitacao.EM_TRANSFERENCIA, StatusSolicitacao.EM_VOTACAO);

    private final SolicitacaoCancelamentoRepository solicitacoes;
    private final VotoRepository votos;
    private final TransferenciaRepository transferencias;
    private final AcaoService acaoService;

    public CancelamentoResponse solicitar(Usuario solicitante, Long acaoId, String motivo) {
        AcaoLimpeza a = acaoService.buscarEntidade(acaoId);
        if (!acaoService.aberta(a)) throw ApiException.regra("A ação não está ativa");
        if (!a.getResponsavelAtual().getId().equals(solicitante.getId())) {
            throw ApiException.proibido("Somente o responsável atual pode solicitar o cancelamento");
        }
        if (solicitacoes.findFirstByAcaoIdAndStatusIn(acaoId, EM_ANDAMENTO).isPresent()) {
            throw ApiException.conflito("Já existe uma solicitação em andamento para esta ação");
        }
        int interessados = acaoService.participantesAtivos(a).size();

        SolicitacaoCancelamento s = new SolicitacaoCancelamento();
        s.setAcao(a);
        s.setSolicitante(solicitante);
        s.setMotivo(motivo.trim());
        if (interessados <= LIMITE_PARA_VOTACAO) {
            s.setTipoDecisao(TipoDecisao.TRANSFERENCIA);
            s.setStatus(StatusSolicitacao.EM_TRANSFERENCIA);
            solicitacoes.save(s);
            if (interessados <= 1) {            // não há ninguém para assumir
                cancelar(s);
            }
        } else {
            s.setTipoDecisao(TipoDecisao.VOTACAO);
            s.setStatus(StatusSolicitacao.EM_VOTACAO);
            solicitacoes.save(s);
        }
        return CancelamentoResponse.de(s);
    }

    public CancelamentoResponse votar(Usuario usuario, Long solicitacaoId, DecisaoVoto decisao) {
        SolicitacaoCancelamento s = buscar(solicitacaoId);
        if (s.getStatus() != StatusSolicitacao.EM_VOTACAO) throw ApiException.regra("A votação não está aberta");
        if (!acaoService.participaAtivamente(usuario.getId(), s.getAcao().getId())) {
            throw ApiException.proibido("Somente participantes da ação podem votar");
        }
        if (votos.existsBySolicitacaoIdAndUsuarioId(solicitacaoId, usuario.getId())) {
            throw ApiException.conflito("Você já votou nesta solicitação");
        }
        Voto v = new Voto();
        v.setSolicitacao(s);
        v.setUsuario(usuario);
        v.setDecisao(decisao);
        votos.save(v);

        if (votos.countBySolicitacaoId(solicitacaoId) >= acaoService.participantesAtivos(s.getAcao()).size()) {
            apurar(s);
        }
        return CancelamentoResponse.de(s);
    }

    /** Sem prazo definido no documento: o responsável pode encerrar a votação antecipadamente. */
    public CancelamentoResponse apurarManualmente(Usuario usuario, Long solicitacaoId) {
        SolicitacaoCancelamento s = buscar(solicitacaoId);
        if (!s.getAcao().getResponsavelAtual().getId().equals(usuario.getId())) {
            throw ApiException.proibido("Somente o responsável atual pode encerrar a votação");
        }
        if (s.getStatus() != StatusSolicitacao.EM_VOTACAO) throw ApiException.regra("A votação não está aberta");
        if (votos.countBySolicitacaoId(solicitacaoId) == 0) throw ApiException.regra("Nenhum voto registrado");
        apurar(s);
        return CancelamentoResponse.de(s);
    }

    private void apurar(SolicitacaoCancelamento s) {
        long manter = votos.countBySolicitacaoIdAndDecisao(s.getId(), DecisaoVoto.MANTER);
        long cancelar = votos.countBySolicitacaoIdAndDecisao(s.getId(), DecisaoVoto.CANCELAR);
        if (manter > cancelar) {
            s.setStatus(StatusSolicitacao.ACAO_MANTIDA);
        } else if (cancelar > manter) {
            cancelar(s);
        } else {                                   // empate: continua e inicia transferência
            s.setStatus(StatusSolicitacao.EM_TRANSFERENCIA);
        }
    }

    /** Última solicitação da ação, com contagem de votos (para a tela de detalhes). */
    @Transactional(readOnly = true)
    public Optional<CancelamentoDetalheResponse> detalhe(Usuario usuario, Long acaoId) {
        return solicitacoes.findFirstByAcaoIdOrderByIdDesc(acaoId).map(s -> new CancelamentoDetalheResponse(
                s.getId(), acaoId, s.getTipoDecisao(), s.getStatus(), s.getMotivo(),
                votos.countBySolicitacaoIdAndDecisao(s.getId(), DecisaoVoto.MANTER),
                votos.countBySolicitacaoIdAndDecisao(s.getId(), DecisaoVoto.CANCELAR),
                acaoService.participantesAtivos(s.getAcao()).size(),
                votos.existsBySolicitacaoIdAndUsuarioId(s.getId(), usuario.getId())));
    }

    // ---- chamados pelo TransferenciaService ----
    public void aoAceitarTransferencia(AcaoLimpeza a) {
        solicitacoes.findFirstByAcaoIdAndStatusIn(a.getId(), List.of(StatusSolicitacao.EM_TRANSFERENCIA))
                .ifPresent(s -> s.setStatus(StatusSolicitacao.ACAO_MANTIDA));
    }

    /** Se todos os elegíveis já recusaram e não há oferta pendente, a ação é cancelada. */
    public void aoRecusarTransferencia(AcaoLimpeza a) {
        solicitacoes.findFirstByAcaoIdAndStatusIn(a.getId(), List.of(StatusSolicitacao.EM_TRANSFERENCIA))
                .ifPresent(s -> {
                    List<Transferencia> ofertas = transferencias.findByAcaoId(a.getId()).stream()
                            .filter(t -> !t.getDataSolicitacao().isBefore(s.getDataSolicitacao())).toList();
                    if (ofertas.stream().anyMatch(t -> t.getStatus() == StatusTransferencia.PENDENTE)) return;
                    Set<Long> ofertados = ofertas.stream().map(t -> t.getNovoResponsavel().getId())
                            .collect(Collectors.toSet());
                    boolean todosRecusaram = acaoService.participantesAtivos(a).stream()
                            .map(p -> p.getUsuario().getId())
                            .filter(id -> !id.equals(a.getResponsavelAtual().getId()))
                            .allMatch(ofertados::contains);
                    if (todosRecusaram) cancelar(s);
                });
    }

    private void cancelar(SolicitacaoCancelamento s) {
        s.setStatus(StatusSolicitacao.ACAO_CANCELADA);
        s.getAcao().setStatus(StatusAcao.CANCELADA);
    }

    private SolicitacaoCancelamento buscar(Long id) {
        return solicitacoes.findById(id)
                .orElseThrow(() -> ApiException.naoEncontrado("Solicitação não encontrada"));
    }
}
