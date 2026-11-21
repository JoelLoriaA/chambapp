package cr.ac.ucr.chambapp.persistence.model;

public enum ServiceStatus {
    CONFIRMED,
    ON_THE_WAY,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED;

    public ServiceStatus nextAllowedStatus() {
        return switch (this) {
            case CONFIRMED -> ON_THE_WAY;
            case ON_THE_WAY -> IN_PROGRESS;
            case IN_PROGRESS -> COMPLETED;
            case COMPLETED, CANCELLED -> null;
        };
    }
}
