package tn.iit.stages.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.model.Etudiant;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.StageRepository;

@Service
@Transactional(readOnly = true)
public class EtudiantService {

    private final EtudiantRepository repository;
    private final StageRepository stageRepository;

    public EtudiantService(EtudiantRepository repository, StageRepository stageRepository) {
        this.repository = repository;
        this.stageRepository = stageRepository;
    }

    public List<Etudiant> lister() {
        return repository.findAllByOrderByNomAscPrenomAsc();
    }

    public Etudiant trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Étudiant", id));
    }

    @Transactional
    public Etudiant creer(Etudiant etudiant) {
        if (repository.existsByEmail(etudiant.getEmail())) {
            throw new RegleMetierException("Cet email est déjà utilisé par un autre étudiant");
        }
        if (repository.existsByMatricule(etudiant.getMatricule())) {
            throw new RegleMetierException("Ce matricule est déjà attribué");
        }
        return repository.save(etudiant);
    }

    @Transactional
    public Etudiant modifier(Long id, Etudiant modifie) {
        Etudiant existant = trouver(id);
        if (!existant.getEmail().equals(modifie.getEmail())
                && repository.existsByEmail(modifie.getEmail())) {
            throw new RegleMetierException("Cet email est déjà utilisé par un autre étudiant");
        }
        if (!existant.getMatricule().equals(modifie.getMatricule())
                && repository.existsByMatricule(modifie.getMatricule())) {
            throw new RegleMetierException("Ce matricule est déjà attribué");
        }

        existant.setNom(modifie.getNom());
        existant.setPrenom(modifie.getPrenom());
        existant.setEmail(modifie.getEmail());
        existant.setMatricule(modifie.getMatricule());
        existant.setFiliere(modifie.getFiliere());
        existant.setNiveau(modifie.getNiveau());
        return existant;
    }

    @Transactional
    public void supprimer(Long id) {
        Etudiant etudiant = trouver(id);
        if (stageRepository.existsByEtudiantId(id)) {
            throw new RegleMetierException("Impossible de supprimer un étudiant qui a un stage");
        }
        repository.delete(etudiant);
    }
}
