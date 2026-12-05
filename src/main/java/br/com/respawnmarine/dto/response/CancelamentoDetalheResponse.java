package br.com.respawnmarine.dto.response;

import br.com.respawnmarine.model.enums.StatusSolicitacao;
import br.com.respawnmarine.model.enums.TipoDecisao;

/** Situação da última solicitação de cancelamento de uma ação (usada pela tela de detalhes). */
public record CancelamentoDetalheResponse(Long id, Long acaoId, TipoDecisao tipoDecisao,
                                          StatusSolicitacao status, String motivo,
                                          long votosManter, long votosCancelar,
                                          int totalParticipantes, boolean jaVotei) {}
