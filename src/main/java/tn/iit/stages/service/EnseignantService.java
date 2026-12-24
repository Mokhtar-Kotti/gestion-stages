package tn.iit.stages.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.model.Enseignant;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.StageRepository;

@Service
@Transactional(readOnly = true)
public class EnseignantService {

    private final EnseignantRepository repository;
    private final StageRepository stageRepository;

    public EnseignantService(EnseignantRepository repository, StageRepository stageRepository) {
        this.repository = repository;
        this.stageRepository = stageRepository;
    }

    public List<Enseignant> lister() {
        return repository.findAllByOrderByNomAscPrenomAsc();
    }

    public Enseignant trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Enseignant", id));
    }

    @Transactional
    public Enseignant creer(Enseignant enseignant) {
        if (repository.existsByEmail(enseignant.getEmail())) {
            throw new RegleMetierException("Cet email est déjà utilisé par un autre enseignant");
        }
        return repository.save(enseignant);
    }

    @Transactional
    public Enseignant modifier(Long id, Enseignant modifie) {
        Enseignant existant = trouver(id);
        if (!existant.getEmail().equals(modifie.getEmail())
                && repository.existsByEmail(modifie.getEmail())) {
            throw new RegleMetierException("Cet email est déjà utilisé par un autre enseignant");
        }

        existant.setNom(modifie.getNom());
        existant.setPrenom(modifie.getPrenom());
        existant.setEmail(modifie.getEmail());
        existant.setDepartement(modifie.getDepartement());
        existant.setSpecialite(modifie.getSpecialite());
        return existant;
    }

    @Transactional
    public void supprimer(Long id) {
        Enseignant enseignant = trouver(id);
        if (stageRepository.existsByEncadrantId(id)) {
            throw new RegleMetierException("Impossible de supprimer un enseignant qui encadre un stage");
        }
        repository.delete(enseignant);
    }
}
