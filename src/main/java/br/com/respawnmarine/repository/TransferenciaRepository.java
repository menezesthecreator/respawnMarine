package br.com.respawnmarine.repository;

import br.com.respawnmarine.model.*;
import br.com.respawnmarine.model.enums.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;
import java.util.*;

public interface TransferenciaRepository extends JpaRepository<Transferencia, Long> {
    boolean existsByAcaoIdAndStatus(Long acaoId, StatusTransferencia status);
    List<Transferencia> findByAcaoId(Long acaoId);
    List<Transferencia> findByNovoResponsavelIdAndStatus(Long novoResponsavelId, StatusTransferencia status);
}
