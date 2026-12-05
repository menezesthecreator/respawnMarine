package br.com.respawnmarine.model;

import br.com.respawnmarine.model.enums.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "usuario_tags",
       uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "tag_id"}))
@Getter @Setter @NoArgsConstructor
public class UsuarioTag extends EntidadeBase {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Usuario usuario;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Tag tag;

    @Column(nullable = false)
    private LocalDateTime dataDesbloqueio = LocalDateTime.now();
}
