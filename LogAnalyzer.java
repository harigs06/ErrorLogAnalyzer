import java.io.*;
import java.util.*;

class ErrorEntry {
    String message;
    int count;

    ErrorEntry(String message, int count) {
        this.message = message;
        this.count = count;
    }
}

public class LogAnalyzer {

    private static final String ERROR_KEYWORD = "ERROR";
    private static final int TOP_K = 3;

    public static void main(String[] args) {

        String filePath = "/home/user/Desktop/java-projects/ErrorLogging/sample.log";

        Map<String, Integer> errorFrequency = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;

            while ((line = br.readLine()) != null) {

                if (line.contains(ERROR_KEYWORD)) {
                    String normalizedError = normalize(line);
                    errorFrequency.put(
                            normalizedError,
                            errorFrequency.getOrDefault(normalizedError, 0) + 1
                    );
                }
            }
        } catch (IOException e) {
            System.out.println("Failed to read log file");
            return;
        }

        PriorityQueue<ErrorEntry> pq = new PriorityQueue<>(
                (a, b) -> b.count - a.count
        );

        for (Map.Entry<String, Integer> entry : errorFrequency.entrySet()) {
            pq.offer(new ErrorEntry(entry.getKey(), entry.getValue()));
        }

        System.out.println("Top " + TOP_K + " Errors:");
        for (int i = 0; i < TOP_K && !pq.isEmpty(); i++) {
            ErrorEntry e = pq.poll();
            System.out.println((i + 1) + ". " + e.message + " -> " + e.count);
        }
    }

    private static String normalize(String logLine) {

        // Split into 4 parts: date, time, level, message
        String[] parts = logLine.split(" ", 4);

        if (parts.length < 4) return logLine;

        String level = parts[2];
        String message = parts[3];

        // Normalize only IDs inside the message
        message = message.replaceAll("\\d+", "<id>");

        return level + " " + message;
    }

}
