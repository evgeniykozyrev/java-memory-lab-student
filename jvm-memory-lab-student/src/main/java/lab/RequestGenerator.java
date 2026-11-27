package lab;

public final class RequestGenerator {
    private final int payloadBytes;
    private long lastId;

    public RequestGenerator(int payloadBytes) {
        if (payloadBytes <= 0) {
            throw new IllegalArgumentException("Размер payload должен быть положительным");
        }
        this.payloadBytes = payloadBytes;
    }

    public Request next() {
        lastId = Math.incrementExact(lastId);
        return new Request(lastId, payloadBytes);
    }
}
