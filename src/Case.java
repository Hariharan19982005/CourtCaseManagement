import java.time.LocalDate;
import java.sql.Timestamp;

public class Case {
    private String caseId;
    private String caseTitle;
    private String caseType;
    private String judgeName;
    private String priority;
    private LocalDate filingDate;
    private String status;
    private String description;
    private Timestamp lastUpdated;
//constructor
    public Case() {}

    public Case(String caseId, String caseTitle, String caseType, String judgeName,
                String priority, LocalDate filingDate, String status, String description) {
        this.caseId = caseId;
        this.caseTitle = caseTitle;
        this.caseType = caseType;
        this.judgeName = judgeName;
        this.priority = priority;
        this.filingDate = filingDate;
        this.status = status;
        this.description = description;
    }

    // Getters and Setters
    public String getCaseId() { return caseId; }
    public void setCaseId(String caseId) { this.caseId = caseId; }

    public String getCaseTitle() { return caseTitle; }
    public void setCaseTitle(String caseTitle) { this.caseTitle = caseTitle; }

    public String getCaseType() { return caseType; }
    public void setCaseType(String caseType) { this.caseType = caseType; }

    public String getJudgeName() { return judgeName; }
    public void setJudgeName(String judgeName) { this.judgeName = judgeName; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public LocalDate getFilingDate() { return filingDate; }
    public void setFilingDate(LocalDate filingDate) { this.filingDate = filingDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Timestamp getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(Timestamp lastUpdated) { this.lastUpdated = lastUpdated; }

    @Override
    public String toString() {
        return "Case{" +
                "caseId='" + caseId + '\'' +
                ", caseTitle='" + caseTitle + '\'' +
                ", priority='" + priority + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}