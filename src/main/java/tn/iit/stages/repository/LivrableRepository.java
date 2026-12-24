package tn.iit.stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.model.Livrable;

public interface LivrableRepository extends JpaRepository<Livrable, Long> {

    List<Livrable> findByStageIdOrderByDateDepotDesc(Long stageId);
}
