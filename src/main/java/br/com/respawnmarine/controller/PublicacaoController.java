package br.com.respawnmarine.controller;

import br.com.respawnmarine.dto.request.ComentarioRequest;
import br.com.respawnmarine.dto.request.LegendaRequest;
import br.com.respawnmarine.dto.response.PublicacaoResponse;
import br.com.respawnmarine.service.PublicacaoService;
import br.com.respawnmarine.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;

/** Telas 2, 7 e 8: timeline, publicação de fotos, curtidas, comentários e publicações do perfil. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PublicacaoController {

    private final PublicacaoService publicacoes;
    private final UsuarioService usuarios;

    @PostMapping(value = "/acoes/{id}/publicacoes", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public PublicacaoResponse publicar(@PathVariable Long id,
            @RequestParam(required = false) String legenda,
            @RequestParam("fotos") List<MultipartFile> fotos, Principal p) {
        return publicacoes.publicar(usuarios.atual(p), id, legenda, fotos);
    }

    @GetMapping("/publicacoes")
    public List<PublicacaoResponse> timeline(@RequestParam(defaultValue = "0") int pagina,
                                             @RequestParam(defaultValue = "20") int tamanho, Principal p) {
        return publicacoes.timeline(usuarios.atual(p), pagina, tamanho);
    }

    @GetMapping("/publicacoes/minhas")
    public List<PublicacaoResponse> minhas(Principal p) {
        return publicacoes.minhas(usuarios.atual(p));
    }

    @DeleteMapping("/publicacoes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id, Principal p) {
        publicacoes.excluir(usuarios.atual(p), id);
    }

    @PatchMapping("/publicacoes/{id}")
    public PublicacaoResponse editarLegenda(@PathVariable Long id, @Valid @RequestBody LegendaRequest r, Principal p) {
        return publicacoes.editarLegenda(usuarios.atual(p), id, r.legenda());
    }

    @PostMapping("/publicacoes/{id}/curtida")
    public PublicacaoResponse curtir(@PathVariable Long id, Principal p) {
        return publicacoes.alternarCurtida(usuarios.atual(p), id);
    }

    @PostMapping("/publicacoes/{id}/comentarios")
    @ResponseStatus(HttpStatus.CREATED)
    public PublicacaoResponse comentar(@PathVariable Long id, @Valid @RequestBody ComentarioRequest r, Principal p) {
        return publicacoes.comentar(usuarios.atual(p), id, r.texto());
    }

    @PutMapping("/comentarios/{id}")
    public PublicacaoResponse editarComentario(@PathVariable Long id, @Valid @RequestBody ComentarioRequest r, Principal p) {
        return publicacoes.editarComentario(usuarios.atual(p), id, r.texto());
    }

    @DeleteMapping("/comentarios/{id}")
    public PublicacaoResponse excluirComentario(@PathVariable Long id, Principal p) {
        return publicacoes.excluirComentario(usuarios.atual(p), id);
    }

    @GetMapping("/publicacoes/fotos/{fotoId}")
    public ResponseEntity<Resource> foto(@PathVariable Long fotoId) {
        Resource r = publicacoes.carregarFoto(fotoId);
        return ResponseEntity.ok().contentType(ConfirmacaoController.tipo(r)).body(r);
    }
}
