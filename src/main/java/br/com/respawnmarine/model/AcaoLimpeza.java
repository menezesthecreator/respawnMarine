package br.com.respawnmarine.model;

import br.com.respawnmarine.model.enums.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "acoes_limpeza")
@Getter @Setter @NoArgsConstructor
public class AcaoLimpeza extends EntidadeBase {
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "id_criador")
    private Usuario criador;

    @Column(name = "local_praia", nullable = false)
    private String local;

    @Column(name = "data_acao", nullable = false)
    private LocalDate data;

    @Column(nullable = false)
    private LocalTime horario;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private StatusAcao status = StatusAcao.ABERTA;

    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "responsavel_atual")
    private Usuario responsavelAtual;
}
