package tn.iit.stages.service;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.model.Stage;
import tn.iit.stages.model.StatutEtape;
import tn.iit.stages.model.StatutStage;
import tn.iit.stages.repository.EtapeRepository;
import tn.iit.stages.repository.StageRepository;

/** Gestion des stages par l'administrateur : création, affectation, cycle de vie, statistiques. */
@Service
@Transactional(readOnly = true)
public class StageService {

    private static final List<StatutStage> STATUTS_ACTIFS = List.of(StatutStage.PLANIFIE, StatutStage.EN_COURS);

    private final StageRepository stageRepository;
    private final EtapeRepository etapeRepository;
    private final EtudiantService etudiantService;
    private final EntrepriseService entrepriseService;
    private final EnseignantService enseignantService;

    public StageService(StageRepository stageRepository, EtapeRepository etapeRepository,
            EtudiantService etudiantService, EntrepriseService entrepriseService,
            EnseignantService enseignantService) {
        this.stageRepository = stageRepository;
        this.etapeRepository = etapeRepository;
        this.etudiantService = etudiantService;
        this.entrepriseService = entrepriseService;
        this.enseignantService = enseignantService;
    }

    public List<Stage> lister() {
        return stageRepository.findAllByOrderByDateDebutDesc();
    }

    public List<Stage> listerParEncadrant(Long enseignantId) {
        return stageRepository.findByEncadrantIdOrderByDateDebutDesc(enseignantId);
    }

    public List<Stage> listerParEtudiant(Long etudiantId) {
        return stageRepository.findByEtudiantIdOrderByDateDebutDesc(etudiantId);
    }

    public Stage trouver(Long id) {
        return stageRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Stage", id));
    }

    @Transactional
    public Stage creer(Stage stage, Long etudiantId, Long entrepriseId) {
        verifierDates(stage.getDateDebut(), stage.getDateFin());
        if (stageRepository.existsByEtudiantIdAndStatutIn(etudiantId, STATUTS_ACTIFS)) {
            throw new RegleMetierException("Cet étudiant a déjà un stage planifié ou en cours");
        }
        stage.setStatut(StatutStage.PLANIFIE);
        stage.setEtudiant(etudiantService.trouver(etudiantId));
        stage.setEntreprise(entrepriseService.trouver(entrepriseId));
        return stageRepository.save(stage);
    }

    @Transactional
    public Stage modifier(Long id, Stage modifie, Long entrepriseId) {
        Stage stage = trouverOuvert(id);
        verifierDates(modifie.getDateDebut(), modifie.getDateFin());
        stage.setSujet(modifie.getSujet());
        stage.setDescription(modifie.getDescription());
        stage.setDateDebut(modifie.getDateDebut());
        stage.setDateFin(modifie.getDateFin());
        stage.setEntreprise(entrepriseService.trouver(entrepriseId));
        return stage;
    }

    @Transactional
    public Stage affecterEncadrant(Long stageId, Long enseignantId) {
        Stage stage = trouverOuvert(stageId);
        stage.setEncadrant(enseignantService.trouver(enseignantId));
        return stage;
    }

    @Transactional
    public Stage demarrer(Long id) {
        Stage stage = trouver(id);
        if (stage.getStatut() != StatutStage.PLANIFIE) {
            throw new RegleMetierException("Seul un stage planifié peut démarrer");
        }
        if (stage.getEncadrant() == null) {
            throw new RegleMetierException("Un encadrant doit être affecté avant le démarrage du stage");
        }
        stage.setStatut(StatutStage.EN_COURS);
        return stage;
    }

    @Transactional
    public Stage terminer(Long id) {
        Stage stage = trouver(id);
        if (stage.getStatut() != StatutStage.EN_COURS) {
            throw new RegleMetierException("Seul un stage en cours peut être terminé");
        }
        if (etapeRepository.existsByStageIdAndStatut(id, StatutEtape.A_FAIRE)) {
            throw new RegleMetierException("Toutes les étapes doivent être validées avant de terminer le stage");
        }
        stage.setStatut(StatutStage.TERMINE);
        return stage;
    }

    @Transactional
    public Stage annuler(Long id) {
        Stage stage = trouverOuvert(id);
        stage.setStatut(StatutStage.ANNULE);
        return stage;
    }

    @Transactional
    public void supprimer(Long id) {
        stageRepository.delete(trouver(id));
    }

    public StatistiquesStages calculerStatistiques() {
        Map<StatutStage, Long> parStatut = new EnumMap<>(StatutStage.class);
        for (StatutStage statut : StatutStage.values()) {
            parStatut.put(statut, 0L);
        }
        stageRepository.compterParStatut()
                .forEach(ligne -> parStatut.put(ligne.getStatut(), ligne.getTotal()));
        return new StatistiquesStages(stageRepository.count(), parStatut, stageRepository.countByEncadrantIsNull());
    }

    private Stage trouverOuvert(Long id) {
        Stage stage = trouver(id);
        if (stage.estClos()) {
            throw new RegleMetierException("Un stage terminé ou annulé ne peut plus être modifié");
        }
        return stage;
    }

    private void verifierDates(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null || !fin.isAfter(debut)) {
            throw new RegleMetierException("La date de fin doit être postérieure à la date de début");
        }
    }
}
