package tn.iit.stages.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.validation.ConstraintViolationException;
import java.time.LocalDate;
import java.util.List;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import tn.iit.stages.JeuDeTest;
import tn.iit.stages.model.Enseignant;
import tn.iit.stages.model.Entreprise;
import tn.iit.stages.model.Etape;
import tn.iit.stages.model.Etudiant;
import tn.iit.stages.model.Livrable;
import tn.iit.stages.model.Stage;
import tn.iit.stages.model.StatutStage;

/** Tests de persistance : mapping JPA, contraintes et requêtes, sur une base H2 en mémoire. */
@DataJpaTest
class StageRepositoryTest {

    @Autowired
    private TestEntityManager em;
    @Autowired
    private StageRepository stageRepository;
    @Autowired
    private EtapeRepository etapeRepository;
    @Autowired
    private EtudiantRepository etudiantRepository;

    private Etudiant etudiant;
    private Enseignant encadrant;
    private Entreprise entreprise;

    @BeforeEach
    void preparer() {
        etudiant = em.persist(JeuDeTest.etudiant("E1"));
        encadrant = em.persist(JeuDeTest.enseignant("prof"));
        entreprise = em.persist(JeuDeTest.entreprise());
    }

    @Test
    void trouverUnStageChargeSesRelations() {
        Long id = enregistrerStage(StatutStage.PLANIFIE, encadrant).getId();
        viderLeCache();

        Stage trouve = stageRepository.findById(id).orElseThrow();

        assertThat(Hibernate.isInitialized(trouve.getEtudiant())).isTrue();
        assertThat(Hibernate.isInitialized(trouve.getEntreprise())).isTrue();
        assertThat(Hibernate.isInitialized(trouve.getEncadrant())).isTrue();
        assertThat(trouve.getEtudiant().getMatricule()).isEqualTo("E1");
    }

    @Test
    void listerParEncadrantNeRenvoieQueSesStages() {
        Stage encadre = enregistrerStage(StatutStage.EN_COURS, encadrant);
        enregistrerStage(StatutStage.PLANIFIE, null);

        List<Stage> stages = stageRepository.findByEncadrantIdOrderByDateDebutDesc(encadrant.getId());

        assertThat(stages).containsExactly(encadre);
    }

    @Test
    void compterRegroupeLesStagesParStatut() {
        enregistrerStage(StatutStage.TERMINE, encadrant);
        enregistrerStage(StatutStage.TERMINE, encadrant);
        enregistrerStage(StatutStage.PLANIFIE, null);

        assertThat(stageRepository.compterParStatut())
                .extracting(ligne -> ligne.getStatut() + "=" + ligne.getTotal())
                .containsExactlyInAnyOrder("TERMINE=2", "PLANIFIE=1");
        assertThat(stageRepository.countByEncadrantIsNull()).isEqualTo(1);
    }

    @Test
    void supprimerUnStageSupprimeSonSuiviMaisPasLEtudiant() {
        Stage stage = enregistrerStage(StatutStage.EN_COURS, encadrant);
        Etape etape = new Etape("Analyse", 1, LocalDate.of(2027, 3, 1));
        etape.setStage(stage);
        em.persist(etape);
        viderLeCache();

        stageRepository.deleteById(stage.getId());
        viderLeCache();

        assertThat(etapeRepository.count()).isZero();
        assertThat(etudiantRepository.existsById(etudiant.getId())).isTrue();
    }

    @Test
    void leMatriculeEstUniqueEnBase() {
        Etudiant doublon = JeuDeTest.etudiant("E1");
        doublon.setEmail("autre@example.com");

        assertThatThrownBy(() -> etudiantRepository.saveAndFlush(doublon))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void unLivrableSansUrlValideEstRefuse() {
        Livrable livrable = new Livrable("Rapport", "pas-une-url");
        livrable.setStage(enregistrerStage(StatutStage.EN_COURS, encadrant));

        assertThatThrownBy(() -> em.persistAndFlush(livrable))
                .isInstanceOf(ConstraintViolationException.class)
                .hasMessageContaining("URL valide");
    }

    private Stage enregistrerStage(StatutStage statut, Enseignant enseignant) {
        Stage stage = JeuDeTest.stage();
        stage.setStatut(statut);
        stage.setEtudiant(etudiant);
        stage.setEntreprise(entreprise);
        stage.setEncadrant(enseignant);
        return em.persist(stage);
    }

    /** Écrit en base puis vide le contexte de persistance, pour relire réellement les données. */
    private void viderLeCache() {
        em.flush();
        em.clear();
    }
}
