package cr.ac.ucr.chambapp.exception;

public enum ErrorCode {

    // Validaciones generales 1000 - 1999
    ERROR_NO_IDENTIFICADO(1001, "Error no identificado"),
    CAMPOS_REQUERIDOS(1002, "Faltan campos obligatorios"),
    ERROR_DESCONOCIDO(1003, "Error desconocido"),
    CATEGORIA_NOMBRE_REQUERIDO(1101, "El nombre de la categoría es obligatorio"),
    CATEGORIA_TARIFA_MINIMA_REQUERIDA(1102, "Falta la tarifa mínima"),
    CATEGORIA_TARIFA_MINIMA_INVALIDA(1103, "La tarifa mínima debe ser mayor que ₡0"),
    CATEGORIA_TARIFA_MAXIMA_REQUERIDA(1104, "Falta la tarifa máxima"),
    CATEGORIA_TARIFA_MAXIMA_INVALIDA(1105,
            "La tarifa máxima no puede ser menor que la tarifa mínima"),
    CATEGORIA_COMISION_REQUERIDA(1106, "Falta el porcentaje de comisión"),
    CATEGORIA_COMISION_INVALIDA(1107,
            "El porcentaje de comisión debe estar entre 0 % y 100 %"),
    CATEGORIA_NOMBRE_DUPLICADO(1108, "El nombre \"{0}\" ya está en uso"),

    // Seguridad 2000 - 2999
    NO_AUTORIZADO(401, "No autorizado");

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
