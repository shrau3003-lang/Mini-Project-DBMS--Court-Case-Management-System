package main.dao;

import main.DBConnection;
import main.model.Court;
import main.util.DbUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** All SQL for the court table. */
public class CourtDAO {

    private static final String SELECT_BASE =
            "SELECT CourtId, CourtName, CourtType, location, ContNo FROM court ";

    /** Search by ID, name, type, location or contact number. Empty keyword = all rows. */
    public List<Court> search(String keyword) throws SQLException {
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        StringBuilder sql = new StringBuilder(SELECT_BASE);
        if (hasKeyword) {
            sql.append("WHERE CAST(CourtId AS CHAR) LIKE ? OR CourtName LIKE ? OR CourtType LIKE ? ")
               .append("OR location LIKE ? OR CAST(ContNo AS CHAR) LIKE ? ");
        }
        sql.append("ORDER BY CourtId");

        List<Court> list = new ArrayList<>();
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

    /** Returns null if the court does not exist. */
    public Court getById(int courtId) throws SQLException {
        String sql = SELECT_BASE + "WHERE CourtId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, courtId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public int getNextId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(CourtId), 0) + 1 FROM court";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public void insert(Court c) throws SQLException {
        String sql = "INSERT INTO court (CourtId, CourtName, CourtType, location, ContNo) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, c.getCourtId());
            ps.setString(2, c.getCourtName());
            DbUtil.setNullableString(ps, 3, c.getCourtType());
            DbUtil.setNullableString(ps, 4, c.getLocation());
            DbUtil.setNullableLong(ps, 5, c.getContNo());
            ps.executeUpdate();
        }
    }

    /** Returns rows changed (0 = court no longer exists). */
    public int update(Court c) throws SQLException {
        String sql = "UPDATE court SET CourtName = ?, CourtType = ?, location = ?, ContNo = ? "
                   + "WHERE CourtId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getCourtName());
            DbUtil.setNullableString(ps, 2, c.getCourtType());
            DbUtil.setNullableString(ps, 3, c.getLocation());
            DbUtil.setNullableLong(ps, 4, c.getContNo());
            ps.setInt(5, c.getCourtId());
            return ps.executeUpdate();
        }
    }

    public int delete(int courtId) throws SQLException {
        String sql = "DELETE FROM court WHERE CourtId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, courtId);
            return ps.executeUpdate();
        }
    }

    /** Returns {judges using this court, cases using this court}. */
    public int[] getUsage(int courtId) throws SQLException {
        String sql = "SELECT (SELECT COUNT(*) FROM judge WHERE CourtId = ?), "
                   + "       (SELECT COUNT(*) FROM cases WHERE CourtId = ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, courtId);
            ps.setInt(2, courtId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new int[] { rs.getInt(1), rs.getInt(2) };
            }
        }
    }

    private Court mapRow(ResultSet rs) throws SQLException {
        Court c = new Court();
        c.setCourtId(rs.getInt("CourtId"));
        c.setCourtName(rs.getString("CourtName"));
        c.setCourtType(rs.getString("CourtType"));
        c.setLocation(rs.getString("location"));
        c.setContNo(DbUtil.getNullableLong(rs, "ContNo"));
        return c;
    }
}