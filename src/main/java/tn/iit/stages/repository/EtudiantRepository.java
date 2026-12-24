package tn.iit.stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.model.Etudiant;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    boolean existsByEmail(String email);

    boolean existsByMatricule(String matricule);

    List<Etudiant> findAllByOrderByNomAscPrenomAsc();
}
