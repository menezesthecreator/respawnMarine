package br.com.respawnmarine.model;

import jakarta.persistence.*;
import lombok.NoArgsConstructor;

/** Curtida: no máximo uma por usuário em cada publicação. Só quem curtiu pode desfazer. */
@Entity
@Table(name = "curtidas",
       uniqueConstraints = @UniqueConstraint(columnNames = {"publicacao_id", "usuario_id"}))
@NoArgsConstructor
public class Curtida extends Interacao {

    @Override
    public boolean podeSerExcluidoPor(Usuario u) {
        return ehDo(u);
    }
}
