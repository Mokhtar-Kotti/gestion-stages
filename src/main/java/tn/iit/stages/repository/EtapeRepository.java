package tn.iit.stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.model.Etape;
import tn.iit.stages.model.StatutEtape;

public interface EtapeRepository extends JpaRepository<Etape, Long> {

    List<Etape> findByStageIdOrderByOrdreAsc(Long stageId);

    boolean existsByStageIdAndStatut(Long stageId, StatutEtape statut);
}
