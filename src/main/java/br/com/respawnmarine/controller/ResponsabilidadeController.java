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

/** Tela 5: transferência de responsabilidade, solicitação de cancelamento e votação. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ResponsabilidadeController {

    private final TransferenciaService transferencias;
    private final CancelamentoService cancelamentos;
    private final UsuarioService usuarios;

    @PostMapping("/acoes/{id}/transferencias")
    public TransferenciaResponse solicitarTransferencia(@PathVariable Long id,
            @Valid @RequestBody TransferenciaRequest r, Principal p) {
        return transferencias.solicitar(usuarios.atual(p), id, r.novoResponsavelId());
    }

    @GetMapping("/transferencias/pendentes")
    public List<TransferenciaResponse> ofertasPendentes(Principal p) {
        return transferencias.pendentesDo(usuarios.atual(p));
    }

    @PostMapping("/transferencias/{id}/aceitar")
    public TransferenciaResponse aceitar(@PathVariable Long id, Principal p) {
        return transferencias.aceitar(usuarios.atual(p), id);
    }

    @PostMapping("/transferencias/{id}/recusar")
    public TransferenciaResponse recusar(@PathVariable Long id, Principal p) {
        return transferencias.recusar(usuarios.atual(p), id);
    }

    @PostMapping("/acoes/{id}/cancelamento")
    public CancelamentoResponse solicitarCancelamento(@PathVariable Long id,
            @Valid @RequestBody CancelamentoRequest r, Principal p) {
        return cancelamentos.solicitar(usuarios.atual(p), id, r.motivo());
    }

    @GetMapping("/acoes/{id}/cancelamento")
    public ResponseEntity<CancelamentoDetalheResponse> cancelamentoAtual(@PathVariable Long id, Principal p) {
        return cancelamentos.detalhe(usuarios.atual(p), id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping("/cancelamentos/{id}/votos")
    public CancelamentoResponse votar(@PathVariable Long id, @Valid @RequestBody VotoRequest r, Principal p) {
        return cancelamentos.votar(usuarios.atual(p), id, r.decisao());
    }

    @PostMapping("/cancelamentos/{id}/apurar")
    public CancelamentoResponse apurar(@PathVariable Long id, Principal p) {
        return cancelamentos.apurarManualmente(usuarios.atual(p), id);
    }
}
