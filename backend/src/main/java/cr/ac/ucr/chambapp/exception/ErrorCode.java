package cr.ac.ucr.chambapp.exception;

public enum ErrorCode {

    // General validations 1000 - 1999
    UNIDENTIFIED_ERROR(1001, "Error no identificado"),
    REQUIRED_FIELDS(1002, "Faltan campos obligatorios"),
    UNKNOWN_ERROR(1003, "Error desconocido"),

    // Security 2000 - 2999
    UNAUTHORIZED(401, "No autorizado"),
    INVALID_CREDENTIALS(2001, "Correo electrónico o contraseña incorrectos"),
    ACCOUNT_LOCKED(2002, "Cuenta bloqueada. Puede intentarlo en {0} minutos"),

    // Service requests 4000 - 4999
    SERVICE_CATEGORY_UNAVAILABLE(4001, "La categoría elegida no está disponible"),
    INVALID_LOCATION(4002, "La ubicación elegida no es válida"),
    ADDRESS_TOO_LONG(4003, "El detalle de la dirección no puede tener más de 200 caracteres"),
    DESCRIPTION_TOO_LONG(4004, "La descripción no puede tener más de 500 caracteres"),
    SERVICE_REQUEST_NOT_FOUND(4005, "La solicitud no existe"),
    SERVICE_REQUEST_NOT_CANCELLABLE(4006, "Solo se puede cancelar una solicitud pendiente"),

    // Hiring 5000 - 5999
    SERVICE_REQUEST_ALREADY_HIRED(5001, "La solicitud ya tiene un prestador contratado"),
    SERVICE_REQUEST_NOT_HIREABLE(5002, "Solo se puede contratar en una solicitud pendiente"),
    REPLY_NOT_AVAILABLE(5003, "El prestador seleccionado ya no está disponible");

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
