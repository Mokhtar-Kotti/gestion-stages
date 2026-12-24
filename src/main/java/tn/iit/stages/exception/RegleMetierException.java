package tn.iit.stages.exception;

/** Levée quand une opération enfreint une règle de gestion (à traduire en HTTP 409). */
public class RegleMetierException extends RuntimeException {

    public RegleMetierException(String message) {
        super(message);
    }
}
