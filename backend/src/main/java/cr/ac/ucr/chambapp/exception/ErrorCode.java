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

    // Service categories 3000 - 3999
    DUPLICATE_SERVICE_CATEGORY(3001, "El nombre de la categoría ya está en uso"),
    INVALID_MIN_FEE(3002, "La tarifa mínima debe ser mayor que ₡0"),
    INVALID_FEE_RANGE(3003, "La tarifa máxima no puede ser menor que la tarifa mínima"),
    COMMISSION_OUT_OF_RANGE(3004, "El porcentaje de comisión debe estar entre 0 % y 100 %"),
    NAME_TOO_LONG(3005, "El nombre no puede tener más de 80 caracteres"),
    TOO_MANY_DECIMALS(3006, "Las tarifas y el porcentaje de comisión admiten como máximo 2 decimales");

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
