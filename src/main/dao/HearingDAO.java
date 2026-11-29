package main.dao;

import main.DBConnection;
import main.model.Hearing;
import main.util.DbUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Types;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** All SQL for the hearing table. The primary key is (HearingId, CaseId). */
public class HearingDAO {

    /** The only values allowed by the HearingStatus_Check constraint. */
    public static final String[] STATUSES = { "Pending", "Completed", "Adjourned", "Postponed" };

    private static final String SELECT_BASE =
            "SELECT h.HearingId, h.CaseId, c.CaseTitle, h.HearingTime, h.CourtRoom, h.NextDt, "
          + "h.HearingStatus, h.proceeding, h.HearingDt "
          + "FROM hearing h JOIN cases c ON h.CaseId = c.CaseId ";

    /**
     * Search by HearingId or CaseId (partial match) and/or filter by status.
     * @param keyword empty = no text filter
     * @param status  null or empty = all statuses
     */
    public List<Hearing> search(String keyword, String status) throws SQLException {
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        boolean hasStatus = status != null && !status.trim().isEmpty();

        StringBuilder sql = new StringBuilder(SELECT_BASE);
        List<String> params = new ArrayList<>();
        String joiner = "WHERE ";
        if (hasKeyword) {
            sql.append(joiner).append("(CAST(h.HearingId AS CHAR) LIKE ? OR CAST(h.CaseId AS CHAR) LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            joiner = "AND ";
        }
        if (hasStatus) {
            sql.append(joiner).append("h.HearingStatus = ? ");
            params.add(status);
        }
        sql.append("ORDER BY h.CaseId, h.HearingId");

        List<Hearing> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /** Returns null if the hearing does not exist. */
    public Hearing getById(int hearingId, int caseId) throws SQLException {
        String sql = SELECT_BASE + "WHERE h.HearingId = ? AND h.CaseId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, hearingId);
            ps.setInt(2, caseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** Suggested next HearingId for one case (highest used in that case + 1). */
    public int getNextId(int caseId) throws SQLException {
        String sql = "SELECT COALESCE(MAX(HearingId), 0) + 1 FROM hearing WHERE CaseId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, caseId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public void insert(Hearing h) throws SQLException {
        String sql = "INSERT INTO hearing (HearingId, CaseId, HearingTime, CourtRoom, NextDt, "
                   + "HearingStatus, proceeding, HearingDt) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, h.getHearingId());
            ps.setInt(2, h.getCaseId());
            setNullableTime(ps, 3, h.getHearingTime());
            DbUtil.setNullableString(ps, 4, h.getCourtRoom());
            DbUtil.setNullableDate(ps, 5, h.getNextDt());
            DbUtil.setNullableString(ps, 6, h.getHearingStatus());
            DbUtil.setNullableString(ps, 7, h.getProceeding());
            DbUtil.setNullableDate(ps, 8, h.getHearingDt());
            ps.executeUpdate();
        }
    }

    /** Returns rows changed (0 = hearing no longer exists). The key columns are never changed. */
    public int update(Hearing h) throws SQLException {
        String sql = "UPDATE hearing SET HearingTime = ?, CourtRoom = ?, NextDt = ?, "
                   + "HearingStatus = ?, proceeding = ?, HearingDt = ? "
                   + "WHERE HearingId = ? AND CaseId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setNullableTime(ps, 1, h.getHearingTime());
            DbUtil.setNullableString(ps, 2, h.getCourtRoom());
            DbUtil.setNullableDate(ps, 3, h.getNextDt());
            DbUtil.setNullableString(ps, 4, h.getHearingStatus());
            DbUtil.setNullableString(ps, 5, h.getProceeding());
            DbUtil.setNullableDate(ps, 6, h.getHearingDt());
            ps.setInt(7, h.getHearingId());
            ps.setInt(8, h.getCaseId());
            return ps.executeUpdate();
        }
    }

    public int delete(int hearingId, int caseId) throws SQLException {
        String sql = "DELETE FROM hearing WHERE HearingId = ? AND CaseId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, hearingId);
            ps.setInt(2, caseId);
            return ps.executeUpdate();
        }
    }

    // ------------------------------------------------------------ helpers

    private static void setNullableTime(PreparedStatement ps, int index, LocalTime value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.TIME);
        } else {
            ps.setTime(index, Time.valueOf(value));
        }
    }

    private static LocalTime getNullableTime(ResultSet rs, String column) throws SQLException {
        Time t = rs.getTime(column);
        return t == null ? null : t.toLocalTime();
    }

    private Hearing mapRow(ResultSet rs) throws SQLException {
        Hearing h = new Hearing();
        h.setHearingId(rs.getInt("HearingId"));
        h.setCaseId(rs.getInt("CaseId"));
        h.setCaseTitle(rs.getString("CaseTitle"));
        h.setHearingTime(getNullableTime(rs, "HearingTime"));
        h.setCourtRoom(rs.getString("CourtRoom"));
        h.setNextDt(DbUtil.getNullableDate(rs, "NextDt"));
        h.setHearingStatus(rs.getString("HearingStatus"));
        h.setProceeding(rs.getString("proceeding"));
        h.setHearingDt(DbUtil.getNullableDate(rs, "HearingDt"));
        return h;
    }
}