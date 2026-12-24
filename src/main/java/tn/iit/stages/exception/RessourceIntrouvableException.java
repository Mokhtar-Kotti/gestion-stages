package tn.iit.stages.exception;

/** Levée quand un identifiant ne correspond à aucun enregistrement (à traduire en HTTP 404). */
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String ressource, Long id) {
        super(ressource + " introuvable (id = " + id + ")");
    }
}
