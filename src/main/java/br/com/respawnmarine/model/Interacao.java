package br.com.respawnmarine.model;

import br.com.respawnmarine.interfaces.Excluivel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

/**
 * Classe abstrata: uma interação de um usuário com uma publicação (curtida ou comentário).
 * Guarda o que é comum; cada subclasse define a regra de exclusão (polimorfismo).
 */
@MappedSuperclass
@Getter @Setter
public abstract class Interacao extends EntidadeBase implements Excluivel {

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Publicacao publicacao;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDateTime criadaEm = LocalDateTime.now();

    /** A interação foi feita por este usuário? */
    public boolean ehDo(Usuario u) {
        return usuario != null && u != null && usuario.getId().equals(u.getId());
    }

    @Override
    public abstract boolean podeSerExcluidoPor(Usuario u);
}
