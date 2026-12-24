package tn.iit.stages.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.iit.stages.model.Stage;
import tn.iit.stages.model.StatutStage;

public interface StageRepository extends JpaRepository<Stage, Long> {

    /*
     * @EntityGraph charge l'étudiant, l'entreprise et l'encadrant dans la même requête :
     * les vues peuvent les afficher sans LazyInitializationException ni problème N+1.
     */
    @Override
    @EntityGraph(attributePaths = {"etudiant", "entreprise", "encadrant"})
    Optional<Stage> findById(Long id);

    @EntityGraph(attributePaths = {"etudiant", "entreprise", "encadrant"})
    List<Stage> findAllByOrderByDateDebutDesc();

    @EntityGraph(attributePaths = {"etudiant", "entreprise", "encadrant"})
    List<Stage> findByEncadrantIdOrderByDateDebutDesc(Long encadrantId);

    @EntityGraph(attributePaths = {"etudiant", "entreprise", "encadrant"})
    List<Stage> findByEtudiantIdOrderByDateDebutDesc(Long etudiantId);

    boolean existsByEtudiantIdAndStatutIn(Long etudiantId, Collection<StatutStage> statuts);

    boolean existsByEtudiantId(Long etudiantId);

    boolean existsByEntrepriseId(Long entrepriseId);

    boolean existsByEncadrantId(Long encadrantId);

    long countByEncadrantIsNull();

    @Query("select s.statut as statut, count(s) as total from Stage s group by s.statut")
    List<TotalParStatut> compterParStatut();

    /** Projection : une ligne du regroupement par statut. */
    interface TotalParStatut {

        StatutStage getStatut();

        long getTotal();
    }
}
