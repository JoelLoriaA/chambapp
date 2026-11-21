package cr.ac.ucr.chambapp.exception;

public enum ErrorCode {

    // General validations 1000 - 1999
    UNIDENTIFIED_ERROR(1001, "Error no identificado"),
    REQUIRED_FIELDS(1002, "Faltan campos obligatorios"),
    UNKNOWN_ERROR(1003, "Error desconocido"),

    // Security 2000 - 2999
    UNAUTHORIZED(401, "No autorizado");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int code() {
        return code;
    }

    public String message() {
        return message;
    }
}
