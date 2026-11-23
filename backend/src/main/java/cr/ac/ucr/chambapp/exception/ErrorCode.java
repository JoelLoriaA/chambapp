package cr.ac.ucr.chambapp.exception;

public enum ErrorCode {

    // General validations 1000 - 1999
    UNIDENTIFIED_ERROR(1001, "Error no identificado"),
    REQUIRED_FIELDS(1002, "Faltan campos obligatorios"),
    UNKNOWN_ERROR(1003, "Error desconocido"),
    INVALID_PASSWORD_FORMAT(1004,
            "La contraseña debe tener al menos 8 caracteres e incluir al menos una letra y un número"),
    INVALID_PHONE_FORMAT(1005, "El número de teléfono debe tener 8 dígitos"),
    INVALID_EMAIL_FORMAT(1006, "El correo electrónico no tiene un formato válido"),

    // Security 2000 - 2999
    UNAUTHORIZED(401, "No autorizado"),
    INVALID_CREDENTIALS(2001, "Correo electrónico o contraseña incorrectos"),
    ACCOUNT_LOCKED(2002, "Cuenta bloqueada. Puede intentarlo en {0} minutos"),
    EMAIL_ALREADY_IN_USE(2003, "El correo electrónico ya está en uso"),
    PHONE_ALREADY_IN_USE(2004, "El número de teléfono ya está en uso"),

    // Service categories 3000 - 3999
    DUPLICATE_SERVICE_CATEGORY(3001, "El nombre de la categoría ya está en uso"),
    INVALID_MIN_FEE(3002, "La tarifa mínima debe ser mayor que ₡0"),
    INVALID_FEE_RANGE(3003, "La tarifa máxima no puede ser menor que la tarifa mínima"),
    COMMISSION_OUT_OF_RANGE(3004, "El porcentaje de comisión debe estar entre 0 % y 100 %"),
    NAME_TOO_LONG(3005, "El nombre no puede tener más de 80 caracteres"),
    TOO_MANY_DECIMALS(3006, "Las tarifas y el porcentaje de comisión admiten como máximo 2 decimales"),
    SERVICE_CATEGORY_NOT_FOUND(3007, "La categoría no existe"),
    SERVICE_CATEGORY_ALREADY_INACTIVE(3008, "La categoría ya está inactiva"),

    // Service requests 4000 - 4999
    SERVICE_CATEGORY_UNAVAILABLE(4001, "La categoría elegida no está disponible"),
    INVALID_LOCATION(4002, "La ubicación elegida no es válida"),
    ADDRESS_TOO_LONG(4003, "El detalle de la dirección no puede tener más de 200 caracteres"),
    DESCRIPTION_TOO_LONG(4004, "La descripción no puede tener más de 500 caracteres"),
    SERVICE_REQUEST_NOT_FOUND(4005, "La solicitud no existe"),
    SERVICE_REQUEST_NOT_CANCELLABLE(4006, "Solo se puede cancelar una solicitud pendiente"),

    // Service tracking 4010 - 4019
    INVALID_SERVICE_STATUS_TRANSITION(4010, "El estado no corresponde a la secuencia permitida"),
    SERVICE_NOT_FOUND(4011, "El servicio no existe o no tiene acceso a él"),
    SERVICE_ALREADY_COMPLETED(4012, "El servicio ya ha sido completado"),
    SERVICE_ALREADY_CANCELLED(4013, "El servicio ya ha sido cancelado"),

    // Hiring 5000 - 5999
    SERVICE_REQUEST_ALREADY_HIRED(5001, "La solicitud ya tiene un prestador contratado"),
    SERVICE_REQUEST_NOT_HIREABLE(5002, "Solo se puede contratar en una solicitud pendiente"),
    REPLY_NOT_AVAILABLE(5003, "El prestador seleccionado ya no está disponible"),

    // Replying 6000 - 6999
    REQUEST_NOT_AVAILABLE(6001, "La solicitud ya no está disponible"),
    REPLY_ALREADY_SENT(6002, "Ya respondió a esta solicitud"),
    FEE_OUT_OF_RANGE(6003, "La tarifa debe estar entre ₡{0} y ₡{1}"),
    REQUEST_ALREADY_REPLIED(6004, "No se puede descartar una solicitud que ya respondió"),
    FEE_NOT_WHOLE_AMOUNT(6005, "La tarifa debe ser un monto entero en colones"),

    // Provider profile 7000 - 7999
    INVALID_IDENTIFICATION_FORMAT(7001, "El número de cédula debe tener 9 dígitos"),
    IDENTIFICATION_ALREADY_IN_USE(7002, "El número de identificación ya está registrado"),
    INVALID_IBAN_FORMAT(7003, "La cuenta IBAN debe iniciar con CR seguido de 20 dígitos"),
    PROVIDER_PROFILE_NOT_FOUND(7004, "No tiene un perfil de prestador registrado"),

    // Provider verification 8000 - 8999
    PROVIDER_PROFILE_NOT_PENDING(8001,
            "El perfil ya fue verificado y no se puede aprobar ni rechazar de nuevo"),
    REASON_TOO_LONG(8002, "El motivo no puede tener más de 500 caracteres");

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

