package tn.iit.stages.model;

/** Cycle de vie d'un stage : PLANIFIE, puis EN_COURS, puis TERMINE. ANNULE est possible avant la fin. */
public enum StatutStage {
    PLANIFIE,
    EN_COURS,
    TERMINE,
    ANNULE
}
