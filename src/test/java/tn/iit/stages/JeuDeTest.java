package tn.iit.stages;

import java.time.LocalDate;
import tn.iit.stages.model.Enseignant;
import tn.iit.stages.model.Entreprise;
import tn.iit.stages.model.Etudiant;
import tn.iit.stages.model.Stage;

/** Fabrique d'objets valides, partagée par les tests. */
public final class JeuDeTest {

    private JeuDeTest() {
    }

    public static Etudiant etudiant(String matricule) {
        return new Etudiant("Trabelsi", "Amine", matricule + "@example.com", matricule, "Génie logiciel", "3e année");
    }

    public static Enseignant enseignant(String login) {
        return new Enseignant("Mansour", "Leila", login + "@example.com", "Informatique", "Architecture");
    }

    public static Entreprise entreprise() {
        return new Entreprise("Exemple Tech", "Logiciel", "Sfax");
    }

    public static Stage stage() {
        return new Stage("Application de suivi", LocalDate.of(2027, 2, 1), LocalDate.of(2027, 6, 30));
    }
}
