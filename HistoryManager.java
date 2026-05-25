package core;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class HistoryManager {

    public static class HistoryEntry {
        private final String expression;
        private final String result;
        private final String timestamp;
        private final String fullTimestamp;

        public HistoryEntry(String expression, String result) {
            this.expression = expression;
            this.result = result;
            LocalDateTime now = LocalDateTime.now();
            this.timestamp = now.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            this.fullTimestamp = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }

        public String getExpression() { return expression; }
        public String getResult()     { return result; }
        public String getTimestamp()  { return timestamp; }
        public String getFullTimestamp() { return fullTimestamp; }

        @Override
        public String toString() {
            return "[" + timestamp + "]  " + expression + " = " + result;
        }
    }

    private static final List<HistoryEntry> historyList = new ArrayList<>();
    private static final int MAX_HISTORY = 200;

    public static void addHistory(String expression, String result) {
        historyList.add(new HistoryEntry(expression, result));
        if (historyList.size() > MAX_HISTORY) historyList.remove(0);
    }

    public static List<HistoryEntry> getHistory() {
        return new ArrayList<>(historyList);
    }

    public static void removeHistoryEntry(int index) {
        if (index >= 0 && index < historyList.size()) historyList.remove(index);
    }

    public static void clearAllHistory() {
        historyList.clear();
    }

    /** Export history as plain text. Returns the file path written. */
    public static String exportAsTXT(String filePath) throws IOException {
        try (FileWriter fw = new FileWriter(filePath)) {
            fw.write("BASE CALCULATOR — HISTORY EXPORT\n");
            fw.write("Generated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "\n");
            fw.write("=".repeat(60) + "\n\n");
            for (HistoryEntry e : historyList) {
                fw.write("[" + e.getFullTimestamp() + "]\n");
                fw.write("  Expression : " + e.getExpression() + "\n");
                fw.write("  Result     : " + e.getResult() + "\n\n");
            }
            fw.write("=".repeat(60) + "\n");
            fw.write("Total records: " + historyList.size() + "\n");
        }
        return filePath;
    }

    /** Export history as CSV. Returns the file path written. */
    public static String exportAsCSV(String filePath) throws IOException {
        try (FileWriter fw = new FileWriter(filePath)) {
            fw.write("Timestamp,Expression,Result\n");
            for (HistoryEntry e : historyList) {
                String expr = e.getExpression().replace("\"", "\"\"");
                String res  = e.getResult().replace("\"", "\"\"");
                fw.write("\"" + e.getFullTimestamp() + "\",\"" + expr + "\",\"" + res + "\"\n");
            }
        }
        return filePath;
    }
}