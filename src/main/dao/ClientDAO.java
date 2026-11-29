package main.dao;

import main.DBConnection;
import main.model.Client;
import main.util.DbUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** All SQL for the client table. */
public class ClientDAO {

    private static final String SELECT_BASE =
            "SELECT ClientId, ClientName, address, Role, ContNo FROM client ";

    /** Search by ID, name, role, address or contact number. */
    public List<Client> search(String keyword) throws SQLException {
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        StringBuilder sql = new StringBuilder(SELECT_BASE);
        if (hasKeyword) {
            sql.append("WHERE CAST(ClientId AS CHAR) LIKE ? OR ClientName LIKE ? OR Role LIKE ? ")
               .append("OR address LIKE ? OR CAST(ContNo AS CHAR) LIKE ? ");
        }
        sql.append("ORDER BY ClientId");

        List<Client> list = new ArrayList<>();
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

    /** Returns null if the client does not exist. */
    public Client getById(int clientId) throws SQLException {
        String sql = SELECT_BASE + "WHERE ClientId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public int getNextId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(ClientId), 0) + 1 FROM client";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    /** Distinct Role values already in the table (for the editable dropdown). */
    public List<String> getRoles() throws SQLException {
        String sql = "SELECT DISTINCT Role FROM client WHERE Role IS NOT NULL AND Role <> '' ORDER BY Role";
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

    public void insert(Client c) throws SQLException {
        String sql = "INSERT INTO client (ClientId, ClientName, address, Role, ContNo) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, c.getClientId());
            ps.setString(2, c.getClientName());
            DbUtil.setNullableString(ps, 3, c.getAddress());
            DbUtil.setNullableString(ps, 4, c.getRole());
            DbUtil.setNullableLong(ps, 5, c.getContNo());
            ps.executeUpdate();
        }
    }

    /** Returns rows changed (0 = client no longer exists). */
    public int update(Client c) throws SQLException {
        String sql = "UPDATE client SET ClientName = ?, address = ?, Role = ?, ContNo = ? "
                   + "WHERE ClientId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getClientName());
            DbUtil.setNullableString(ps, 2, c.getAddress());
            DbUtil.setNullableString(ps, 3, c.getRole());
            DbUtil.setNullableLong(ps, 4, c.getContNo());
            ps.setInt(5, c.getClientId());
            return ps.executeUpdate();
        }
    }

    public int delete(int clientId) throws SQLException {
        String sql = "DELETE FROM client WHERE ClientId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            return ps.executeUpdate();
        }
    }

    /** Number of cases this client is linked to (rows in cases_client). */
    public int getCaseCount(int clientId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM cases_client WHERE ClientId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Reads one row. The result set must contain ClientId, ClientName, address, Role, ContNo. */
    public static Client mapRow(ResultSet rs) throws SQLException {
        Client c = new Client();
        c.setClientId(rs.getInt("ClientId"));
        c.setClientName(rs.getString("ClientName"));
        c.setAddress(rs.getString("address"));
        c.setRole(rs.getString("Role"));
        c.setContNo(DbUtil.getNullableLong(rs, "ContNo"));
        return c;
    }
}