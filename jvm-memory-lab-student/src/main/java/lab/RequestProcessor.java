package lab;

import java.util.zip.CRC32;

public final class RequestProcessor {
    public long process(Request request) {
        CRC32 checksum = new CRC32();
        for (int i = 0; i < request.payloadSize(); i++) {
            checksum.update(request.payloadByte(i));
        }
        return checksum.getValue();
    }
}
