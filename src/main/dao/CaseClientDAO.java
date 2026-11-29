package main.dao;

import main.DBConnection;
import main.model.Client;
import main.model.ComboItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** All SQL for the cases_client table (links between cases and clients). */
public class CaseClientDAO {

    /** Clients linked to one case. */
    public List<Client> getClientsOfCase(int caseId) throws SQLException {
        String sql = "SELECT c.ClientId, c.ClientName, c.address, c.Role, c.ContNo "
                   + "FROM cases_client cc JOIN client c ON cc.ClientId = c.ClientId "
                   + "WHERE cc.CaseId = ? ORDER BY c.ClientName";
        List<Client> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, caseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(ClientDAO.mapRow(rs));
                }
            }
        }
        return list;
    }

    /** Clients that are NOT yet linked to this case (so a duplicate link is impossible). */
    public List<ComboItem> getAvailableClients(int caseId) throws SQLException {
        String sql = "SELECT ClientId, ClientName FROM client "
                   + "WHERE ClientId NOT IN (SELECT ClientId FROM cases_client WHERE CaseId = ?) "
                   + "ORDER BY ClientName";
        List<ComboItem> items = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, caseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt(1);
                    items.add(new ComboItem(id, id + " - " + rs.getString(2)));
                }
            }
        }
        return items;
    }

    public void assign(int caseId, int clientId) throws SQLException {
        String sql = "INSERT INTO cases_client (CaseId, ClientId) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, caseId);
            ps.setInt(2, clientId);
            ps.executeUpdate();
        }
    }

    /** Removes only the link. The client and the case stay in the database. */
    public int remove(int caseId, int clientId) throws SQLException {
        String sql = "DELETE FROM cases_client WHERE CaseId = ? AND ClientId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, caseId);
            ps.setInt(2, clientId);
            return ps.executeUpdate();
        }
    }
}