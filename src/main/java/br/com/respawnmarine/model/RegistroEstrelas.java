package br.com.respawnmarine.model;

import br.com.respawnmarine.model.enums.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "registro_estrelas",
       uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "acao_id"}))
@Getter @Setter @NoArgsConstructor
public class RegistroEstrelas extends EntidadeBase {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Usuario usuario;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private AcaoLimpeza acao;

    @Column(nullable = false)
    private int quantidadeEstrelas;

    @Column(nullable = false)
    private LocalDateTime dataAtribuicao = LocalDateTime.now();
}
