package main.dao;

import main.DBConnection;
import main.model.Lawyer;
import main.util.DbUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** All SQL for the lawyer table. */
public class LawyerDAO {

    private static final String SELECT_BASE =
            "SELECT LawyerId, LawyerName, Role, ContNo FROM lawyer ";

    /** Search by ID, name, role or contact number. */
    public List<Lawyer> search(String keyword) throws SQLException {
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        StringBuilder sql = new StringBuilder(SELECT_BASE);
        if (hasKeyword) {
            sql.append("WHERE CAST(LawyerId AS CHAR) LIKE ? OR LawyerName LIKE ? OR Role LIKE ? ")
               .append("OR CAST(ContNo AS CHAR) LIKE ? ");
        }
        sql.append("ORDER BY LawyerId");

        List<Lawyer> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            if (hasKeyword) {
                String like = "%" + keyword.trim() + "%";
                for (int i = 1; i <= 4; i++) {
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

    /** Returns null if the lawyer does not exist. */
    public Lawyer getById(int lawyerId) throws SQLException {
        String sql = SELECT_BASE + "WHERE LawyerId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, lawyerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public int getNextId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(LawyerId), 0) + 1 FROM lawyer";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    /** Distinct Role values already in the table (for the editable dropdown). */
    public List<String> getRoles() throws SQLException {
        String sql = "SELECT DISTINCT Role FROM lawyer WHERE Role IS NOT NULL AND Role <> '' ORDER BY Role";
        List<String> roles = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                roles.add(rs.getString(1));
            }
        }
        return roles;
    }

    public void insert(Lawyer l) throws SQLException {
        String sql = "INSERT INTO lawyer (LawyerId, LawyerName, Role, ContNo) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, l.getLawyerId());
            ps.setString(2, l.getLawyerName());
            DbUtil.setNullableString(ps, 3, l.getRole());
            DbUtil.setNullableLong(ps, 4, l.getContNo());
            ps.executeUpdate();
        }
    }

    /** Returns rows changed (0 = lawyer no longer exists). */
    public int update(Lawyer l) throws SQLException {
        String sql = "UPDATE lawyer SET LawyerName = ?, Role = ?, ContNo = ? WHERE LawyerId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, l.getLawyerName());
            DbUtil.setNullableString(ps, 2, l.getRole());
            DbUtil.setNullableLong(ps, 3, l.getContNo());
            ps.setInt(4, l.getLawyerId());
            return ps.executeUpdate();
        }
    }

    public int delete(int lawyerId) throws SQLException {
        String sql = "DELETE FROM lawyer WHERE LawyerId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, lawyerId);
            return ps.executeUpdate();
        }
    }

    /** Number of cases this lawyer is linked to (rows in cases_lawyer). */
    public int getCaseCount(int lawyerId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM cases_lawyer WHERE LawyerId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, lawyerId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private Lawyer mapRow(ResultSet rs) throws SQLException {
        Lawyer l = new Lawyer();
        l.setLawyerId(rs.getInt("LawyerId"));
        l.setLawyerName(rs.getString("LawyerName"));
        l.setRole(rs.getString("Role"));
        l.setContNo(DbUtil.getNullableLong(rs, "ContNo"));
        return l;
    }
}