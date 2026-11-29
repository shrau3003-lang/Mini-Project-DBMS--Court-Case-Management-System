package main.dao;

import main.DBConnection;
import main.model.CaseLawyer;
import main.model.ComboItem;
import main.util.DbUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** All SQL for the cases_lawyer table (links between cases and lawyers, with dates). */
public class CaseLawyerDAO {

    /** Lawyers linked to one case. */
    public List<CaseLawyer> getLawyersOfCase(int caseId) throws SQLException {
        String sql = "SELECT cl.CaseId, cl.LawyerId, l.LawyerName, l.Role, l.ContNo, cl.StartingDt, cl.EndDt "
                   + "FROM cases_lawyer cl JOIN lawyer l ON cl.LawyerId = l.LawyerId "
                   + "WHERE cl.CaseId = ? ORDER BY l.LawyerName";
        List<CaseLawyer> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, caseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CaseLawyer cl = new CaseLawyer();
                    cl.setCaseId(rs.getInt("CaseId"));
                    cl.setLawyerId(rs.getInt("LawyerId"));
                    cl.setLawyerName(rs.getString("LawyerName"));
                    cl.setLawyerRole(rs.getString("Role"));
                    cl.setLawyerContNo(DbUtil.getNullableLong(rs, "ContNo"));
                    cl.setStartingDt(DbUtil.getNullableDate(rs, "StartingDt"));
                    cl.setEndDt(DbUtil.getNullableDate(rs, "EndDt"));
                    list.add(cl);
                }
            }
        }
        return list;
    }

    /** Lawyers that are NOT yet linked to this case. */
    public List<ComboItem> getAvailableLawyers(int caseId) throws SQLException {
        String sql = "SELECT LawyerId, LawyerName FROM lawyer "
                   + "WHERE LawyerId NOT IN (SELECT LawyerId FROM cases_lawyer WHERE CaseId = ?) "
                   + "ORDER BY LawyerName";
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

    public void assign(int caseId, int lawyerId, LocalDate startingDt, LocalDate endDt) throws SQLException {
        String sql = "INSERT INTO cases_lawyer (CaseId, LawyerId, StartingDt, EndDt) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, caseId);
            ps.setInt(2, lawyerId);
            DbUtil.setNullableDate(ps, 3, startingDt);
            DbUtil.setNullableDate(ps, 4, endDt);
            ps.executeUpdate();
        }
    }

    /** Changes only the two dates. Returns rows changed (0 = link no longer exists). */
    public int updateDates(int caseId, int lawyerId, LocalDate startingDt, LocalDate endDt) throws SQLException {
        String sql = "UPDATE cases_lawyer SET StartingDt = ?, EndDt = ? WHERE CaseId = ? AND LawyerId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            DbUtil.setNullableDate(ps, 1, startingDt);
            DbUtil.setNullableDate(ps, 2, endDt);
            ps.setInt(3, caseId);
            ps.setInt(4, lawyerId);
            return ps.executeUpdate();
        }
    }

    /** Removes only the link. The lawyer and the case stay in the database. */
    public int remove(int caseId, int lawyerId) throws SQLException {
        String sql = "DELETE FROM cases_lawyer WHERE CaseId = ? AND LawyerId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, caseId);
            ps.setInt(2, lawyerId);
            return ps.executeUpdate();
        }
    }
}