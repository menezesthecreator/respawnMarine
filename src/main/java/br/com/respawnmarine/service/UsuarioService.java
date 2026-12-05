package br.com.respawnmarine.service;

import br.com.respawnmarine.model.Usuario;
import br.com.respawnmarine.dto.request.CadastroUsuarioRequest;
import br.com.respawnmarine.exception.ApiException;
import br.com.respawnmarine.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;

@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioService {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public Usuario cadastrar(CadastroUsuarioRequest r) {
        String email = r.email().trim().toLowerCase();
        if (repo.existsByEmail(email)) {
            throw ApiException.conflito("E-mail já cadastrado");
        }
        Usuario u = new Usuario();
        u.setNome(r.nome().trim());
        u.setEmail(email);
        u.setSenha(encoder.encode(r.senha()));
        return repo.save(u);
    }

    @Transactional(readOnly = true)
    public Usuario atual(Principal principal) {
        return repo.findByEmail(principal.getName())
                .orElseThrow(() -> ApiException.proibido("Usuário não encontrado"));
    }

    @Transactional(readOnly = true)
    public Usuario buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> ApiException.naoEncontrado("Usuário não encontrado"));
    }
}
