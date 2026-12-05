package br.com.respawnmarine.repository;

import br.com.respawnmarine.model.Comentario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ComentarioRepository extends JpaRepository<Comentario, Long> {
    List<Comentario> findByPublicacaoIdOrderByIdAsc(Long publicacaoId);
    void deleteByPublicacaoId(Long publicacaoId);
}
