package br.com.respawnmarine.model;

import br.com.respawnmarine.model.enums.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "confirmacoes")
@Getter @Setter @NoArgsConstructor
public class Confirmacao extends EntidadeBase {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Participacao participacao;

    /** Caminho relativo da foto PRIVADA de validação. */
    @Column(nullable = false)
    private String caminhoFoto;

    @Column(nullable = false, length = 64)
    private String hashFoto;

    /** 1, 2 ou 3. Cada reenvio gera um novo registro. */
    @Column(nullable = false)
    private int tentativa;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private StatusValidacao status;

    @Column(nullable = false)
    private LocalDateTime dataEnvio = LocalDateTime.now();

    @Column(columnDefinition = "nvarchar(max)")
    private String motivoRejeicao;

    /** Moderador/responsável que fez a análise manual (null quando automática). */
    @ManyToOne(fetch = FetchType.LAZY)
    private Usuario revisor;
}
