package br.com.respawnmarine.dto.response;

import br.com.respawnmarine.model.Transferencia;
import br.com.respawnmarine.model.enums.StatusTransferencia;

import java.time.LocalDateTime;

public record TransferenciaResponse(Long id, Long acaoId, String acaoLocal,
                                    Long responsavelAnteriorId, String responsavelAnteriorNome,
                                    Long novoResponsavelId, StatusTransferencia status,
                                    LocalDateTime dataSolicitacao) {
    public static TransferenciaResponse de(Transferencia t) {
        return new TransferenciaResponse(t.getId(), t.getAcao().getId(), t.getAcao().getLocal(),
                t.getResponsavelAnterior().getId(), t.getResponsavelAnterior().getNome(),
                t.getNovoResponsavel().getId(), t.getStatus(), t.getDataSolicitacao());
    }
}
