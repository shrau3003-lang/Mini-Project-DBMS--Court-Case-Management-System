package main.dao;

import main.DBConnection;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Read-only SQL for the Reports page. Every method only runs SELECT statements
 * or CALLs your existing stored functions and procedures.
 * Column names come from your SHOW CREATE TABLE output.
 */
public class ReportDAO {

    /** Column titles plus rows, ready to put into a JTable. */
    public static class Result {
        public final String[] columns;
        public final List<Object[]> rows;

        Result(String[] columns, List<Object[]> rows) {
            this.columns = columns;
            this.rows = rows;
        }
    }

    // ------------------------------------------------------------ summary cards

    /** Returns {total cases, pending cases, completed cases, total hearings, total judgements}. */
    public int[] getSummaryCounts() throws SQLException {
        String sql = "SELECT (SELECT COUNT(*) FROM cases), "
                   + "       (SELECT COUNT(*) FROM cases WHERE CaseStatus = 'Pending'), "
                   + "       (SELECT COUNT(*) FROM cases WHERE CaseStatus = 'Completed'), "
                   + "       (SELECT COUNT(*) FROM hearing), "
                   + "       (SELECT COUNT(*) FROM judgement)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return new int[] { rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getInt(4), rs.getInt(5) };
        }
    }

    // ------------------------------------------------------------ case reports

    public Result casesByStatus() throws SQLException {
        return run("SELECT COALESCE(CaseStatus, '(none)') AS Status, COUNT(*) AS Cases "
                 + "FROM cases GROUP BY COALESCE(CaseStatus, '(none)') ORDER BY Cases DESC");
    }

    /** DaysSinceFiling is plain SQL (DATEDIFF), not your PendingCaseAge function. */
    public Result pendingCases() throws SQLException {
        return run("SELECT c.CaseId, c.CaseTitle, c.CaseType, ct.CourtName, j.JudgeName, "
                 + "c.FilingDt, DATEDIFF(CURDATE(), c.FilingDt) AS DaysSinceFiling "
                 + "FROM cases c "
                 + "LEFT JOIN court ct ON c.CourtId = ct.CourtId "
                 + "LEFT JOIN judge j ON c.JudgeId = j.JudgeId "
                 + "WHERE c.CaseStatus = 'Pending' ORDER BY c.FilingDt, c.CaseId");
    }

    public Result completedCases() throws SQLException {
        return run("SELECT c.CaseId, c.CaseTitle, c.CaseType, ct.CourtName, j.JudgeName, c.FilingDt "
                 + "FROM cases c "
                 + "LEFT JOIN court ct ON c.CourtId = ct.CourtId "
                 + "LEFT JOIN judge j ON c.JudgeId = j.JudgeId "
                 + "WHERE c.CaseStatus = 'Completed' ORDER BY c.CaseId");
    }

    public Result casesByCourt() throws SQLException {
        return run("SELECT COALESCE(ct.CourtName, '(no court)') AS Court, "
                 + "COUNT(c.CaseId) AS TotalCases, "
                 + "SUM(c.CaseStatus = 'Pending') AS Pending, "
                 + "SUM(c.CaseStatus = 'Completed') AS Completed "
                 + "FROM cases c LEFT JOIN court ct ON c.CourtId = ct.CourtId "
                 + "GROUP BY ct.CourtId, ct.CourtName ORDER BY TotalCases DESC");
    }

    public Result casesByJudge() throws SQLException {
        return run("SELECT COALESCE(j.JudgeName, '(no judge)') AS Judge, "
                 + "COUNT(c.CaseId) AS TotalCases, "
                 + "SUM(c.CaseStatus = 'Pending') AS Pending, "
                 + "SUM(c.CaseStatus = 'Completed') AS Completed "
                 + "FROM cases c LEFT JOIN judge j ON c.JudgeId = j.JudgeId "
                 + "GROUP BY j.JudgeId, j.JudgeName ORDER BY TotalCases DESC");
    }

    // ------------------------------------------------------------ hearing reports

    public Result hearingsByStatus() throws SQLException {
        return run("SELECT COALESCE(HearingStatus, '(none)') AS Status, COUNT(*) AS Hearings "
                 + "FROM hearing GROUP BY COALESCE(HearingStatus, '(none)') ORDER BY Hearings DESC");
    }

    public Result hearingsForCase(int caseId) throws SQLException {
        return run("SELECT HearingId, HearingDt, HearingTime, CourtRoom, HearingStatus, NextDt, proceeding "
                 + "FROM hearing WHERE CaseId = ? ORDER BY HearingDt, HearingId", caseId);
    }

    // ------------------------------------------------------------ people reports

    public Result lawyerWiseCases() throws SQLException {
        return run("SELECT l.LawyerId, l.LawyerName, c.CaseId, c.CaseTitle, c.CaseStatus, "
                 + "cl.StartingDt, cl.EndDt "
                 + "FROM cases_lawyer cl "
                 + "JOIN lawyer l ON cl.LawyerId = l.LawyerId "
                 + "JOIN cases c ON cl.CaseId = c.CaseId "
                 + "ORDER BY l.LawyerName, c.CaseId");
    }

    public Result clientWiseCases() throws SQLException {
        return run("SELECT cu.ClientId, cu.ClientName, cu.Role, c.CaseId, c.CaseTitle, c.CaseStatus "
                 + "FROM cases_client cc "
                 + "JOIN client cu ON cc.ClientId = cu.ClientId "
                 + "JOIN cases c ON cc.CaseId = c.CaseId "
                 + "ORDER BY cu.ClientName, c.CaseId");
    }

    // ------------------------------------------------------------ judgement report

    public Result judgementDetails() throws SQLException {
        return run("SELECT jg.JudgementId, jg.CaseId, c.CaseTitle, jg.JudgementDt, "
                 + "jg.Decision, jg.JudgementSum, c.CaseStatus "
                 + "FROM judgement jg JOIN cases c ON jg.CaseId = c.CaseId "
                 + "ORDER BY jg.JudgementDt DESC, jg.JudgementId");
    }

    // ------------------------------------------------------------ routine reports
    // These only CALL your existing functions and procedures. They never create or change them.

    /** Uses your TotalHearings function for every case. */
    public Result hearingsPerCase() throws SQLException {
        return run("SELECT c.CaseId, c.CaseTitle, c.CaseStatus, "
                 + "TotalHearings(c.CaseId) AS TotalHearings "
                 + "FROM cases c ORDER BY c.CaseId");
    }

    /** Uses your PendingCaseAge function. It returns NULL for non-pending cases, so only Pending ones are listed. */
    public Result pendingCaseAges() throws SQLException {
        return run("SELECT c.CaseId, c.CaseTitle, c.FilingDt, "
                 + "PendingCaseAge(c.CaseId) AS AgeInDays "
                 + "FROM cases c WHERE c.CaseStatus = 'Pending' "
                 + "ORDER BY AgeInDays DESC, c.CaseId");
    }

    /** Calls the GetCaseDetails procedure. */
    public Result caseDetails(int caseId) throws SQLException {
        return runCall("{CALL GetCaseDetails(?)}", caseId);
    }

    /** Calls the GetClientCaseReport procedure. */
    public Result clientCaseReport(int clientId) throws SQLException {
        return runCall("{CALL GetClientCaseReport(?)}", clientId);
    }

    /** Runs a stored procedure that takes one INT parameter and returns one result set. */
    private Result runCall(String call, int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             CallableStatement cs = con.prepareCall(call)) {
            cs.setInt(1, id);
            boolean hasResultSet = cs.execute();
            if (!hasResultSet) {
                return new Result(new String[0], new ArrayList<Object[]>());
            }
            try (ResultSet rs = cs.getResultSet()) {
                ResultSetMetaData meta = rs.getMetaData();
                int n = meta.getColumnCount();
                String[] columns = new String[n];
                for (int i = 0; i < n; i++) {
                    columns[i] = meta.getColumnLabel(i + 1);
                }
                List<Object[]> rows = new ArrayList<>();
                while (rs.next()) {
                    Object[] row = new Object[n];
                    for (int i = 0; i < n; i++) {
                        Object value = rs.getObject(i + 1);
                        row[i] = value == null ? "" : value;
                    }
                    rows.add(row);
                }
                return new Result(columns, rows);
            }
        }
    }

    // ------------------------------------------------------------ shared runner

    /**
     * Runs one fixed SELECT. Values go in through PreparedStatement parameters.
     * The SQL text is always written in this class, never typed by the user.
     */
    private Result run(String sql, Object... params) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                int n = meta.getColumnCount();
                String[] columns = new String[n];
                for (int i = 0; i < n; i++) {
                    columns[i] = meta.getColumnLabel(i + 1);
                }
                List<Object[]> rows = new ArrayList<>();
                while (rs.next()) {
                    Object[] row = new Object[n];
                    for (int i = 0; i < n; i++) {
                        Object value = rs.getObject(i + 1);
                        row[i] = value == null ? "" : value;
                    }
                    rows.add(row);
                }
                return new Result(columns, rows);
            }
        }
    }
}