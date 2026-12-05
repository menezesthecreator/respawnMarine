package br.com.respawnmarine.dto.response;

import java.time.LocalDateTime;

public record ComentarioResponse(Long id, Long autorId, String autorNome, String texto,
                                 LocalDateTime data, boolean podeExcluir, boolean podeEditar) {}
