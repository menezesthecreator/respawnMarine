package br.com.respawnmarine.repository;

import br.com.respawnmarine.model.*;
import br.com.respawnmarine.model.enums.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;
import java.util.*;

public interface VotoRepository extends JpaRepository<Voto, Long> {
    boolean existsBySolicitacaoIdAndUsuarioId(Long solicitacaoId, Long usuarioId);
    long countBySolicitacaoId(Long solicitacaoId);
    long countBySolicitacaoIdAndDecisao(Long solicitacaoId, DecisaoVoto decisao);
}
