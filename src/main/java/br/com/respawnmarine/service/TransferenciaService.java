package br.com.respawnmarine.service;

import br.com.respawnmarine.model.*;
import br.com.respawnmarine.model.enums.*;
import br.com.respawnmarine.dto.response.TransferenciaResponse;
import br.com.respawnmarine.exception.ApiException;
import br.com.respawnmarine.repository.TransferenciaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TransferenciaService {

    private final TransferenciaRepository transferencias;
    private final AcaoService acaoService;
    private final UsuarioService usuarioService;
    private final CancelamentoService cancelamentoService;

    /** RF05 (correção #2): quem pode transferir é sempre o RESPONSÁVEL ATUAL. */
    public TransferenciaResponse solicitar(Usuario solicitante, Long acaoId, Long novoResponsavelId) {
        AcaoLimpeza a = acaoService.buscarEntidade(acaoId);
        if (!acaoService.aberta(a)) throw ApiException.regra("A ação não está ativa");
        if (!a.getResponsavelAtual().getId().equals(solicitante.getId())) {
            throw ApiException.proibido("Somente o responsável atual pode transferir a responsabilidade");
        }
        if (novoResponsavelId.equals(solicitante.getId())) {
            throw ApiException.regra("O novo responsável deve ser diferente do responsável atual");
        }
        if (!acaoService.participaAtivamente(novoResponsavelId, acaoId)) {
            throw ApiException.regra("O novo responsável precisa estar inscrito na ação");
        }
        if (transferencias.existsByAcaoIdAndStatus(acaoId, StatusTransferencia.PENDENTE)) {
            throw ApiException.conflito("Já existe uma oferta de transferência pendente para esta ação");
        }
        Transferencia t = new Transferencia();
        t.setAcao(a);
        t.setResponsavelAnterior(solicitante);
        t.setNovoResponsavel(usuarioService.buscar(novoResponsavelId));
        return TransferenciaResponse.de(transferencias.save(t));
    }

    public TransferenciaResponse aceitar(Usuario usuario, Long transferenciaId) {
        Transferencia t = pendenteDoUsuario(usuario, transferenciaId);
        AcaoLimpeza a = t.getAcao();
        if (!acaoService.participaAtivamente(usuario.getId(), a.getId())) {
            throw ApiException.regra("Você não está mais inscrito nesta ação");
        }
        a.setResponsavelAtual(usuario);          // histórico preservado na própria tabela de transferências
        t.setStatus(StatusTransferencia.ACEITA);
        cancelamentoService.aoAceitarTransferencia(a);
        return TransferenciaResponse.de(t);
    }

    public TransferenciaResponse recusar(Usuario usuario, Long transferenciaId) {
        Transferencia t = pendenteDoUsuario(usuario, transferenciaId);
        t.setStatus(StatusTransferencia.RECUSADA);
        transferencias.flush();
        cancelamentoService.aoRecusarTransferencia(t.getAcao());
        return TransferenciaResponse.de(t);
    }

    /** Ofertas de responsabilidade aguardando resposta do usuário. */
    @Transactional(readOnly = true)
    public List<TransferenciaResponse> pendentesDo(Usuario usuario) {
        return transferencias.findByNovoResponsavelIdAndStatus(usuario.getId(), StatusTransferencia.PENDENTE)
                .stream().map(TransferenciaResponse::de).toList();
    }

    private Transferencia pendenteDoUsuario(Usuario usuario, Long id) {
        Transferencia t = transferencias.findById(id)
                .orElseThrow(() -> ApiException.naoEncontrado("Transferência não encontrada"));
        if (!t.getNovoResponsavel().getId().equals(usuario.getId())) {
            throw ApiException.proibido("Esta oferta não é para você");
        }
        if (t.getStatus() != StatusTransferencia.PENDENTE) {
            throw ApiException.regra("Esta oferta já foi respondida");
        }
        return t;
    }
}
