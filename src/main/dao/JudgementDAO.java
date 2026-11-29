package main.dao;

import main.DBConnection;
import main.model.Judgement;
import main.util.DbUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * All SQL for the judgement table. The primary key is (JudgementId, CaseId).
 * The case status is NOT changed here: the AfterJudgementInsert trigger in MySQL does that.
 */
public class JudgementDAO {

    private static final String SELECT_BASE =
            "SELECT j.JudgementId, j.CaseId, c.CaseTitle, j.JudgementDt, j.Decision, j.JudgementSum "
          + "FROM judgement j JOIN cases c ON j.CaseId = c.CaseId ";

    /** Search by JudgementId or CaseId (partial match). Empty keyword = all rows. */
    public List<Judgement> search(String keyword) throws SQLException {
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        StringBuilder sql = new StringBuilder(SELECT_BASE);
        if (hasKeyword) {
            sql.append("WHERE CAST(j.JudgementId AS CHAR) LIKE ? OR CAST(j.CaseId AS CHAR) LIKE ? ");
        }
        sql.append("ORDER BY j.CaseId, j.JudgementId");

        List<Judgement> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            if (hasKeyword) {
                String like = "%" + keyword.trim() + "%";
                ps.setString(1, like);
                ps.setString(2, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /** Returns null if the judgement does not exist. */
    public Judgement getById(int judgementId, int caseId) throws SQLException {
        String sql = SELECT_BASE + "WHERE j.JudgementId = ? AND j.CaseId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, judgementId);
            ps.setInt(2, caseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** Suggested next JudgementId for one case (highest used in that case + 1). */
    public int getNextId(int caseId) throws SQLException {
        String sql = "SELECT COALESCE(MAX(JudgementId), 0) + 1 FROM judgement WHERE CaseId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, caseId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public void insert(Judgement j) throws SQLException {
        String sql = "INSERT INTO judgement (JudgementId, CaseId, JudgementDt, Decision, JudgementSum) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, j.getJudgementId());
            ps.setInt(2, j.getCaseId());
            DbUtil.setNullableDate(ps, 3, j.getJudgementDt());
            ps.setString(4, j.getDecision());
            DbUtil.setNullableString(ps, 5, j.getJudgementSum());
            ps.executeUpdate();
        }
    }

    /** Returns rows changed (0 = judgement no longer exists). The key columns are never changed. */
    public int update(Judgement j) throws SQLException {
        String sql = "UPDATE judgement SET JudgementDt = ?, Decision = ?, JudgementSum = ? "
                   + "WHERE JudgementId = ? AND CaseId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            DbUtil.setNullableDate(ps, 1, j.getJudgementDt());
            ps.setString(2, j.getDecision());
            DbUtil.setNullableString(ps, 3, j.getJudgementSum());
            ps.setInt(4, j.getJudgementId());
            ps.setInt(5, j.getCaseId());
            return ps.executeUpdate();
        }
    }

    public int delete(int judgementId, int caseId) throws SQLException {
        String sql = "DELETE FROM judgement WHERE JudgementId = ? AND CaseId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, judgementId);
            ps.setInt(2, caseId);
            return ps.executeUpdate();
        }
    }

    /** Current status of a case (read-only; used to show what the trigger did). Null if no such case. */
    public String getCaseStatus(int caseId) throws SQLException {
        String sql = "SELECT CaseStatus FROM cases WHERE CaseId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, caseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    private Judgement mapRow(ResultSet rs) throws SQLException {
        Judgement j = new Judgement();
        j.setJudgementId(rs.getInt("JudgementId"));
        j.setCaseId(rs.getInt("CaseId"));
        j.setCaseTitle(rs.getString("CaseTitle"));
        j.setJudgementDt(DbUtil.getNullableDate(rs, "JudgementDt"));
        j.setDecision(rs.getString("Decision"));
        j.setJudgementSum(rs.getString("JudgementSum"));
        return j;
    }
}