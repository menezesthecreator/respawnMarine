package br.com.respawnmarine.dto.response;

import br.com.respawnmarine.model.enums.TipoPublicacao;
import java.time.LocalDateTime;
import java.util.List;

public record PublicacaoResponse(Long id, Long autorId, String autorNome, Long acaoId, TipoPublicacao tipo,
                                 String legenda, LocalDateTime dataPublicacao, List<Long> fotoIds,
                                 long curtidas, boolean curtiu, boolean podeExcluir,
                                 List<ComentarioResponse> comentarios) {}
