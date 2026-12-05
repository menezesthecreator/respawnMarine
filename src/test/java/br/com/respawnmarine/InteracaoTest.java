package br.com.respawnmarine;

import br.com.respawnmarine.model.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Polimorfismo: Curtida e Comentario herdam de Interacao, mas têm regras de exclusão diferentes. */
class InteracaoTest {

    private Usuario usuario(long id) {
        Usuario u = new Usuario();
        u.setId(id);
        return u;
    }

    private Publicacao publicacaoDe(Usuario autor) {
        Publicacao p = new Publicacao();
        p.setAutor(autor);
        return p;
    }

    @Test
    void curtidaSoPodeSerDesfeitaPeloProprioUsuario() {
        Usuario autorPost = usuario(1), quemCurtiu = usuario(2);
        Interacao curtida = new Curtida();
        curtida.setPublicacao(publicacaoDe(autorPost));
        curtida.setUsuario(quemCurtiu);

        assertTrue(curtida.podeSerExcluidoPor(quemCurtiu));
        assertFalse(curtida.podeSerExcluidoPor(autorPost));
    }

    @Test
    void comentarioPodeSerExcluidoPeloAutorDoComentarioOuDaPublicacao() {
        Usuario autorPost = usuario(1), quemComentou = usuario(2), outro = usuario(3);
        Interacao comentario = new Comentario();
        comentario.setPublicacao(publicacaoDe(autorPost));
        comentario.setUsuario(quemComentou);

        assertTrue(comentario.podeSerExcluidoPor(quemComentou));
        assertTrue(comentario.podeSerExcluidoPor(autorPost));
        assertFalse(comentario.podeSerExcluidoPor(outro));
    }

    @Test
    void publicacaoSoPodeSerExcluidaPeloAutor() {
        Usuario autor = usuario(1), outro = usuario(2);
        Publicacao p = publicacaoDe(autor);

        assertTrue(p.podeSerExcluidoPor(autor));
        assertFalse(p.podeSerExcluidoPor(outro));
    }
}
