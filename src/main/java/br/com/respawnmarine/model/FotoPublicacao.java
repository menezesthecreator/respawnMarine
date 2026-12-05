package br.com.respawnmarine.model;

import br.com.respawnmarine.model.enums.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "fotos_publicacao")
@Getter @Setter @NoArgsConstructor
public class FotoPublicacao extends EntidadeBase {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Publicacao publicacao;

    @Column(nullable = false)
    private String arquivo;

    @Column(nullable = false)
    private int ordem;
}
