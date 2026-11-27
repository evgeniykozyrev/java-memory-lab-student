package lab;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class WorkloadRunner {
    private static final Set<String> OPTIONS = Set.of(
            "--count", "--payload-bytes", "--history-limit",
            "--report-every", "--batch-sleep-ms");

    public static void main(String[] args) {
        if (args.length == 1 && args[0].equals("--help")) {
            System.out.println("""
                    java -jar build/libs/jvm-memory-lab.jar [параметры]
                      --count N (6000, допускается 0)
                      --payload-bytes N (16384)
                      --history-limit N (200)
                      --report-every N (100)
                      --batch-sleep-ms N (250, допускается 0)
                    """);
            return;
        }
        try {
            System.out.println(run(args));
        } catch (IllegalArgumentException failure) {
            System.err.println("Ошибка: " + failure.getMessage());
            System.exit(1);
        } catch (InterruptedException failure) {
            Thread.currentThread().interrupt();
            System.err.println("Запуск прерван");
            System.exit(1);
        }
    }

    static Result run(String... args) throws InterruptedException {
        Map<String, String> options = parse(args);
        int count = number(options, "--count", 6000, 0);
        int payloadBytes = number(options, "--payload-bytes", 16384, 1);
        int historyLimit = number(options, "--history-limit", 200, 1);
        int reportEvery = number(options, "--report-every", 100, 1);
        int batchSleepMs = number(options, "--batch-sleep-ms", 250, 0);
        RequestHistory history = new RecentRequestHistory(historyLimit);
        RequestGenerator generator = new RequestGenerator(payloadBytes);
        RequestProcessor processor = new RequestProcessor();
        long checksum = 0;

        for (int i = 0; i < count; i++) {
            Request request = generator.next();
            checksum += processor.process(request);
            history.add(request);

            int processed = i + 1;
            if (processed < count && processed % reportEvery == 0) {
                System.out.println("processed=" + processed);
                if (batchSleepMs > 0) {
                    Thread.sleep(batchSleepMs);
                }
            }
        }

        return new Result(count, history.size(), checksum);
    }

    private static Map<String, String> parse(String[] args) {
        Map<String, String> options = new HashMap<>();
        for (int i = 0; i < args.length; i += 2) {
            String option = args[i];
            if (!OPTIONS.contains(option)) {
                throw new IllegalArgumentException("Неизвестный аргумент " + option + ". Справка: --help");
            }
            if (i + 1 == args.length || args[i + 1].isBlank() || args[i + 1].startsWith("--")) {
                throw new IllegalArgumentException("Укажите значение для " + option);
            }
            if (options.putIfAbsent(option, args[i + 1]) != null) {
                throw new IllegalArgumentException("Повторный аргумент " + option);
            }
        }
        return options;
    }

    private static int number(Map<String, String> options, String key, int defaultValue, int min) {
        String value = options.getOrDefault(key, Integer.toString(defaultValue));
        try {
            int parsed = Integer.parseInt(value);
            if (parsed >= min) {
                return parsed;
            }
        } catch (NumberFormatException ignored) {
            // Для обоих случаев используем одно сообщение о допустимом диапазоне
        }
        throw new IllegalArgumentException(key + ": ожидается целое число от " + min + " до " + Integer.MAX_VALUE);
    }

    record Result(int processed, int historySize, long checksum) {
        @Override
        public String toString() {
            return "processed=" + processed + ", historySize=" + historySize + ", checksum=" + checksum;
        }
    }
}
