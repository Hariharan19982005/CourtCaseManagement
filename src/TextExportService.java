import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TextExportService {

    public static boolean exportCasesToText(List<Case> cases, String filePath, String exportType) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            // Write header
            writer.println("=".repeat(80));
            writer.println("COURT CASE MANAGEMENT SYSTEM");
            writer.println(exportType.toUpperCase());
            writer.println("Generated on: " + timestamp);
            writer.println("=".repeat(80));
            writer.println();

            // Write summary
            writer.printf("Total Cases: %d%n", cases.size());
            long urgentCount = cases.stream().filter(c -> "URGENT".equals(c.getPriority())).count();
            long pendingCount = cases.stream().filter(c -> "PENDING".equals(c.getStatus())).count();
            writer.printf("Urgent Cases: %d | Pending Cases: %d%n", urgentCount, pendingCount);
            writer.println();

            // Write table header
            writer.printf("%-15s %-25s %-12s %-15s %-8s %-12s %-12s%n",
                    "Case ID", "Title", "Type", "Judge", "Priority", "Status", "Filing Date");
            writer.println("-".repeat(100));

            // Write cases
            for (Case caseObj : cases) {
                writer.printf("%-15s %-25s %-12s %-15s %-8s %-12s %-12s%n",
                        caseObj.getCaseId(),
                        truncate(caseObj.getCaseTitle(), 23),
                        caseObj.getCaseType(),
                        truncate(caseObj.getJudgeName(), 13),
                        caseObj.getPriority(),
                        caseObj.getStatus(),
                        caseObj.getFilingDate()
                );
            }

            writer.println();
            writer.println("=".repeat(80));
            writer.println("END OF REPORT");

            return true;

        } catch (IOException e) {
            System.err.println("Error exporting to text: " + e.getMessage());
            return false;
        }
    }

    public static boolean exportCaseDetailsToText(Case caseObj, String filePath) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            writer.println("=".repeat(60));
            writer.println("CASE DETAILS REPORT");
            writer.println("Case: " + caseObj.getCaseId());
            writer.println("Generated on: " + timestamp);
            writer.println("=".repeat(60));
            writer.println();

            writer.printf("%-15s: %s%n", "Case ID", caseObj.getCaseId());
            writer.printf("%-15s: %s%n", "Title", caseObj.getCaseTitle());
            writer.printf("%-15s: %s%n", "Type", caseObj.getCaseType());
            writer.printf("%-15s: %s%n", "Judge", caseObj.getJudgeName());
            writer.printf("%-15s: %s%n", "Priority", caseObj.getPriority());
            writer.printf("%-15s: %s%n", "Status", caseObj.getStatus());
            writer.printf("%-15s: %s%n", "Filing Date", caseObj.getFilingDate());

            if (caseObj.getLastUpdated() != null) {
                writer.printf("%-15s: %s%n", "Last Updated", caseObj.getLastUpdated());
            }

            if (caseObj.getDescription() != null && !caseObj.getDescription().isEmpty()) {
                writer.println();
                writer.println("Description:");
                writer.println("-".repeat(40));
                writer.println(caseObj.getDescription());
            }

            writer.println();
            writer.println("=".repeat(60));
            writer.println("END OF REPORT");

            return true;

        } catch (IOException e) {
            System.err.println("Error exporting case details: " + e.getMessage());
            return false;
        }
    }

    private static String truncate(String text, int length) {
        if (text == null) return "";
        return text.length() > length ? text.substring(0, length - 3) + "..." : text;
    }
}