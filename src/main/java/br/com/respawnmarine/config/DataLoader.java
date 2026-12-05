package br.com.respawnmarine.config;

import br.com.respawnmarine.model.*;
import br.com.respawnmarine.model.enums.*;
import br.com.respawnmarine.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Dados iniciais: tags de exemplo e um moderador para testes. */
@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner semear(TagRepository tags, UsuarioRepository usuarios, PasswordEncoder encoder,
                             @Value("${respawn.admin.email}") String adminEmail,
                             @Value("${respawn.admin.senha}") String adminSenha) {
        return args -> {
            if (tags.count() == 0) {
                tags.save(tag("Primeira Onda", "Ter a primeira participação aprovada", 5, 1));
                tags.save(tag("Mão na Areia", "Ter 5 participações aprovadas", 25, 5));
                tags.save(tag("Guardião do Litoral", "Ter 15 participações aprovadas", 75, 15));
            }
            if (!usuarios.existsByEmail(adminEmail)) {
                Usuario u = new Usuario();
                u.setNome("Moderador");
                u.setEmail(adminEmail);
                u.setSenha(encoder.encode(adminSenha));
                u.setPerfil(PerfilUsuario.MODERADOR);
                usuarios.save(u);
            }
        };
    }

    private Tag tag(String nome, String criterio, int estrelas, int acoes) {
        Tag t = new Tag();
        t.setNome(nome);
        t.setCriterioDesbloqueio(criterio);
        t.setMinEstrelas(estrelas);
        t.setMinAcoes(acoes);
        return t;
    }
}
