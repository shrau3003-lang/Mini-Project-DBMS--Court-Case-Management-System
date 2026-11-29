package main.dao;

import main.DBConnection;
import main.model.ComboItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads the values for dropdowns (JComboBox) straight from MySQL.
 * Each item is shown as "ID - Name".
 */
public class LookupDAO {

    public List<ComboItem> getCourts() throws SQLException {
        return load("SELECT CourtId, CourtName FROM court ORDER BY CourtName");
    }

    public List<ComboItem> getJudges() throws SQLException {
        return load("SELECT JudgeId, JudgeName FROM judge ORDER BY JudgeName");
    }

    public List<ComboItem> getCases() throws SQLException {
        return load("SELECT CaseId, CaseTitle FROM cases ORDER BY CaseId");
    }

    public List<ComboItem> getClients() throws SQLException {
        return load("SELECT ClientId, ClientName FROM client ORDER BY ClientName");
    }

    public List<ComboItem> getLawyers() throws SQLException {
        return load("SELECT LawyerId, LawyerName FROM lawyer ORDER BY LawyerName");
    }

    /** The SQL passed in is always a fixed string written above, never user input. */
    private List<ComboItem> load(String sql) throws SQLException {
        List<ComboItem> items = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt(1);
                items.add(new ComboItem(id, id + " - " + rs.getString(2)));
            }
        }
        return items;
    }
}