package br.com.respawnmarine.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Comentário: pode ser excluído pelo autor do comentário ou pelo autor da publicação. */
@Entity
@Table(name = "comentarios")
@Getter @Setter @NoArgsConstructor
public class Comentario extends Interacao {

    @Column(nullable = false, length = 500)
    private String texto;

    @Override
    public boolean podeSerExcluidoPor(Usuario u) {
        return ehDo(u) || getPublicacao().podeSerExcluidoPor(u);
    }
}
