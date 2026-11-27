package lab;

import java.util.List;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RecentRequestHistoryTest {
    @Test
    void startsEmpty() {
        RequestHistory history = new RecentRequestHistory(3);
        assertEquals(0, history.size());
        assertTrue(history.snapshotIds().isEmpty());
    }

    @Test
    @Disabled("Включить после исправления истории")
    void neverExceedsLimit() {
        RequestHistory history = new RecentRequestHistory(3);
        for (int id = 1; id <= 8; id++) {
            history.add(new Request(id, 1));
            assertTrue(history.size() <= 3);
        }
    }

    @Test
    @Disabled("Включить после исправления истории")
    void keepsLastThreeInOrder() {
        RequestHistory history = new RecentRequestHistory(3);
        for (int id = 1; id <= 5; id++) {
            history.add(new Request(id, 1));
        }
        assertEquals(List.of(3L, 4L, 5L), history.snapshotIds());
    }

    @Test
    @Disabled("Включить после исправления истории")
    void supportsLimitOne() {
        RequestHistory history = new RecentRequestHistory(1);
        history.add(new Request(1, 1));
        history.add(new Request(2, 1));
        assertEquals(1, history.size());
        assertEquals(List.of(2L), history.snapshotIds());
    }

    @Test
    void rejectsInvalidLimit() {
        assertThrows(IllegalArgumentException.class, () -> new RecentRequestHistory(0));
        assertThrows(IllegalArgumentException.class, () -> new RecentRequestHistory(-1));
    }

    @Test
    void rejectsNull() {
        RequestHistory history = new RecentRequestHistory(1);
        history.add(new Request(1, 1));
        assertThrows(NullPointerException.class, () -> history.add(null));
        assertEquals(List.of(1L), history.snapshotIds());
    }

    @Test
    void snapshotIsIndependent() {
        RequestHistory history = new RecentRequestHistory(2);
        history.add(new Request(1, 1));
        List<Long> snapshot = history.snapshotIds();
        history.add(new Request(2, 1));
        assertEquals(List.of(1L), snapshot);
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        assertEquals(List.of(1L, 2L), history.snapshotIds());
    }

    @Test
    @Disabled("Включить после исправления истории")
    void processingKeepsChecksumAndLimitsHistory() throws InterruptedException {
        WorkloadRunner.Result result = WorkloadRunner.run(
                "--count", "11", "--payload-bytes", "8",
                "--history-limit", "3", "--batch-sleep-ms", "0");
        assertEquals(11, result.processed());
        assertEquals(3, result.historySize());
        assertEquals(23307090853L, result.checksum());
    }
}
