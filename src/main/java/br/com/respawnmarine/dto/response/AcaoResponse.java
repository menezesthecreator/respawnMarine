package br.com.respawnmarine.dto.response;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.List;
import br.com.respawnmarine.model.*;
import br.com.respawnmarine.model.enums.*;

public record AcaoResponse(Long id, String local, LocalDate data, LocalTime horario, StatusAcao status,
                           Long criadorId, Long responsavelAtualId, int quantidadeParticipantes,
                           int grupoMinimo, boolean grupoMinimoAtingido,
                           List<ParticipanteResponse> participantes) {}
