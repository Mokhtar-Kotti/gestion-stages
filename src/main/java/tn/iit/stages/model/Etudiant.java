package tn.iit.stages.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

/**
 * Étudiant stagiaire.
 */
@Entity
@Table(name = "etudiants")
public class Etudiant extends Personne {

    @NotBlank(message = "Le matricule est obligatoire")
    @Column(unique = true)
    private String matricule;

    @NotBlank(message = "La filière est obligatoire")
    private String filiere;

    @NotBlank(message = "Le niveau est obligatoire")
    private String niveau;

    public Etudiant() {
    }

    public Etudiant(String nom, String prenom, String email,
            String matricule, String filiere, String niveau) {
        super(nom, prenom, email);
        this.matricule = matricule;
        this.filiere = filiere;
        this.niveau = niveau;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getFiliere() {
        return filiere;
    }

    public void setFiliere(String filiere) {
        this.filiere = filiere;
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }
}
