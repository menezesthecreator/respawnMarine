package br.com.respawnmarine.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.List;
import br.com.respawnmarine.model.*;
import br.com.respawnmarine.model.enums.*;

public record CadastroUsuarioRequest(
        @NotBlank String nome,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, message = "deve ter no mínimo 8 caracteres") String senha) {}
