package br.com.respawnmarine.model;

import br.com.respawnmarine.model.enums.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "usuarios")
@Getter @Setter @NoArgsConstructor
public class Usuario extends EntidadeBase {
    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    /** Hash BCrypt, nunca a senha em texto. */
    @Column(nullable = false)
    private String senha;

    @Column(nullable = false)
    private LocalDateTime dataCadastro = LocalDateTime.now();

    /** Correção #4: papel de moderador. Estrelas e nível NÃO ficam aqui (correção #8): são calculados. */
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private PerfilUsuario perfil = PerfilUsuario.USUARIO;
}
