package br.com.respawnmarine.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ComentarioRequest(
        @NotBlank(message = "escreva o comentário") @Size(max = 500, message = "máximo de 500 caracteres") String texto) {}
