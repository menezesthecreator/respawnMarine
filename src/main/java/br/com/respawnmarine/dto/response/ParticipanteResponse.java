package br.com.respawnmarine.dto.response;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.List;
import br.com.respawnmarine.model.*;
import br.com.respawnmarine.model.enums.*;

public record ParticipanteResponse(Long usuarioId, String nome) {}
