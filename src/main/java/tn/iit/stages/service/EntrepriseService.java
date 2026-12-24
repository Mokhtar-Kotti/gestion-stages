package tn.iit.stages.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.model.Entreprise;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.StageRepository;

@Service
@Transactional(readOnly = true)
public class EntrepriseService {

    private final EntrepriseRepository repository;
    private final StageRepository stageRepository;

    public EntrepriseService(EntrepriseRepository repository, StageRepository stageRepository) {
        this.repository = repository;
        this.stageRepository = stageRepository;
    }

    public List<Entreprise> lister() {
        return repository.findAllByOrderByRaisonSocialeAsc();
    }

    public Entreprise trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Entreprise", id));
    }

    @Transactional
    public Entreprise creer(Entreprise entreprise) {
        if (repository.existsByRaisonSociale(entreprise.getRaisonSociale())) {
            throw new RegleMetierException("Cette entreprise existe déjà");
        }
        return repository.save(entreprise);
    }

    @Transactional
    public Entreprise modifier(Long id, Entreprise modifie) {
        Entreprise existant = trouver(id);
        if (!existant.getRaisonSociale().equals(modifie.getRaisonSociale())
                && repository.existsByRaisonSociale(modifie.getRaisonSociale())) {
            throw new RegleMetierException("Cette entreprise existe déjà");
        }

        existant.setRaisonSociale(modifie.getRaisonSociale());
        existant.setSecteur(modifie.getSecteur());
        existant.setVille(modifie.getVille());
        existant.setAdresse(modifie.getAdresse());
        existant.setEmail(modifie.getEmail());
        existant.setTelephone(modifie.getTelephone());
        return existant;
    }

    @Transactional
    public void supprimer(Long id) {
        Entreprise entreprise = trouver(id);
        if (stageRepository.existsByEntrepriseId(id)) {
            throw new RegleMetierException("Impossible de supprimer une entreprise qui accueille un stage");
        }
        repository.delete(entreprise);
    }
}
