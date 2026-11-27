package lab;

public final class Request {
    private final long id;
    private final byte[] payload;

    public Request(long id, int payloadBytes) {
        if (id <= 0 || payloadBytes <= 0) {
            throw new IllegalArgumentException("ID и размер payload должны быть положительными");
        }
        this.id = id;
        this.payload = new byte[payloadBytes];
        for (int i = 0; i < payload.length; i++) {
            payload[i] = (byte) (id + i);
        }
    }

    public long id() {
        return id;
    }

    public int payloadSize() {
        return payload.length;
    }

    public int payloadByte(int index) {
        return Byte.toUnsignedInt(payload[index]);
    }
}
