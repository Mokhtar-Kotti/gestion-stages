package tn.iit.stages.service;

import java.util.Map;
import tn.iit.stages.model.StatutStage;

/** Chiffres clés affichés à l'administrateur pédagogique. */
public record StatistiquesStages(long total, Map<StatutStage, Long> parStatut, long sansEncadrant) {
}
