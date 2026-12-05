package br.com.respawnmarine.repository;

import br.com.respawnmarine.model.Curtida;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CurtidaRepository extends JpaRepository<Curtida, Long> {
    Optional<Curtida> findByPublicacaoIdAndUsuarioId(Long publicacaoId, Long usuarioId);
    boolean existsByPublicacaoIdAndUsuarioId(Long publicacaoId, Long usuarioId);
    long countByPublicacaoId(Long publicacaoId);
    void deleteByPublicacaoId(Long publicacaoId);
}
