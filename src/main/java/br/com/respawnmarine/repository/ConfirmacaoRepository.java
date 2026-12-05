package br.com.respawnmarine.repository;

import br.com.respawnmarine.model.*;
import br.com.respawnmarine.model.enums.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;
import java.util.*;

public interface ConfirmacaoRepository extends JpaRepository<Confirmacao, Long> {
    List<Confirmacao> findByParticipacaoIdOrderByTentativaAsc(Long participacaoId);
    long countByParticipacaoId(Long participacaoId);
    List<Confirmacao> findByStatus(StatusValidacao status);
    List<Confirmacao> findByStatusOrderByDataEnvioAsc(StatusValidacao status);
    boolean existsByHashFotoAndParticipacaoUsuarioIdNot(String hashFoto, Long usuarioId);
}
