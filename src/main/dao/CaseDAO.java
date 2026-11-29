package main.dao;

import main.DBConnection;
import main.model.LegalCase;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * All SQL for the cases table.
 * Methods throw SQLException; the UI shows the message and keeps the old table data.
 *
 * Triggers in your database (so NOT repeated here):
 *  - AfterCaseDelete copies a deleted case into deleted_cases.
 *  - AfterJudgementInsert sets CaseStatus = 'Completed'.
 */
public class CaseDAO {

    private static final String SELECT_BASE =
            "SELECT c.CaseId, c.CourtId, c.JudgeId, c.CaseTitle, c.CaseType, c.CaseDis, "
          + "c.FilingDt, c.CaseStatus, ct.CourtName, j.JudgeName "
          + "FROM cases c "
          + "LEFT JOIN court ct ON c.CourtId = ct.CourtId "
          + "LEFT JOIN judge j ON c.JudgeId = j.JudgeId ";

    // ------------------------------------------------------------ READ

    public List<LegalCase> getAll() throws SQLException {
        return search(null, null, null);
    }

    /**
     * Search by CaseId or CaseTitle (partial match) and optionally filter
     * by status and type. Pass null (or empty) to skip a condition.
     */
    public List<LegalCase> search(String keyword, String status, String type) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE 1=1 ");
        List<String> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (CAST(c.CaseId AS CHAR) LIKE ? OR c.CaseTitle LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
        }
        if (status != null && !status.isEmpty()) {
            sql.append("AND c.CaseStatus = ? ");
            params.add(status);
        }
        if (type != null && !type.isEmpty()) {
            sql.append("AND c.CaseType = ? ");
            params.add(type);
        }
        sql.append("ORDER BY c.CaseId");

        List<LegalCase> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /** Returns null if the case no longer exists. */
    public LegalCase getById(int caseId) throws SQLException {
        String sql = SELECT_BASE + "WHERE c.CaseId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, caseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** No AUTO_INCREMENT in your table, so we suggest MAX(CaseId) + 1. */
    public int getNextId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(CaseId), 0) + 1 FROM cases";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    /** Distinct CaseType values that already exist (used by dropdowns). */
    public List<String> getCaseTypes() throws SQLException {
        String sql = "SELECT DISTINCT CaseType FROM cases "
                   + "WHERE CaseType IS NOT NULL AND CaseType <> '' ORDER BY CaseType";
        List<String> types = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                types.add(rs.getString(1));
            }
        }
        return types;
    }

    // ------------------------------------------------------------ WRITE

    public void insert(LegalCase c) throws SQLException {
        String sql = "INSERT INTO cases "
                   + "(CaseId, CourtId, JudgeId, CaseTitle, CaseType, CaseDis, FilingDt, CaseStatus) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, c.getCaseId());
            setNullableInt(ps, 2, c.getCourtId());
            setNullableInt(ps, 3, c.getJudgeId());
            ps.setString(4, c.getCaseTitle());
            setNullableString(ps, 5, c.getCaseType());
            setNullableString(ps, 6, c.getCaseDis());
            setNullableDate(ps, 7, c);
            setNullableString(ps, 8, c.getCaseStatus());
            ps.executeUpdate();
        }
    }

    /** Returns the number of rows changed (0 means the case does not exist any more). */
    public int update(LegalCase c) throws SQLException {
        String sql = "UPDATE cases SET CourtId = ?, JudgeId = ?, CaseTitle = ?, CaseType = ?, "
                   + "CaseDis = ?, FilingDt = ?, CaseStatus = ? WHERE CaseId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setNullableInt(ps, 1, c.getCourtId());
            setNullableInt(ps, 2, c.getJudgeId());
            ps.setString(3, c.getCaseTitle());
            setNullableString(ps, 4, c.getCaseType());
            setNullableString(ps, 5, c.getCaseDis());
            setNullableDate(ps, 6, c);
            setNullableString(ps, 7, c.getCaseStatus());
            ps.setInt(8, c.getCaseId());
            return ps.executeUpdate();
        }
    }

    /**
     * Deletes only the cases row. MySQL then (a) cascades to hearing, judgement,
     * cases_client and cases_lawyer and (b) fires AfterCaseDelete, which saves a
     * copy of the case in deleted_cases.
     */
    public int delete(int caseId) throws SQLException {
        String sql = "DELETE FROM cases WHERE CaseId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, caseId);
            return ps.executeUpdate();
        }
    }

    // ------------------------------------------------------------ RELATED DATA

    /** Returns {hearings, judgements, client links, lawyer links} for a case. */
    public int[] getRelatedCounts(int caseId) throws SQLException {
        String sql = "SELECT (SELECT COUNT(*) FROM hearing      WHERE CaseId = ?), "
                   + "       (SELECT COUNT(*) FROM judgement    WHERE CaseId = ?), "
                   + "       (SELECT COUNT(*) FROM cases_client WHERE CaseId = ?), "
                   + "       (SELECT COUNT(*) FROM cases_lawyer WHERE CaseId = ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) {
                ps.setInt(i, caseId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new int[] { rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getInt(4) };
            }
        }
    }

    /** Clients linked to a case, as readable text lines. */
    public List<String> getClientsOfCase(int caseId) throws SQLException {
        String sql = "SELECT c.ClientId, c.ClientName, c.Role "
                   + "FROM cases_client cc JOIN client c ON cc.ClientId = c.ClientId "
                   + "WHERE cc.CaseId = ? ORDER BY c.ClientName";
        List<String> lines = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, caseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lines.add(rs.getInt(1) + " - " + rs.getString(2) + " (" + nz(rs.getString(3)) + ")");
                }
            }
        }
        return lines;
    }

    /** Lawyers linked to a case, with their start and end dates. */
    public List<String> getLawyersOfCase(int caseId) throws SQLException {
        String sql = "SELECT l.LawyerId, l.LawyerName, l.Role, cl.StartingDt, cl.EndDt "
                   + "FROM cases_lawyer cl JOIN lawyer l ON cl.LawyerId = l.LawyerId "
                   + "WHERE cl.CaseId = ? ORDER BY l.LawyerName";
        List<String> lines = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, caseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lines.add(rs.getInt(1) + " - " + rs.getString(2) + " (" + nz(rs.getString(3)) + ")"
                            + "  from " + nz(rs.getString(4)) + " to " + nz(rs.getString(5)));
                }
            }
        }
        return lines;
    }

    // ------------------------------------------------------------ HELPERS

    private LegalCase mapRow(ResultSet rs) throws SQLException {
        LegalCase c = new LegalCase();
        c.setCaseId(rs.getInt("CaseId"));

        int courtId = rs.getInt("CourtId");
        c.setCourtId(rs.wasNull() ? null : courtId);

        int judgeId = rs.getInt("JudgeId");
        c.setJudgeId(rs.wasNull() ? null : judgeId);

        c.setCaseTitle(rs.getString("CaseTitle"));
        c.setCaseType(rs.getString("CaseType"));
        c.setCaseDis(rs.getString("CaseDis"));

        Date filing = rs.getDate("FilingDt");
        c.setFilingDt(filing == null ? null : filing.toLocalDate());

        c.setCaseStatus(rs.getString("CaseStatus"));
        c.setCourtName(rs.getString("CourtName"));
        c.setJudgeName(rs.getString("JudgeName"));
        return c;
    }

    private static void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, value);
        }
    }

    private static void setNullableString(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value);
        }
    }

    private static void setNullableDate(PreparedStatement ps, int index, LegalCase c) throws SQLException {
        if (c.getFilingDt() == null) {
            ps.setNull(index, Types.DATE);
        } else {
            ps.setDate(index, Date.valueOf(c.getFilingDt()));
        }
    }

    private static String nz(String s) {
        return s == null ? "-" : s;
    }
}