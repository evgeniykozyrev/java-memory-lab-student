package lab;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LabTest {
    @Test
    void generatorIsReproducible() {
        RequestGenerator first = new RequestGenerator(300);
        RequestGenerator second = new RequestGenerator(300);
        for (long id = 1; id <= 4; id++) {
            Request a = first.next();
            Request b = second.next();
            assertEquals(id, a.id());
            assertEquals(id, b.id());
            assertEquals(300, a.payloadSize());
            assertEquals(a.payloadSize(), b.payloadSize());
            for (int i = 0; i < a.payloadSize(); i++) {
                assertEquals(a.payloadByte(i), b.payloadByte(i));
            }
        }
    }

    @Test
    void checksumMatchesKnownBytes() {
        RequestProcessor processor = new RequestProcessor();
        assertEquals(3057449933L, processor.process(new Request(1, 4)));
        assertEquals(2388835059L, processor.process(new Request(254, 4)));
    }

    @Test
    void historyPreservesOrder() {
        RequestHistory history = new RecentRequestHistory(3);
        history.add(new Request(4, 1));
        history.add(new Request(2, 1));
        assertEquals(2, history.size());
        assertEquals(List.of(4L, 2L), history.snapshotIds());
        assertThrows(NullPointerException.class, () -> history.add(null));
    }

    @Test
    void historySnapshotIsIndependent() {
        RequestHistory history = new RecentRequestHistory(3);
        history.add(new Request(1, 1));
        List<Long> snapshot = history.snapshotIds();
        history.add(new Request(2, 1));
        assertEquals(List.of(1L), snapshot);
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        assertEquals(List.of(1L, 2L), history.snapshotIds());
    }
}
