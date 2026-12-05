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
@RequestMapping("/api/acoes")
@RequiredArgsConstructor
public class AcaoController {

    private final AcaoService acoes;
    private final UsuarioService usuarios;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AcaoResponse criar(@Valid @RequestBody CriarAcaoRequest r, Principal p) {
        return acoes.criar(usuarios.atual(p), r);
    }

    @GetMapping
    public List<AcaoResponse> listar() { return acoes.listarAbertas(); }

    /** Ordenação (Merge Sort): ?por=data | local | participantes */
    @GetMapping("/ordenadas")
    public List<AcaoResponse> ordenadas(@RequestParam(defaultValue = "data") String por) {
        return acoes.listarOrdenadas(por);
    }

    /** Busca binária por local: ?local=Boa Viagem */
    @GetMapping("/busca")
    public List<AcaoResponse> buscar(@RequestParam String local) { return acoes.buscarPorLocal(local); }

    @GetMapping("/minhas")
    public List<AcaoResponse> minhas(Principal p) { return acoes.listarMinhas(usuarios.atual(p)); }

    @GetMapping("/{id}")
    public AcaoResponse detalhar(@PathVariable Long id) { return acoes.detalhar(id); }

    @PutMapping("/{id}")
    public AcaoResponse editar(@PathVariable Long id, @Valid @RequestBody CriarAcaoRequest r, Principal p) {
        return acoes.editar(usuarios.atual(p), id, r);
    }

    @PostMapping("/{id}/interesse")
    public AcaoResponse interesse(@PathVariable Long id, Principal p) {
        return acoes.demonstrarInteresse(usuarios.atual(p), id);
    }

    @DeleteMapping("/{id}/interesse")
    public AcaoResponse sair(@PathVariable Long id, Principal p) {
        return acoes.sairDaAcao(usuarios.atual(p), id);
    }

    @PostMapping("/{id}/concluir")
    public AcaoResponse concluir(@PathVariable Long id, Principal p) {
        return acoes.concluir(usuarios.atual(p), id);
    }
}
