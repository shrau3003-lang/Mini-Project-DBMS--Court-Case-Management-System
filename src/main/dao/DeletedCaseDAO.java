package main.dao;

import main.DBConnection;
import main.model.DeletedCase;
import main.util.DbUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * READ-ONLY access to the deleted_cases audit table.
 * This class has no insert, update or delete method on purpose:
 * rows are written only by the AfterCaseDelete trigger in MySQL.
 */
public class DeletedCaseDAO {

    private static final String SELECT_BASE =
            "SELECT CaseId, CourtId, JudgeId, CaseTitle, CaseType, CaseDis, FilingDt, CaseStatus, DeletedAt "
          + "FROM deleted_cases ";

    /** Search by case ID, court ID, judge ID, title, type or status. Newest deletions first. */
    public List<DeletedCase> search(String keyword) throws SQLException {
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        StringBuilder sql = new StringBuilder(SELECT_BASE);
        if (hasKeyword) {
            sql.append("WHERE CAST(CaseId AS CHAR) LIKE ? OR CAST(CourtId AS CHAR) LIKE ? ")
               .append("OR CAST(JudgeId AS CHAR) LIKE ? OR CaseTitle LIKE ? OR CaseType LIKE ? ")
               .append("OR CaseStatus LIKE ? ");
        }
        sql.append("ORDER BY DeletedAt DESC, CaseId");

        List<DeletedCase> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            if (hasKeyword) {
                String like = "%" + keyword.trim() + "%";
                for (int i = 1; i <= 6; i++) {
                    ps.setString(i, like);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private DeletedCase mapRow(ResultSet rs) throws SQLException {
        DeletedCase d = new DeletedCase();
        d.setCaseId(DbUtil.getNullableInt(rs, "CaseId"));
        d.setCourtId(DbUtil.getNullableInt(rs, "CourtId"));
        d.setJudgeId(DbUtil.getNullableInt(rs, "JudgeId"));
        d.setCaseTitle(rs.getString("CaseTitle"));
        d.setCaseType(rs.getString("CaseType"));
        d.setCaseDis(rs.getString("CaseDis"));
        d.setFilingDt(DbUtil.getNullableDate(rs, "FilingDt"));
        d.setCaseStatus(rs.getString("CaseStatus"));
        Timestamp ts = rs.getTimestamp("DeletedAt");
        d.setDeletedAt(ts == null ? null : ts.toLocalDateTime());
        return d;
    }
}