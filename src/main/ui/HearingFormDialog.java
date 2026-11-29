package main.ui;

import main.dao.HearingDAO;
import main.dao.LookupDAO;
import main.model.ComboItem;
import main.model.Hearing;
import main.util.Theme;
import main.util.Validator;

import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import java.awt.Window;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Add / Edit form for one hearing.
 * In Edit mode the Hearing ID and the Case are read-only, because together they are the primary key.
 */
public class HearingFormDialog extends BaseFormDialog {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("H:mm[:ss]");

    private final HearingDAO dao = new HearingDAO();
    private final boolean editing;
    private final Hearing existing;

    private final JTextField idField = new JTextField(26);
    private final JComboBox<ComboItem> caseCombo = new JComboBox<>();      // Add mode only
    private final JTextField caseField = new JTextField(26);               // Edit mode only
    private final JTextField dateField = new JTextField(26);
    private final JTextField timeField = new JTextField(26);
    private final JTextField roomField = new JTextField(26);
    private final JComboBox<String> statusCombo = new JComboBox<>();
    private final JTextField nextField = new JTextField(26);
    private final JTextField proceedingField = new JTextField(26);

    /**
     * @param existing null = Add mode, otherwise the hearing to edit
     * @throws SQLException if the case list or the next ID cannot be read
     */
    public HearingFormDialog(Window owner, Hearing existing) throws SQLException {
        super(owner, existing == null ? "Add New Hearing" : "Edit Hearing");
        this.editing = existing != null;
        this.existing = existing;

        Theme.styleField(idField);
        Theme.styleCombo(caseCombo);
        Theme.styleField(caseField);
        Theme.styleField(dateField);
        Theme.styleField(timeField);
        Theme.styleField(roomField);
        Theme.styleCombo(statusCombo);
        Theme.styleField(nextField);
        Theme.styleField(proceedingField);

        statusCombo.addItem("");                       // empty = NULL
        for (String s : HearingDAO.STATUSES) {
            statusCombo.addItem(s);
        }

        if (editing) {
            idField.setText(String.valueOf(existing.getHearingId()));
            FormUtil.lock(idField);
            caseField.setText(existing.getCaseId() + " - " + existing.getCaseTitle());
            FormUtil.lock(caseField);
            dateField.setText(existing.getHearingDt() == null ? "" : existing.getHearingDt().toString());
            timeField.setText(existing.getHearingTime() == null ? "" : existing.getHearingTime().toString());
            roomField.setText(existing.getCourtRoom() == null ? "" : existing.getCourtRoom());
            statusCombo.setSelectedItem(existing.getHearingStatus() == null ? "" : existing.getHearingStatus());
            nextField.setText(existing.getNextDt() == null ? "" : existing.getNextDt().toString());
            proceedingField.setText(existing.getProceeding() == null ? "" : existing.getProceeding());

            addRow("Hearing ID", idField);
            addRow("Case", caseField);
        } else {
            List<ComboItem> cases = new LookupDAO().getCases();
            if (cases.isEmpty()) {
                throw new SQLException("There is no case in the database yet. Add a case first.");
            }
            for (ComboItem c : cases) {
                caseCombo.addItem(c);
            }
            // suggest the next HearingId of whichever case is selected
            idField.setText(String.valueOf(dao.getNextId(caseCombo.getItemAt(0).getId())));
            caseCombo.addActionListener(e -> {
                ComboItem sel = (ComboItem) caseCombo.getSelectedItem();
                if (sel != null) {
                    try {
                        idField.setText(String.valueOf(dao.getNextId(sel.getId())));
                    } catch (SQLException ex) {
                        // keep the old suggestion; MySQL will reject a duplicate key on save
                    }
                }
            });
            statusCombo.setSelectedItem("Pending");

            addRow("Case *", caseCombo);
            addRow("Hearing ID *", idField);
        }

        addRow("Hearing Date (yyyy-MM-dd)", dateField);
        addRow("Hearing Time (HH:mm)", timeField);
        addRow("Court Room (max 10)", roomField);
        addRow("Status", statusCombo);
        addRow("Next Date (yyyy-MM-dd)", nextField);
        addRow("Proceeding (max 150)", proceedingField);
        finishLayout(editing ? "Update" : "Save");
    }

    @Override
    protected boolean save() throws SQLException {
        Hearing h = new Hearing();
        h.setHearingId(Validator.positiveInt(idField.getText(), "Hearing ID"));
        if (editing) {
            h.setCaseId(existing.getCaseId());
        } else {
            ComboItem c = (ComboItem) caseCombo.getSelectedItem();
            if (c == null) {
                throw new IllegalArgumentException("Please choose a case.");
            }
            h.setCaseId(c.getId());
        }

        LocalDate hearingDt = Validator.optionalDate(dateField.getText(), "Hearing Date");
        LocalDate nextDt = Validator.optionalDate(nextField.getText(), "Next Date");
        if (hearingDt != null && nextDt != null && nextDt.isBefore(hearingDt)) {
            throw new IllegalArgumentException("Next Date cannot be before the Hearing Date.");
        }
        h.setHearingDt(hearingDt);
        h.setNextDt(nextDt);
        h.setHearingTime(parseTime(timeField.getText()));
        h.setCourtRoom(Validator.optional(roomField.getText(), "Court Room", 10));
        h.setProceeding(Validator.optional(proceedingField.getText(), "Proceeding", 150));

        String status = (String) statusCombo.getSelectedItem();
        h.setHearingStatus(status == null || status.isEmpty() ? null : status);

        if (editing) {
            if (dao.update(h) == 0) {
                JOptionPane.showMessageDialog(this,
                        "This hearing no longer exists in the database, so nothing was updated.",
                        "Update failed", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } else {
            dao.insert(h);
        }
        return true;
    }

    /** Empty text gives null. Accepts 9:30, 09:30 or 09:30:00. */
    private static LocalTime parseTime(String text) {
        String t = text == null ? "" : text.trim();
        if (t.isEmpty()) {
            return null;
        }
        try {
            return LocalTime.parse(t, TIME_FORMAT);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Hearing Time must look like 10:30 (24-hour format).");
        }
    }
}