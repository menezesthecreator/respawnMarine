package br.com.respawnmarine.repository;

import br.com.respawnmarine.model.*;
import br.com.respawnmarine.model.enums.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;
import java.util.*;

public interface SolicitacaoCancelamentoRepository extends JpaRepository<SolicitacaoCancelamento, Long> {
    Optional<SolicitacaoCancelamento> findFirstByAcaoIdAndStatusIn(Long acaoId, Collection<StatusSolicitacao> status);
    Optional<SolicitacaoCancelamento> findFirstByAcaoIdOrderByIdDesc(Long acaoId);
}
