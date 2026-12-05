package br.com.respawnmarine.dto.response;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.List;
import br.com.respawnmarine.model.*;
import br.com.respawnmarine.model.enums.*;

public record CancelamentoResponse(Long id, Long acaoId, TipoDecisao tipoDecisao,
                                   StatusSolicitacao status, String motivo) {
    public static CancelamentoResponse de(SolicitacaoCancelamento s) {
        return new CancelamentoResponse(s.getId(), s.getAcao().getId(), s.getTipoDecisao(),
                s.getStatus(), s.getMotivo());
    }
}
