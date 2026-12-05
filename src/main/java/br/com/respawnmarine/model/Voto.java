package br.com.respawnmarine.model;

import br.com.respawnmarine.model.enums.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "votos",
       uniqueConstraints = @UniqueConstraint(columnNames = {"solicitacao_id", "usuario_id"}))
@Getter @Setter @NoArgsConstructor
public class Voto extends EntidadeBase {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private SolicitacaoCancelamento solicitacao;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Usuario usuario;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private DecisaoVoto decisao;

    @Column(nullable = false)
    private LocalDateTime dataVoto = LocalDateTime.now();
}
