package tn.iit.stages.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

/**
 * Enseignant pouvant encadrer des stages.
 */
@Entity
@Table(name = "enseignants")
public class Enseignant extends Personne {

    @NotBlank(message = "Le département est obligatoire")
    private String departement;

    private String specialite;

    public Enseignant() {
    }

    public Enseignant(String nom, String prenom, String email,
            String departement, String specialite) {
        super(nom, prenom, email);
        this.departement = departement;
        this.specialite = specialite;
    }

    public String getDepartement() {
        return departement;
    }

    public void setDepartement(String departement) {
        this.departement = departement;
    }

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }
}
