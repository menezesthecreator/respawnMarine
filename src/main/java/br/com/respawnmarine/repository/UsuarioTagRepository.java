package br.com.respawnmarine.repository;

import br.com.respawnmarine.model.*;
import br.com.respawnmarine.model.enums.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;
import java.util.*;

public interface UsuarioTagRepository extends JpaRepository<UsuarioTag, Long> {
    boolean existsByUsuarioIdAndTagId(Long usuarioId, Long tagId);
    List<UsuarioTag> findByUsuarioId(Long usuarioId);
}
