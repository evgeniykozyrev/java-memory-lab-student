package lab;

import java.util.List;

public interface RequestHistory {
    void add(Request request);
    int size();
    List<Long> snapshotIds();
}
