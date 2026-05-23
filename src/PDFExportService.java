import javax.swing.*;
import java.awt.*;
import java.awt.print.*;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PDFExportService {

    public static boolean exportCasesToPDF(List<Case> cases, String filePath, String exportType) {
        try {
            // Create a temporary frame for printing
            JFrame tempFrame = new JFrame();
            tempFrame.setSize(800, 600);

            // Create a printable panel
            PrintablePanel printablePanel = new PrintablePanel(cases, exportType);
            tempFrame.add(printablePanel);
            tempFrame.pack();

            // Create printer job
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setJobName("Court Cases Export - " + exportType);

            // Set printable component
            job.setPrintable(printablePanel);

            // Show print dialog
            if (job.printDialog()) {
                job.print();
                return true;
            }

            return false;

        } catch (Exception e) {
            System.err.println("Error creating PDF: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public static boolean exportCaseDetailsToPDF(Case caseObj, String filePath) {
        try {
            JFrame tempFrame = new JFrame();
            tempFrame.setSize(600, 400);

            CaseDetailsPrintablePanel printablePanel = new CaseDetailsPrintablePanel(caseObj);
            tempFrame.add(printablePanel);
            tempFrame.pack();

            PrinterJob job = PrinterJob.getPrinterJob();
            job.setJobName("Case Details - " + caseObj.getCaseId());
            job.setPrintable(printablePanel);

            if (job.printDialog()) {
                job.print();
                return true;
            }
            return false;

        } catch (Exception e) {
            System.err.println("Error creating case details PDF: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}

// Printable Panel for Cases Table
class PrintablePanel extends JPanel implements Printable {
    private List<Case> cases;
    private String title;
    private String exportDate;

    public PrintablePanel(List<Case> cases, String title) {
        this.cases = cases;
        this.title = title;
        this.exportDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(800, 600));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Enable anti-aliasing for better text quality
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int y = 50;

        // Draw header
        g2d.setFont(new Font("Arial", Font.BOLD, 20));
        g2d.setColor(Color.BLUE);
        g2d.drawString("COURT CASE MANAGEMENT SYSTEM", 50, y);
        y += 30;

        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        g2d.setColor(Color.BLACK);
        g2d.drawString(title, 50, y);
        y += 25;

        g2d.setFont(new Font("Arial", Font.ITALIC, 12));
        g2d.setColor(Color.GRAY);
        g2d.drawString("Generated on: " + exportDate, 50, y);
        y += 40;

        // Draw table headers
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        g2d.setColor(Color.DARK_GRAY);
        g2d.fillRect(50, y, 700, 25);
        g2d.setColor(Color.WHITE);

        String[] headers = {"Case ID", "Title", "Type", "Judge", "Priority", "Status", "Filing Date"};
        int[] columnWidths = {80, 150, 80, 100, 70, 90, 80};
        int x = 50;

        for (int i = 0; i < headers.length; i++) {
            g2d.drawString(headers[i], x + 5, y + 17);
            x += columnWidths[i];
        }

        y += 25;

        // Draw table rows
        g2d.setFont(new Font("Arial", Font.PLAIN, 10));
        for (Case caseObj : cases) {
            if (y > 700) break;

            // Alternate row colors
            if (cases.indexOf(caseObj) % 2 == 0) {
                g2d.setColor(new Color(240, 240, 240));
            } else {
                g2d.setColor(Color.WHITE);
            }
            g2d.fillRect(50, y, 700, 20);

            g2d.setColor(Color.BLACK);
            x = 50;

            // Draw cell data
            g2d.drawString(caseObj.getCaseId(), x + 5, y + 15);
            x += columnWidths[0];

            String title = caseObj.getCaseTitle();
            if (title.length() > 25) title = title.substring(0, 22) + "...";
            g2d.drawString(title, x + 5, y + 15);
            x += columnWidths[1];

            g2d.drawString(caseObj.getCaseType(), x + 5, y + 15);
            x += columnWidths[2];

            g2d.drawString(caseObj.getJudgeName(), x + 5, y + 15);
            x += columnWidths[3];

            if ("URGENT".equals(caseObj.getPriority())) {
                g2d.setColor(Color.RED);
            } else if ("HIGH".equals(caseObj.getPriority())) {
                g2d.setColor(Color.ORANGE);
            }
            g2d.drawString(caseObj.getPriority(), x + 5, y + 15);
            g2d.setColor(Color.BLACK);
            x += columnWidths[4];

            g2d.drawString(caseObj.getStatus(), x + 5, y + 15);
            x += columnWidths[5];

            g2d.drawString(caseObj.getFilingDate().toString(), x + 5, y + 15);

            y += 20;
        }

        // Draw footer
        g2d.setFont(new Font("Arial", Font.ITALIC, 10));
        g2d.setColor(Color.GRAY);
        g2d.drawString("Total cases: " + cases.size(), 50, y + 30);
        g2d.drawString("Confidential Document - Court Case Management System", 50, y + 45);
    }

    @Override
    public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) throws PrinterException {
        if (pageIndex > 0) {
            return NO_SUCH_PAGE;
        }

        Graphics2D g2d = (Graphics2D) graphics;
        g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());

        // Scale to fit page
        double scaleX = pageFormat.getImageableWidth() / getWidth();
        double scaleY = pageFormat.getImageableHeight() / getHeight();
        double scale = Math.min(scaleX, scaleY);
        g2d.scale(scale, scale);

        paint(g2d);
        return PAGE_EXISTS;
    }
}

// Printable Panel for Case Details
class CaseDetailsPrintablePanel extends JPanel implements Printable {
    private Case caseObj;
    private String exportDate;

    public CaseDetailsPrintablePanel(Case caseObj) {
        this.caseObj = caseObj;
        this.exportDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(500, 400));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int y = 50;

        // Header
        g2d.setFont(new Font("Arial", Font.BOLD, 18));
        g2d.setColor(Color.BLUE);
        g2d.drawString("CASE DETAILS REPORT", 50, y);
        y += 30;

        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        g2d.setColor(Color.BLACK);
        g2d.drawString("Case: " + caseObj.getCaseId(), 50, y);
        y += 40;

        g2d.setFont(new Font("Arial", Font.ITALIC, 10));
        g2d.setColor(Color.GRAY);
        g2d.drawString("Generated on: " + exportDate, 50, y);
        y += 30;

        // Details
        g2d.setFont(new Font("Arial", Font.BOLD, 12));

        drawDetail(g2d, "Case ID:", caseObj.getCaseId(), 50, y);
        y += 25;
        drawDetail(g2d, "Case Title:", caseObj.getCaseTitle(), 50, y);
        y += 25;
        drawDetail(g2d, "Case Type:", caseObj.getCaseType(), 50, y);
        y += 25;
        drawDetail(g2d, "Judge:", caseObj.getJudgeName(), 50, y);
        y += 25;
        drawDetail(g2d, "Priority:", caseObj.getPriority(), 50, y);
        y += 25;
        drawDetail(g2d, "Status:", caseObj.getStatus(), 50, y);
        y += 25;
        drawDetail(g2d, "Filing Date:", caseObj.getFilingDate().toString(), 50, y);
        y += 40;

        // Description
        if (caseObj.getDescription() != null && !caseObj.getDescription().isEmpty()) {
            g2d.setFont(new Font("Arial", Font.BOLD, 12));
            g2d.drawString("Description:", 50, y);
            y += 20;

            g2d.setFont(new Font("Arial", Font.PLAIN, 11));
            String description = caseObj.getDescription();
            // Simple text wrapping
            int maxWidth = 400;
            String[] words = description.split(" ");
            StringBuilder line = new StringBuilder();

            for (String word : words) {
                if (g2d.getFontMetrics().stringWidth(line + word) < maxWidth) {
                    line.append(word).append(" ");
                } else {
                    g2d.drawString(line.toString(), 50, y);
                    y += 15;
                    line = new StringBuilder(word + " ");
                }
            }
            if (line.length() > 0) {
                g2d.drawString(line.toString(), 50, y);
            }
        }

        // Footer
        y += 30;
        g2d.setFont(new Font("Arial", Font.ITALIC, 9));
        g2d.setColor(Color.GRAY);
        g2d.drawString("Confidential Case Document - Do not distribute", 50, y);
    }

    private void drawDetail(Graphics2D g2d, String label, String value, int x, int y) {
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        g2d.drawString(label, x, y);

        g2d.setFont(new Font("Arial", Font.PLAIN, 12));
        g2d.drawString(value != null ? value : "N/A", x + 100, y);
    }

    @Override
    public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) throws PrinterException {
        if (pageIndex > 0) {
            return NO_SUCH_PAGE;
        }

        Graphics2D g2d = (Graphics2D) graphics;
        g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());

        double scaleX = pageFormat.getImageableWidth() / getWidth();
        double scaleY = pageFormat.getImageableHeight() / getHeight();
        double scale = Math.min(scaleX, scaleY);
        g2d.scale(scale, scale);

        paint(g2d);
        return PAGE_EXISTS;
    }
}