package br.com.respawnmarine.model;

import br.com.respawnmarine.model.enums.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "transferencias")
@Getter @Setter @NoArgsConstructor
public class Transferencia extends EntidadeBase {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private AcaoLimpeza acao;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Usuario responsavelAnterior;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Usuario novoResponsavel;

    @Column(nullable = false)
    private LocalDateTime dataSolicitacao = LocalDateTime.now();

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private StatusTransferencia status = StatusTransferencia.PENDENTE;
}
