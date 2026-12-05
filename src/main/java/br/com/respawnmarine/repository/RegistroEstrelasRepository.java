package br.com.respawnmarine.repository;

import br.com.respawnmarine.model.*;
import br.com.respawnmarine.model.enums.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;
import java.util.*;

public interface RegistroEstrelasRepository extends JpaRepository<RegistroEstrelas, Long> {
    boolean existsByUsuarioIdAndAcaoId(Long usuarioId, Long acaoId);
    long countByUsuarioId(Long usuarioId);

    @Query("select coalesce(sum(r.quantidadeEstrelas), 0) from RegistroEstrelas r where r.usuario.id = :usuarioId")
    long somarEstrelas(Long usuarioId);
}
