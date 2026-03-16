package api;

public class RiotApiException extends Exception {
    private final int statusCode;

    public RiotApiException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return this.statusCode;
    }
}
