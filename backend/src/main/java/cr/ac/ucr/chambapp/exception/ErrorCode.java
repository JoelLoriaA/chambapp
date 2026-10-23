package cr.ac.ucr.chambapp.exception;

public enum ErrorCode {

    // Validaciones generales 1000 - 1999
    ERROR_NO_IDENTIFICADO(1001, "Error no identificado"),
    CAMPOS_REQUERIDOS(1002, "Faltan campos obligatorios"),
    ERROR_DESCONOCIDO(1003, "Error desconocido"),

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
