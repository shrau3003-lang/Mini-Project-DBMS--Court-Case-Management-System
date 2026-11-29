package main.model;

import java.time.LocalDate;
import java.time.LocalTime;

/** One row of the hearing table. caseTitle is display-only (from JOIN with cases). */
public class Hearing {

    private int hearingId;
    private int caseId;
    private LocalTime hearingTime;
    private String courtRoom;
    private LocalDate nextDt;
    private String hearingStatus;
    private String proceeding;
    private LocalDate hearingDt;

    private String caseTitle;      // not stored in hearing table

    public int getHearingId() { return hearingId; }
    public void setHearingId(int hearingId) { this.hearingId = hearingId; }

    public int getCaseId() { return caseId; }
    public void setCaseId(int caseId) { this.caseId = caseId; }

    public LocalTime getHearingTime() { return hearingTime; }
    public void setHearingTime(LocalTime hearingTime) { this.hearingTime = hearingTime; }

    public String getCourtRoom() { return courtRoom; }
    public void setCourtRoom(String courtRoom) { this.courtRoom = courtRoom; }

    public LocalDate getNextDt() { return nextDt; }
    public void setNextDt(LocalDate nextDt) { this.nextDt = nextDt; }

    public String getHearingStatus() { return hearingStatus; }
    public void setHearingStatus(String hearingStatus) { this.hearingStatus = hearingStatus; }

    public String getProceeding() { return proceeding; }
    public void setProceeding(String proceeding) { this.proceeding = proceeding; }

    public LocalDate getHearingDt() { return hearingDt; }
    public void setHearingDt(LocalDate hearingDt) { this.hearingDt = hearingDt; }

    public String getCaseTitle() { return caseTitle; }
    public void setCaseTitle(String caseTitle) { this.caseTitle = caseTitle; }
}