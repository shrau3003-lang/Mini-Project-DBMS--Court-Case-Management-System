package main.dao;

import main.DBConnection;
import main.model.Judge;
import main.util.DbUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** All SQL for the judge table. */
public class JudgeDAO {

    private static final String SELECT_BASE =
            "SELECT j.JudgeId, j.CourtId, j.JudgeName, j.designation, j.ContNo, j.JoiningDt, c.CourtName "
          + "FROM judge j LEFT JOIN court c ON j.CourtId = c.CourtId ";

    /** Search by ID, name, designation, court name or contact number. */
    public List<Judge> search(String keyword) throws SQLException {
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        StringBuilder sql = new StringBuilder(SELECT_BASE);
        if (hasKeyword) {
            sql.append("WHERE CAST(j.JudgeId AS CHAR) LIKE ? OR j.JudgeName LIKE ? OR j.designation LIKE ? ")
               .append("OR c.CourtName LIKE ? OR CAST(j.ContNo AS CHAR) LIKE ? ");
        }
        sql.append("ORDER BY j.JudgeId");

        List<Judge> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            if (hasKeyword) {
                String like = "%" + keyword.trim() + "%";
                for (int i = 1; i <= 5; i++) {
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

    /** Returns null if the judge does not exist. */
    public Judge getById(int judgeId) throws SQLException {
        String sql = SELECT_BASE + "WHERE j.JudgeId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, judgeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public int getNextId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(JudgeId), 0) + 1 FROM judge";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public void insert(Judge j) throws SQLException {
        String sql = "INSERT INTO judge (JudgeId, CourtId, JudgeName, designation, ContNo, JoiningDt) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, j.getJudgeId());
            DbUtil.setNullableInt(ps, 2, j.getCourtId());
            ps.setString(3, j.getJudgeName());
            DbUtil.setNullableString(ps, 4, j.getDesignation());
            DbUtil.setNullableLong(ps, 5, j.getContNo());
            DbUtil.setNullableDate(ps, 6, j.getJoiningDt());
            ps.executeUpdate();
        }
    }

    /** Returns rows changed (0 = judge no longer exists). */
    public int update(Judge j) throws SQLException {
        String sql = "UPDATE judge SET CourtId = ?, JudgeName = ?, designation = ?, ContNo = ?, "
                   + "JoiningDt = ? WHERE JudgeId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            DbUtil.setNullableInt(ps, 1, j.getCourtId());
            ps.setString(2, j.getJudgeName());
            DbUtil.setNullableString(ps, 3, j.getDesignation());
            DbUtil.setNullableLong(ps, 4, j.getContNo());
            DbUtil.setNullableDate(ps, 5, j.getJoiningDt());
            ps.setInt(6, j.getJudgeId());
            return ps.executeUpdate();
        }
    }

    public int delete(int judgeId) throws SQLException {
        String sql = "DELETE FROM judge WHERE JudgeId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, judgeId);
            return ps.executeUpdate();
        }
    }

    /** Number of cases assigned to this judge. */
    public int getCaseCount(int judgeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM cases WHERE JudgeId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, judgeId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private Judge mapRow(ResultSet rs) throws SQLException {
        Judge j = new Judge();
        j.setJudgeId(rs.getInt("JudgeId"));
        j.setCourtId(DbUtil.getNullableInt(rs, "CourtId"));
        j.setJudgeName(rs.getString("JudgeName"));
        j.setDesignation(rs.getString("designation"));
        j.setContNo(DbUtil.getNullableLong(rs, "ContNo"));
        j.setJoiningDt(DbUtil.getNullableDate(rs, "JoiningDt"));
        j.setCourtName(rs.getString("CourtName"));
        return j;
    }
}