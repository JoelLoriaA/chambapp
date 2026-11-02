package cr.ac.ucr.chambapp.exception;

public enum ErrorCode {

    // Validaciones generales 1000 - 1999
    ERROR_NO_IDENTIFICADO(1001, "Error no identificado"),
    CAMPOS_REQUERIDOS(1002, "Faltan campos obligatorios"),
    ERROR_DESCONOCIDO(1003, "Error desconocido"),

    // Seguridad 2000 - 2999
    NO_AUTORIZADO(401, "No autorizado"),

    // Prestadores y categorías 3000 - 3999
    CATEGORIA_DUPLICADA(3001, "El nombre de la categoría ya está en uso"),
    TARIFA_MINIMA_INVALIDA(3002, "La tarifa mínima debe ser mayor que ₡0"),
    RANGO_TARIFA_INVALIDO(3003, "La tarifa máxima no puede ser menor que la tarifa mínima"),
    COMISION_FUERA_DE_RANGO(3004, "El porcentaje de comisión debe estar entre 0 % y 100 %");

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
