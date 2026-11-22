package cr.ac.ucr.chambapp.exception;

public enum ErrorCode {

    // General validations 1000 - 1999
    UNIDENTIFIED_ERROR(1001, "Error no identificado"),
    REQUIRED_FIELDS(1002, "Faltan campos obligatorios"),
    UNKNOWN_ERROR(1003, "Error desconocido"),

    // Security 2000 - 2999
    UNAUTHORIZED(401, "No autorizado"),
    INVALID_CREDENTIALS(2001, "Correo electrónico o contraseña incorrectos"),
    ACCOUNT_LOCKED(2002, "Cuenta bloqueada. Puede intentarlo en {0} minutos");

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
