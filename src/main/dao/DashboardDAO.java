package main.dao;

import main.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Read-only SQL for the Dashboard's "Recent Cases" table. */
public class DashboardDAO {

    /**
     * The most recently filed cases (newest FilingDt first, then highest CaseId).
     * Each row = {CaseId, Title, Type, Court, Judge, FilingDt, Status}.
     */
    public List<Object[]> getRecentCases(int limit) throws SQLException {
        String sql = "SELECT c.CaseId, c.CaseTitle, c.CaseType, ct.CourtName, j.JudgeName, "
                   + "c.FilingDt, c.CaseStatus "
                   + "FROM cases c "
                   + "LEFT JOIN court ct ON c.CourtId = ct.CourtId "
                   + "LEFT JOIN judge j ON c.JudgeId = j.JudgeId "
                   + "ORDER BY c.FilingDt DESC, c.CaseId DESC LIMIT ?";
        List<Object[]> rows = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[] {
                            rs.getInt(1),
                            nz(rs.getString(2)),
                            nz(rs.getString(3)),
                            nz(rs.getString(4)),
                            nz(rs.getString(5)),
                            nz(rs.getString(6)),   // DATE read as yyyy-MM-dd text
                            nz(rs.getString(7))
                    });
                }
            }
        }
        return rows;
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}