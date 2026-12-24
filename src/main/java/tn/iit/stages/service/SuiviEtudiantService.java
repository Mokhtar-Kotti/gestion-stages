package tn.iit.stages.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.model.Avancement;
import tn.iit.stages.model.Livrable;
import tn.iit.stages.model.Stage;
import tn.iit.stages.model.StatutStage;
import tn.iit.stages.repository.AvancementRepository;
import tn.iit.stages.repository.LivrableRepository;

/** Actions de l'étudiant sur son propre stage : avancement et livrables. */
@Service
@Transactional(readOnly = true)
public class SuiviEtudiantService {

    private final StageService stageService;
    private final AvancementRepository avancementRepository;
    private final LivrableRepository livrableRepository;

    public SuiviEtudiantService(StageService stageService, AvancementRepository avancementRepository,
            LivrableRepository livrableRepository) {
        this.stageService = stageService;
        this.avancementRepository = avancementRepository;
        this.livrableRepository = livrableRepository;
    }

    public List<Avancement> listerAvancements(Long stageId) {
        return avancementRepository.findByStageIdOrderByDateDeclarationDesc(stageId);
    }

    public List<Livrable> listerLivrables(Long stageId) {
        return livrableRepository.findByStageIdOrderByDateDepotDesc(stageId);
    }

    @Transactional
    public Avancement declarerAvancement(Long stageId, Long etudiantId, Avancement avancement) {
        avancement.setStage(trouverStageEnCours(stageId, etudiantId));
        avancement.setDateDeclaration(LocalDateTime.now());
        return avancementRepository.save(avancement);
    }

    @Transactional
    public Livrable deposerLivrable(Long stageId, Long etudiantId, Livrable livrable) {
        livrable.setStage(trouverStageEnCours(stageId, etudiantId));
        livrable.setDateDepot(LocalDateTime.now());
        return livrableRepository.save(livrable);
    }

    /** Garantit que le stage est en cours et qu'il appartient bien à l'étudiant. */
    private Stage trouverStageEnCours(Long stageId, Long etudiantId) {
        Stage stage = stageService.trouver(stageId);
        if (!stage.getEtudiant().getId().equals(etudiantId)) {
            throw new RegleMetierException("Ce stage n'appartient pas à cet étudiant");
        }
        if (stage.getStatut() != StatutStage.EN_COURS) {
            throw new RegleMetierException("Le stage n'est pas en cours");
        }
        return stage;
    }
}
