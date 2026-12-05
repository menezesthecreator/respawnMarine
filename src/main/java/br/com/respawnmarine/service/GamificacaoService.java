package br.com.respawnmarine.service;

import br.com.respawnmarine.model.*;
import br.com.respawnmarine.model.enums.*;
import br.com.respawnmarine.dto.response.PerfilResponse;
import br.com.respawnmarine.exception.ApiException;
import br.com.respawnmarine.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class GamificacaoService {

    public static final int ESTRELAS_POR_PARTICIPACAO = 5;

    private final RegistroEstrelasRepository registros;
    private final TagRepository tags;
    private final UsuarioTagRepository usuarioTags;

    /** RF09: 5 estrelas, uma única vez por usuário/ação. Estrelas e nível são derivados dos registros. */
    public RegistroEstrelas atribuirEstrelas(Usuario usuario, AcaoLimpeza acao) {
        if (registros.existsByUsuarioIdAndAcaoId(usuario.getId(), acao.getId())) {
            throw ApiException.conflito("As estrelas desta ação já foram atribuídas");
        }
        RegistroEstrelas r = new RegistroEstrelas();
        r.setUsuario(usuario);
        r.setAcao(acao);
        r.setQuantidadeEstrelas(ESTRELAS_POR_PARTICIPACAO);
        registros.save(r);
        desbloquearTags(usuario);
        return r;
    }

    private void desbloquearTags(Usuario usuario) {
        long estrelas = registros.somarEstrelas(usuario.getId());
        long acoes = registros.countByUsuarioId(usuario.getId());
        for (Tag t : tags.findAll()) {
            boolean jaTem = usuarioTags.existsByUsuarioIdAndTagId(usuario.getId(), t.getId());
            if (!jaTem && estrelas >= t.getMinEstrelas() && acoes >= t.getMinAcoes()) {
                UsuarioTag ut = new UsuarioTag();
                ut.setUsuario(usuario);
                ut.setTag(t);
                usuarioTags.save(ut);
            }
        }
    }

    @Transactional(readOnly = true)
    public PerfilResponse perfil(Usuario u) {
        long estrelas = registros.somarEstrelas(u.getId());
        long acoes = registros.countByUsuarioId(u.getId());
        var nomesTags = usuarioTags.findByUsuarioId(u.getId()).stream().map(ut -> ut.getTag().getNome()).toList();
        return new PerfilResponse(u.getId(), u.getNome(), u.getEmail(), u.getPerfil(),
                estrelas, Nivel.paraEstrelas(estrelas).getRotulo(), acoes, nomesTags);
    }
}
