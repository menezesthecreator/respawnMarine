package br.com.respawnmarine.dto.request;

import jakarta.validation.constraints.Size;

public record LegendaRequest(@Size(max = 1000, message = "máximo de 1000 caracteres") String legenda) {}
