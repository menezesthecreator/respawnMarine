package br.com.respawnmarine.dto.response;

import br.com.respawnmarine.model.enums.StatusValidacao;

import java.time.LocalDateTime;

public record ConfirmacaoResponse(Long id, Long acaoId, String acaoLocal, String participanteNome,
                                  int tentativa, long tentativasRestantes, StatusValidacao status,
                                  String motivoRejeicao, LocalDateTime dataEnvio) {}
