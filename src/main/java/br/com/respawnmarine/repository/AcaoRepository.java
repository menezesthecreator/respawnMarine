package br.com.respawnmarine.repository;

import br.com.respawnmarine.model.*;
import br.com.respawnmarine.model.enums.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;
import java.util.*;

public interface AcaoRepository extends JpaRepository<AcaoLimpeza, Long> {
    List<AcaoLimpeza> findByStatusInOrderByDataAscHorarioAsc(Collection<StatusAcao> status);
}
