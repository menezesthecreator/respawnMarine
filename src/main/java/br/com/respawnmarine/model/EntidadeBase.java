package br.com.respawnmarine.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Classe abstrata com o que toda entidade tem em comum: o identificador.
 * As entidades herdam dela (reaproveitamento de código).
 */
@MappedSuperclass
@Getter @Setter
public abstract class EntidadeBase {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
}
