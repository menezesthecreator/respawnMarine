package br.com.respawnmarine.repository;

import br.com.respawnmarine.model.*;
import br.com.respawnmarine.model.enums.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;
import java.util.*;

public interface ParticipacaoRepository extends JpaRepository<Participacao, Long> {
    Optional<Participacao> findByUsuarioIdAndAcaoId(Long usuarioId, Long acaoId);
    List<Participacao> findByAcaoIdAndStatus(Long acaoId, StatusParticipacao status);
    List<Participacao> findByUsuarioIdAndStatus(Long usuarioId, StatusParticipacao status);
}
