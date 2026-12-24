package tn.iit.stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.model.Entreprise;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {

    boolean existsByRaisonSociale(String raisonSociale);

    List<Entreprise> findAllByOrderByRaisonSocialeAsc();
}
