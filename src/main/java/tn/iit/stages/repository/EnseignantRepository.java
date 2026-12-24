package tn.iit.stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.model.Enseignant;

public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {

    boolean existsByEmail(String email);

    List<Enseignant> findAllByOrderByNomAscPrenomAsc();
}
