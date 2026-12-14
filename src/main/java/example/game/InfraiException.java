package example.game;

final class InfraiException extends Exception {
    private final String code;
    private final int status;

    InfraiException(String code, String message, int status) {
        super(message);
        this.code = code;
        this.status = status;
    }

    String code() { return code; }
    int status() { return status; }
}
