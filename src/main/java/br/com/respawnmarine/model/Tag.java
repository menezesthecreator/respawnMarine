package br.com.respawnmarine.model;

import br.com.respawnmarine.model.enums.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "tags")
@Getter @Setter @NoArgsConstructor
public class Tag extends EntidadeBase {
    @Column(nullable = false, unique = true)
    private String nome;

    @Column(columnDefinition = "nvarchar(max)")
    private String criterioDesbloqueio;

    /** Critérios objetivos para o desbloqueio automático. */
    private int minEstrelas;
    private int minAcoes;
}
