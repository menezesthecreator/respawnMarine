package br.com.respawnmarine.repository;

import br.com.respawnmarine.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;
import java.util.*;

public interface PublicacaoRepository extends JpaRepository<Publicacao, Long> {
    List<Publicacao> findAllByOrderByDataPublicacaoDesc(Pageable pageable);
    List<Publicacao> findByAutorIdOrderByDataPublicacaoDesc(Long autorId);
}
