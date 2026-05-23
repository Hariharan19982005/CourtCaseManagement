import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Comparator;

public class CaseService {
    private Connection connection;

    public CaseService() {
        this.connection = DatabaseConnection.getConnection();
    }

    public boolean addCase(Case caseObj) {
        String sql = "INSERT INTO cases (case_id, case_title, case_type, judge_name, priority, filing_date, status, description) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, caseObj.getCaseId());
            stmt.setString(2, caseObj.getCaseTitle());
            stmt.setString(3, caseObj.getCaseType());
            stmt.setString(4, caseObj.getJudgeName());
            stmt.setString(5, caseObj.getPriority());
            stmt.setDate(6, Date.valueOf(caseObj.getFilingDate()));
            stmt.setString(7, caseObj.getStatus());


            stmt.setString(8, caseObj.getDescription());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error adding case: " + e.getMessage());
            return false;
        }
    }

    public boolean updateCase(Case caseObj) {
        String sql = "UPDATE cases SET case_title=?, case_type=?, judge_name=?, priority=?, filing_date=?, status=?, description=? WHERE case_id=?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, caseObj.getCaseTitle());
            stmt.setString(2, caseObj.getCaseType());
            stmt.setString(3, caseObj.getJudgeName());
            stmt.setString(4, caseObj.getPriority());
            stmt.setDate(5, Date.valueOf(caseObj.getFilingDate()));
            stmt.setString(6, caseObj.getStatus());
            stmt.setString(7, caseObj.getDescription());
            stmt.setString(8, caseObj.getCaseId());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error updating case: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteCase(String caseId) {
        String sql = "DELETE FROM cases WHERE case_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, caseId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting case: " + e.getMessage());
            return false;
        }
    }

    public List<Case> getAllCases() {
        List<Case> cases = new ArrayList<>();
        String sql = "SELECT * FROM cases ORDER BY filing_date DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Case caseObj = extractCaseFromResultSet(rs);
                cases.add(caseObj);
            }
        } catch (SQLException e) {
            System.err.println("Error getting all cases: " + e.getMessage());
        }
        return cases;
    }

    public Case searchCaseById(String caseId) {
        String sql = "SELECT * FROM cases WHERE case_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, caseId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractCaseFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error searching case by ID: " + e.getMessage());
        }
        return null;
    }

    public List<Case> searchCasesByJudge(String judgeName) {
        List<Case> cases = new ArrayList<>();
        String sql = "SELECT * FROM cases WHERE judge_name LIKE ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, "%" + judgeName + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Case caseObj = extractCaseFromResultSet(rs);
                cases.add(caseObj);
            }
        } catch (SQLException e) {
            System.err.println("Error searching cases by judge: " + e.getMessage());
        }
        return cases;
    }

    public List<Case> getUrgentCases() {
        List<Case> urgentCases = new ArrayList<>();
        String sql = "SELECT * FROM cases WHERE priority IN ('HIGH', 'URGENT') AND status != 'COMPLETED' ORDER BY priority DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Case caseObj = extractCaseFromResultSet(rs);
                urgentCases.add(caseObj);
            }
        } catch (SQLException e) {
            System.err.println("Error getting urgent cases: " + e.getMessage());
        }
        return urgentCases;
    }

    public List<Case> getCasesByStatus(String status) {
        List<Case> cases = new ArrayList<>();
        String sql = "SELECT * FROM cases WHERE status = ? ORDER BY filing_date DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, status);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Case caseObj = extractCaseFromResultSet(rs);
                cases.add(caseObj);
            }
        } catch (SQLException e) {
            System.err.println("Error getting cases by status: " + e.getMessage());
        }
        return cases;
    }

    public HashMap<String, Integer> getDashboardStats() {
        HashMap<String, Integer> stats = new HashMap<>();
        String sql = "SELECT status, COUNT(*) as count FROM cases GROUP BY status";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            int totalCases = 0;
            while (rs.next()) {
                String status = rs.getString("status");
                int count = rs.getInt("count");
                stats.put(status, count);
                totalCases += count;
            }
            stats.put("TOTAL", totalCases);

            String urgentSql = "SELECT COUNT(*) as urgent_count FROM cases WHERE priority IN ('HIGH', 'URGENT') AND status != 'COMPLETED'";
            try (Statement urgentStmt = connection.createStatement();
                 ResultSet urgentRs = urgentStmt.executeQuery(urgentSql)) {
                if (urgentRs.next()) {
                    stats.put("URGENT", urgentRs.getInt("urgent_count"));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error getting dashboard stats: " + e.getMessage());
        }
        return stats;
    }

    public PriorityQueue<Case> getCasesByPriority() {
        PriorityQueue<Case> priorityQueue = new PriorityQueue<>(new Comparator<Case>() {
            @Override
            public int compare(Case c1, Case c2) {
                HashMap<String, Integer> priorityOrder = new HashMap<>();
                priorityOrder.put("URGENT", 4);
                priorityOrder.put("HIGH", 3);
                priorityOrder.put("MEDIUM", 2);
                priorityOrder.put("LOW", 1);

                return Integer.compare(
                        priorityOrder.getOrDefault(c2.getPriority(), 0),
                        priorityOrder.getOrDefault(c1.getPriority(), 0)
                );
            }
        });

        priorityQueue.addAll(getAllCases());
        return priorityQueue;
    }

    private Case extractCaseFromResultSet(ResultSet rs) throws SQLException {
        Case caseObj = new Case();
        caseObj.setCaseId(rs.getString("case_id"));
        caseObj.setCaseTitle(rs.getString("case_title"));
        caseObj.setCaseType(rs.getString("case_type"));
        caseObj.setJudgeName(rs.getString("judge_name"));
        caseObj.setPriority(rs.getString("priority"));
        caseObj.setFilingDate(rs.getDate("filing_date").toLocalDate());
        caseObj.setStatus(rs.getString("status"));
        caseObj.setDescription(rs.getString("description"));
        caseObj.setLastUpdated(rs.getTimestamp("last_updated"));
        return caseObj;
    }
}