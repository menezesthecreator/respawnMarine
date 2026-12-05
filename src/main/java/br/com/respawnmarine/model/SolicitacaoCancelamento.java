package br.com.respawnmarine.model;

import br.com.respawnmarine.model.enums.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "solicitacoes_cancelamento")
@Getter @Setter @NoArgsConstructor
public class SolicitacaoCancelamento extends EntidadeBase {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private AcaoLimpeza acao;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Usuario solicitante;

    @Column(nullable = false, columnDefinition = "nvarchar(max)")
    private String motivo;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private TipoDecisao tipoDecisao;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private StatusSolicitacao status;

    @Column(nullable = false)
    private LocalDateTime dataSolicitacao = LocalDateTime.now();
}
