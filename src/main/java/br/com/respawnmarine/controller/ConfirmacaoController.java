package br.com.respawnmarine.controller;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import br.com.respawnmarine.dto.request.*;
import br.com.respawnmarine.dto.response.*;
import br.com.respawnmarine.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

/** Tela 6: confirmação com foto privada e análise manual. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ConfirmacaoController {

    private final ConfirmacaoService confirmacoes;
    private final UsuarioService usuarios;

    @PostMapping(value = "/acoes/{id}/confirmacoes", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ConfirmacaoResponse enviar(@PathVariable Long id, @RequestParam("foto") MultipartFile foto, Principal p) {
        return confirmacoes.enviar(usuarios.atual(p), id, foto);
    }

    @GetMapping("/acoes/{id}/confirmacoes/minhas")
    public List<ConfirmacaoResponse> minhas(@PathVariable Long id, Principal p) {
        return confirmacoes.minhas(usuarios.atual(p), id);
    }

    @GetMapping("/confirmacoes/pendentes")
    public List<ConfirmacaoResponse> pendentes(Principal p) {
        return confirmacoes.pendentes(usuarios.atual(p));
    }

    /** Fila de análise: a confirmação mais antiga (primeira da fila), sem tirar da fila. */
    @GetMapping("/confirmacoes/fila/proxima")
    public ConfirmacaoResponse proximaDaFila(Principal p) {
        return confirmacoes.proximaDaFila(usuarios.atual(p));
    }

    /** Fila de análise: tira a primeira da fila e aplica a revisão (aprovar ou rejeitar). */
    @PostMapping("/confirmacoes/fila/revisar-proxima")
    public ConfirmacaoResponse revisarProxima(@RequestBody RevisaoRequest r, Principal p) {
        return confirmacoes.revisarProxima(usuarios.atual(p), r.aprovar(), r.motivo());
    }

    @PostMapping("/confirmacoes/{id}/revisao")
    public ConfirmacaoResponse revisar(@PathVariable Long id, @RequestBody RevisaoRequest r, Principal p) {
        return confirmacoes.revisar(usuarios.atual(p), id, r.aprovar(), r.motivo());
    }

    @GetMapping("/confirmacoes/{id}/foto")
    public ResponseEntity<Resource> foto(@PathVariable Long id, Principal p) {
        Resource r = confirmacoes.carregarFoto(usuarios.atual(p), id);
        return ResponseEntity.ok().contentType(tipo(r)).body(r);
    }

    static MediaType tipo(Resource r) {
        String nome = r.getFilename() == null ? "" : r.getFilename();
        return nome.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
    }
}
