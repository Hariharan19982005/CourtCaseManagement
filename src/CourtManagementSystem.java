import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Desktop;
import java.io.File;
import java.util.List;

public class CourtManagementSystem extends JFrame {
    private CaseService caseService;
    private JTable casesTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> searchTypeCombo;

    public CourtManagementSystem() {
        caseService = new CaseService();
        initializeUI();
        loadAllCases();
        showDashboard();
    }

    private void initializeUI() {
        setTitle("Court Case Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel headerLabel = new JLabel("Court Case Management System", JLabel.CENTER);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 24));
        headerLabel.setForeground(Color.BLUE);
        mainPanel.add(headerLabel, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Dashboard", createDashboardPanel());
        tabbedPane.addTab("Manage Cases", createCasesPanel());
        tabbedPane.addTab("Search Cases", createSearchPanel());

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JPanel createDashboardPanel() {
        JPanel dashboardPanel = new JPanel(new BorderLayout());

        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        HashMap<String, Integer> stats = caseService.getDashboardStats();

        statsPanel.add(createStatCard("Total Cases", String.valueOf(stats.getOrDefault("TOTAL", 0)), Color.BLUE));
        statsPanel.add(createStatCard("Pending Cases", String.valueOf(stats.getOrDefault("PENDING", 0)), Color.ORANGE));
        statsPanel.add(createStatCard("In Progress", String.valueOf(stats.getOrDefault("IN_PROGRESS", 0)), Color.YELLOW));
        statsPanel.add(createStatCard("Completed", String.valueOf(stats.getOrDefault("COMPLETED", 0)), Color.GREEN));
        statsPanel.add(createStatCard("Dismissed", String.valueOf(stats.getOrDefault("DISMISSED", 0)), Color.GRAY));
        statsPanel.add(createStatCard("Urgent Cases", String.valueOf(stats.getOrDefault("URGENT", 0)), Color.RED));

        dashboardPanel.add(statsPanel, BorderLayout.NORTH);

        JPanel urgentPanel = new JPanel(new BorderLayout());
        urgentPanel.setBorder(BorderFactory.createTitledBorder("Urgent Cases (High Priority)"));

        String[] urgentColumns = {"Case ID", "Title", "Judge", "Priority", "Status", "Filing Date"};
        DefaultTableModel urgentModel = new DefaultTableModel(urgentColumns, 0);
        JTable urgentTable = new JTable(urgentModel);

        List<Case> urgentCases = caseService.getUrgentCases();
        for (Case caseObj : urgentCases) {
            urgentModel.addRow(new Object[]{
                    caseObj.getCaseId(),
                    caseObj.getCaseTitle(),
                    caseObj.getJudgeName(),
                    caseObj.getPriority(),
                    caseObj.getStatus(),
                    caseObj.getFilingDate()
            });
        }

        urgentPanel.add(new JScrollPane(urgentTable), BorderLayout.CENTER);
        dashboardPanel.add(urgentPanel, BorderLayout.CENTER);

        return dashboardPanel;
    }

    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createLineBorder(color, 2));
        card.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel valueLabel = new JLabel(value, JLabel.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 24));
        valueLabel.setForeground(color);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createCasesPanel() {
        JPanel casesPanel = new JPanel(new BorderLayout());

        JPanel toolbarPanel = new JPanel(new FlowLayout());

        JButton addButton = new JButton("➕ Add New Case");
        JButton editButton = new JButton("✏️ Edit Selected Case");
        JButton deleteButton = new JButton("🗑️ Delete Case");
        JButton refreshButton = new JButton("🔄 Refresh");

        JButton allButton = new JButton("📋 All Cases");
        JButton pendingButton = new JButton("⏳ Pending");
        JButton completedButton = new JButton("✅ Completed");
        JButton urgentButton = new JButton("🚨 Urgent");

        // Style buttons
        Color primaryColor = new Color(41, 128, 185);
        addButton.setBackground(primaryColor);
        addButton.setForeground(Color.WHITE);
        editButton.setBackground(new Color(39, 174, 96));
        editButton.setForeground(Color.WHITE);
        deleteButton.setBackground(new Color(231, 76, 60));
        deleteButton.setForeground(Color.WHITE);
        refreshButton.setBackground(new Color(149, 165, 166));
        refreshButton.setForeground(Color.WHITE);

        toolbarPanel.add(addButton);
        toolbarPanel.add(editButton);
        toolbarPanel.add(deleteButton);
        toolbarPanel.add(refreshButton);
        toolbarPanel.add(new JSeparator(SwingConstants.VERTICAL));
        toolbarPanel.add(allButton);
        toolbarPanel.add(pendingButton);
        toolbarPanel.add(completedButton);
        toolbarPanel.add(urgentButton);

        // Add export buttons
        addExportButtons(toolbarPanel);

        casesPanel.add(toolbarPanel, BorderLayout.NORTH);

        String[] columns = {"Case ID", "Title", "Type", "Judge", "Priority", "Status", "Filing Date", "Description"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        casesTable = new JTable(tableModel);
        casesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        casesTable.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(casesTable);
        casesPanel.add(scrollPane, BorderLayout.CENTER);

        addButton.addActionListener(e -> showAddCaseDialog());
        editButton.addActionListener(e -> showEditCaseDialog());
        deleteButton.addActionListener(e -> deleteSelectedCase());
        refreshButton.addActionListener(e -> loadAllCases());

        allButton.addActionListener(e -> loadAllCases());
        pendingButton.addActionListener(e -> loadCasesByStatus("PENDING"));
        completedButton.addActionListener(e -> loadCasesByStatus("COMPLETED"));
        urgentButton.addActionListener(e -> showUrgentCases());

        return casesPanel;
    }

    private void addExportButtons(JPanel toolbarPanel) {
        JButton exportAllPDF = new JButton("📊 PDF");
        JButton exportAllTXT = new JButton("📄 TXT");
        JButton exportSelected = new JButton("🔍 Export Selected");
        JButton exportUrgent = new JButton("🚨 Urgent PDF");

        // Style buttons
        Color pdfColor = new Color(220, 53, 69);
        Color txtColor = new Color(40, 167, 69);

        exportAllPDF.setBackground(pdfColor);
        exportAllPDF.setForeground(Color.WHITE);
        exportAllTXT.setBackground(txtColor);
        exportAllTXT.setForeground(Color.WHITE);
        exportSelected.setBackground(new Color(255, 193, 7));
        exportSelected.setForeground(Color.BLACK);
        exportUrgent.setBackground(new Color(220, 53, 69));
        exportUrgent.setForeground(Color.WHITE);

        toolbarPanel.add(new JSeparator(SwingConstants.VERTICAL));
        toolbarPanel.add(exportAllPDF);
        toolbarPanel.add(exportAllTXT);
        toolbarPanel.add(exportSelected);
        toolbarPanel.add(exportUrgent);

        // Add action listeners
        exportAllPDF.addActionListener(e -> exportAllCasesToPDF());
        exportAllTXT.addActionListener(e -> exportAllCasesToTXT());
        exportSelected.addActionListener(e -> exportSelectedCase());
        exportUrgent.addActionListener(e -> exportUrgentCases());
    }
    // Export Methods
    private void exportAllCasesToPDF() {
        List<Case> allCases = caseService.getAllCases();
        if (allCases.isEmpty()) {
            showMessage("No cases available to export!", "Export", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = createFileChooser("Export All Cases as PDF", "All_Cases_Report.pdf", "pdf");

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String filePath = getFilePathWithExtension(fileChooser, ".pdf");
            boolean success = PDFExportService.exportCasesToPDF(allCases, filePath, "All Cases Report");
            showExportResult(success, filePath, "All cases");
        }
    }

    private void exportAllCasesToTXT() {
        List<Case> allCases = caseService.getAllCases();
        if (allCases.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No cases available to export!", "Export", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export All Cases as Text");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Text Files (*.txt)", "txt"));
        fileChooser.setSelectedFile(new File("All_Cases_Report.txt"));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".txt")) {
                filePath += ".txt";
            }

            boolean success = TextExportService.exportCasesToText(allCases, filePath, "All Cases Report");

            if (success) {
                int response = JOptionPane.showConfirmDialog(this,
                        "All cases exported successfully to:\n" + filePath +
                                "\n\nWould you like to open the text file?",
                        "Export Successful",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.INFORMATION_MESSAGE);

                if (response == JOptionPane.YES_OPTION) {
                    openFile(filePath);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to export cases to text file!",
                        "Export Failed",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportSelectedCase() {
        int selectedRow = casesTable.getSelectedRow();
        if (selectedRow == -1) {
            showMessage("Please select a case to export!", "Export", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String caseId = (String) tableModel.getValueAt(selectedRow, 0);
        Case caseObj = caseService.searchCaseById(caseId);

        if (caseObj != null) {
            // Ask for format
            String[] options = {"PDF Format", "Text Format"};
            int choice = JOptionPane.showOptionDialog(this,
                    "Choose export format for case " + caseId,
                    "Export Case",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]);

            if (choice == 0) { // PDF
                JFileChooser fileChooser = createFileChooser("Export Case Details as PDF",
                        caseId + "_Details.pdf", "pdf");
                if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                    String filePath = getFilePathWithExtension(fileChooser, ".pdf");
                    boolean success = PDFExportService.exportCaseDetailsToPDF(caseObj, filePath);
                    showExportResult(success, filePath, "Case details");
                }
            } else if (choice == 1) { // Text
                JFileChooser fileChooser = createFileChooser("Export Case Details as Text",
                        caseId + "_Details.txt", "txt");
                if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                    String filePath = getFilePathWithExtension(fileChooser, ".txt");
                    boolean success = TextExportService.exportCaseDetailsToText(caseObj, filePath);
                    showExportResult(success, filePath, "Case details");
                }
            }
        }
    }

    private void exportUrgentCases() {
        List<Case> urgentCases = caseService.getUrgentCases();
        if (urgentCases.isEmpty()) {
            showMessage("No urgent cases to export!", "Export", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = createFileChooser("Export Urgent Cases", "Urgent_Cases_Report.pdf", "pdf");

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String filePath = getFilePathWithExtension(fileChooser, ".pdf");
            boolean success = PDFExportService.exportCasesToPDF(urgentCases, filePath, "Urgent Cases Report");
            showExportResult(success, filePath, "Urgent cases");
        }
    }

    // Helper methods for export
    private JFileChooser createFileChooser(String title, String defaultFileName, String extension) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle(title);
        fileChooser.setFileFilter(new FileNameExtensionFilter(
                extension.toUpperCase() + " Files (*." + extension + ")", extension));
        fileChooser.setSelectedFile(new File(defaultFileName));
        fileChooser.setApproveButtonText("Export");
        return fileChooser;
    }

    private String getFilePathWithExtension(JFileChooser fileChooser, String extension) {
        String filePath = fileChooser.getSelectedFile().getAbsolutePath();
        if (!filePath.toLowerCase().endsWith(extension)) {
            filePath += extension;
        }
        return filePath;
    }

    private void showExportResult(boolean success, String filePath, String exportType) {
        if (success) {
            int response = JOptionPane.showConfirmDialog(this,
                    exportType + " exported successfully to:\n" + filePath +
                            "\n\nWould you like to open the file?",
                    "Export Successful",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE);

            if (response == JOptionPane.YES_OPTION) {
                openFile(filePath);
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Failed to export " + exportType.toLowerCase() + "!",
                    "Export Failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openFile(String filePath) {
        try {
            File file = new File(filePath);
            if (file.exists() && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "File created successfully, but could not open automatically.\n" +
                            "Location: " + filePath,
                    "File Ready",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showMessage(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }

    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new BorderLayout());

        JPanel searchControlPanel = new JPanel(new FlowLayout());
        searchField = new JTextField(20);
        searchTypeCombo = new JComboBox<>(new String[]{"Case ID", "Judge Name"});
        JButton searchButton = new JButton("🔍 Search");
        JButton clearButton = new JButton("🗑️ Clear");
        JButton exportSearchButton = new JButton("📊 Export Search Results");

        // Style buttons
        searchButton.setBackground(new Color(52, 152, 219));
        searchButton.setForeground(Color.WHITE);
        exportSearchButton.setBackground(new Color(155, 89, 182));
        exportSearchButton.setForeground(Color.WHITE);

        searchControlPanel.add(new JLabel("Search by:"));
        searchControlPanel.add(searchTypeCombo);
        searchControlPanel.add(searchField);
        searchControlPanel.add(searchButton);
        searchControlPanel.add(clearButton);
        searchControlPanel.add(exportSearchButton);

        searchPanel.add(searchControlPanel, BorderLayout.NORTH);

        String[] searchColumns = {"Case ID", "Title", "Type", "Judge", "Priority", "Status", "Filing Date"};
        DefaultTableModel searchModel = new DefaultTableModel(searchColumns, 0);
        JTable searchTable = new JTable(searchModel);

        searchPanel.add(new JScrollPane(searchTable), BorderLayout.CENTER);

        searchButton.addActionListener(e -> {
            String searchText = searchField.getText().trim();
            String searchType = (String) searchTypeCombo.getSelectedItem();
            searchModel.setRowCount(0);

            if (!searchText.isEmpty()) {
                if ("Case ID".equals(searchType)) {
                    Case caseObj = caseService.searchCaseById(searchText);
                    if (caseObj != null) {
                        searchModel.addRow(new Object[]{
                                caseObj.getCaseId(),
                                caseObj.getCaseTitle(),
                                caseObj.getCaseType(),
                                caseObj.getJudgeName(),
                                caseObj.getPriority(),
                                caseObj.getStatus(),
                                caseObj.getFilingDate()
                        });
                    } else {
                        JOptionPane.showMessageDialog(this, "Case not found!", "Search Result", JOptionPane.INFORMATION_MESSAGE);
                    }
                } else if ("Judge Name".equals(searchType)) {
                    List<Case> cases = caseService.searchCasesByJudge(searchText);
                    for (Case caseObj : cases) {
                        searchModel.addRow(new Object[]{
                                caseObj.getCaseId(),
                                caseObj.getCaseTitle(),
                                caseObj.getCaseType(),
                                caseObj.getJudgeName(),
                                caseObj.getPriority(),
                                caseObj.getStatus(),
                                caseObj.getFilingDate()
                        });
                    }
                    if (cases.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "No cases found for judge: " + searchText, "Search Result", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            }
        });

        clearButton.addActionListener(e -> {
            searchField.setText("");
            searchModel.setRowCount(0);
        });

        exportSearchButton.addActionListener(e -> exportSearchResults());

        return searchPanel;
    }

    private void exportSearchResults() {
        String searchText = searchField.getText().trim();
        if (searchText.isEmpty()) {
            showMessage("Please enter search criteria first!", "Export", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<Case> searchResults;
        String searchType = (String) searchTypeCombo.getSelectedItem();

        if ("Case ID".equals(searchType)) {
            Case caseObj = caseService.searchCaseById(searchText);
            searchResults = caseObj != null ? List.of(caseObj) : List.of();
        } else {
            searchResults = caseService.searchCasesByJudge(searchText);
        }

        if (searchResults.isEmpty()) {
            showMessage("No search results to export!", "Export", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = createFileChooser("Export Search Results", "Search_Results.pdf", "pdf");

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String filePath = getFilePathWithExtension(fileChooser, ".pdf");
            String exportTitle = "SEARCH RESULTS - " + searchType.toUpperCase() + ": " + searchText;
            boolean success = PDFExportService.exportCasesToPDF(searchResults, filePath, exportTitle);
            showExportResult(success, filePath, "Search results");
        }
    }

    private void showAddCaseDialog() {
        JDialog dialog = new JDialog(this, "Add New Case", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridLayout(9, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField caseIdField = new JTextField();
        JTextField titleField = new JTextField();
        JTextField typeField = new JTextField();
        JTextField judgeField = new JTextField();
        JComboBox<String> priorityCombo = new JComboBox<>(new String[]{"LOW", "MEDIUM", "HIGH", "URGENT"});
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"PENDING", "IN_PROGRESS", "COMPLETED", "DISMISSED"});
        JTextField dateField = new JTextField(LocalDate.now().toString());
        JTextArea descriptionArea = new JTextArea(3, 20);

        panel.add(new JLabel("Case ID:"));
        panel.add(caseIdField);
        panel.add(new JLabel("Case Title:"));
        panel.add(titleField);
        panel.add(new JLabel("Case Type:"));
        panel.add(typeField);
        panel.add(new JLabel("Judge Name:"));
        panel.add(judgeField);
        panel.add(new JLabel("Priority:"));
        panel.add(priorityCombo);
        panel.add(new JLabel("Status:"));
        panel.add(statusCombo);
        panel.add(new JLabel("Filing Date (YYYY-MM-DD):"));
        panel.add(dateField);
        panel.add(new JLabel("Description:"));
        panel.add(new JScrollPane(descriptionArea));

        JButton saveButton = new JButton("Save Case");
        JButton cancelButton = new JButton("Cancel");

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        saveButton.addActionListener(e -> {
            try {
                Case newCase = new Case(
                        caseIdField.getText(),
                        titleField.getText(),
                        typeField.getText(),
                        judgeField.getText(),
                        (String) priorityCombo.getSelectedItem(),
                        LocalDate.parse(dateField.getText()),
                        (String) statusCombo.getSelectedItem(),
                        descriptionArea.getText()
                );

                if (caseService.addCase(newCase)) {
                    JOptionPane.showMessageDialog(dialog, "Case added successfully!");
                    dialog.dispose();
                    loadAllCases();
                    showDashboard();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to add case. Case ID might already exist.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    private void showEditCaseDialog() {
        int selectedRow = casesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a case to edit.");
            return;
        }

        String caseId = (String) tableModel.getValueAt(selectedRow, 0);
        Case caseObj = caseService.searchCaseById(caseId);

        if (caseObj == null) {
            JOptionPane.showMessageDialog(this, "Case not found!");
            return;
        }

        JDialog dialog = new JDialog(this, "Edit Case", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridLayout(9, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField caseIdField = new JTextField(caseObj.getCaseId());
        caseIdField.setEditable(false);
        JTextField titleField = new JTextField(caseObj.getCaseTitle());
        JTextField typeField = new JTextField(caseObj.getCaseType());
        JTextField judgeField = new JTextField(caseObj.getJudgeName());
        JComboBox<String> priorityCombo = new JComboBox<>(new String[]{"LOW", "MEDIUM", "HIGH", "URGENT"});
        priorityCombo.setSelectedItem(caseObj.getPriority());
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"PENDING", "IN_PROGRESS", "COMPLETED", "DISMISSED"});
        statusCombo.setSelectedItem(caseObj.getStatus());
        JTextField dateField = new JTextField(caseObj.getFilingDate().toString());
        JTextArea descriptionArea = new JTextArea(caseObj.getDescription(), 3, 20);

        panel.add(new JLabel("Case ID:"));
        panel.add(caseIdField);
        panel.add(new JLabel("Case Title:"));
        panel.add(titleField);
        panel.add(new JLabel("Case Type:"));
        panel.add(typeField);
        panel.add(new JLabel("Judge Name:"));
        panel.add(judgeField);
        panel.add(new JLabel("Priority:"));
        panel.add(priorityCombo);
        panel.add(new JLabel("Status:"));
        panel.add(statusCombo);
        panel.add(new JLabel("Filing Date (YYYY-MM-DD):"));
        panel.add(dateField);
        panel.add(new JLabel("Description:"));
        panel.add(new JScrollPane(descriptionArea));

        JButton saveButton = new JButton("Update Case");
        JButton cancelButton = new JButton("Cancel");

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        saveButton.addActionListener(e -> {
            try {
                Case updatedCase = new Case(
                        caseIdField.getText(),
                        titleField.getText(),
                        typeField.getText(),
                        judgeField.getText(),
                        (String) priorityCombo.getSelectedItem(),
                        LocalDate.parse(dateField.getText()),
                        (String) statusCombo.getSelectedItem(),
                        descriptionArea.getText()
                );

                if (caseService.updateCase(updatedCase)) {
                    JOptionPane.showMessageDialog(dialog, "Case updated successfully!");
                    dialog.dispose();
                    loadAllCases();
                    showDashboard();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to update case.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    private void deleteSelectedCase() {
        int selectedRow = casesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a case to delete.");
            return;
        }

        String caseId = (String) tableModel.getValueAt(selectedRow, 0);
        String caseTitle = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete case:\n" + caseId + " - " + caseTitle + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (caseService.deleteCase(caseId)) {
                JOptionPane.showMessageDialog(this, "Case deleted successfully!");
                loadAllCases();
                showDashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete case.");
            }
        }
    }

    private void loadAllCases() {
        tableModel.setRowCount(0);
        List<Case> cases = caseService.getAllCases();
        for (Case caseObj : cases) {
            tableModel.addRow(new Object[]{
                    caseObj.getCaseId(),
                    caseObj.getCaseTitle(),
                    caseObj.getCaseType(),
                    caseObj.getJudgeName(),
                    caseObj.getPriority(),
                    caseObj.getStatus(),
                    caseObj.getFilingDate(),
                    caseObj.getDescription()
            });
        }
    }

    private void loadCasesByStatus(String status) {
        tableModel.setRowCount(0);
        List<Case> cases = caseService.getCasesByStatus(status);
        for (Case caseObj : cases) {
            tableModel.addRow(new Object[]{
                    caseObj.getCaseId(),
                    caseObj.getCaseTitle(),
                    caseObj.getCaseType(),
                    caseObj.getJudgeName(),
                    caseObj.getPriority(),
                    caseObj.getStatus(),
                    caseObj.getFilingDate(),
                    caseObj.getDescription()
            });
        }
    }

    private void showUrgentCases() {
        tableModel.setRowCount(0);
        List<Case> urgentCases = caseService.getUrgentCases();
        for (Case caseObj : urgentCases) {
            tableModel.addRow(new Object[]{
                    caseObj.getCaseId(),
                    caseObj.getCaseTitle(),
                    caseObj.getCaseType(),
                    caseObj.getJudgeName(),
                    caseObj.getPriority(),
                    caseObj.getStatus(),
                    caseObj.getFilingDate(),
                    caseObj.getDescription()
            });
        }
    }

    private void showDashboard() {
        // Refresh dashboard
    }

    // FIXED MAIN METHOD - Simple version without look and feel
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new CourtManagementSystem().setVisible(true);
        });
    }
}