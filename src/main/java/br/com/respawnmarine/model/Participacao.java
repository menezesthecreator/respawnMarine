package br.com.respawnmarine.model;

import br.com.respawnmarine.model.enums.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "participacoes",
       uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "acao_id"}))
@Getter @Setter @NoArgsConstructor
public class Participacao extends EntidadeBase {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Usuario usuario;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private AcaoLimpeza acao;

    @Column(nullable = false)
    private LocalDateTime dataInteresse = LocalDateTime.now();

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private StatusParticipacao status = StatusParticipacao.ATIVA;
}
