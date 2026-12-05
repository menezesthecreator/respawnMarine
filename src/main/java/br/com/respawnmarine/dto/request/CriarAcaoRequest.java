package br.com.respawnmarine.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.List;
import br.com.respawnmarine.model.*;
import br.com.respawnmarine.model.enums.*;

public record CriarAcaoRequest(
        @NotBlank String local,
        @NotNull @FutureOrPresent LocalDate data,
        @NotNull LocalTime horario) {}
