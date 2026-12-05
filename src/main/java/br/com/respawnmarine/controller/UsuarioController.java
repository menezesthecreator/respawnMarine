package br.com.respawnmarine.controller;

import br.com.respawnmarine.dto.request.*;
import br.com.respawnmarine.dto.response.*;
import br.com.respawnmarine.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarios;
    private final GamificacaoService gamificacao;

    /** Tela 1: cadastro (público). O login é o próprio HTTP Basic com e-mail e senha. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse cadastrar(@Valid @RequestBody CadastroUsuarioRequest r) {
        return UsuarioResponse.de(usuarios.cadastrar(r));
    }

    /** Tela 8: perfil com estrelas, nível e tags. */
    @GetMapping("/me")
    public PerfilResponse perfil(Principal principal) {
        return gamificacao.perfil(usuarios.atual(principal));
    }
}
