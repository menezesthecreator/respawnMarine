package br.com.respawnmarine.model;

import br.com.respawnmarine.interfaces.Excluivel;
import br.com.respawnmarine.model.enums.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "publicacoes")
@Getter @Setter @NoArgsConstructor
public class Publicacao extends EntidadeBase implements Excluivel {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Usuario autor;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private AcaoLimpeza acao;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private TipoPublicacao tipo;

    @Column(columnDefinition = "nvarchar(max)")
    private String legenda;

    @Column(nullable = false)
    private LocalDateTime dataPublicacao = LocalDateTime.now();

    @OneToMany(mappedBy = "publicacao", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordem ASC")
    private List<FotoPublicacao> fotos = new ArrayList<>();

    /** Só o autor exclui a própria publicação. */
    @Override
    public boolean podeSerExcluidoPor(Usuario u) {
        return autor != null && u != null && autor.getId().equals(u.getId());
    }
}
