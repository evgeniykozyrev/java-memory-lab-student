package lab;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class RecentRequestHistory implements RequestHistory {
    private final List<Request> requests = new ArrayList<>();

    public RecentRequestHistory(int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("Лимит истории должен быть положительным");
        }
    }

    @Override
    public void add(Request request) {
        requests.add(Objects.requireNonNull(request));
    }

    @Override
    public int size() {
        return requests.size();
    }

    @Override
    public List<Long> snapshotIds() {
        return requests.stream().map(Request::id).toList();
    }
}
