package main.model;

import java.time.LocalDate;

/** One row of cases_lawyer, plus the lawyer's name/role/contact for display. */
public class CaseLawyer {

    private int caseId;
    private int lawyerId;
    private LocalDate startingDt;
    private LocalDate endDt;

    private String lawyerName;     // from lawyer table
    private String lawyerRole;     // from lawyer table
    private Long lawyerContNo;     // from lawyer table

    public int getCaseId() { return caseId; }
    public void setCaseId(int caseId) { this.caseId = caseId; }

    public int getLawyerId() { return lawyerId; }
    public void setLawyerId(int lawyerId) { this.lawyerId = lawyerId; }

    public LocalDate getStartingDt() { return startingDt; }
    public void setStartingDt(LocalDate startingDt) { this.startingDt = startingDt; }

    public LocalDate getEndDt() { return endDt; }
    public void setEndDt(LocalDate endDt) { this.endDt = endDt; }

    public String getLawyerName() { return lawyerName; }
    public void setLawyerName(String lawyerName) { this.lawyerName = lawyerName; }

    public String getLawyerRole() { return lawyerRole; }
    public void setLawyerRole(String lawyerRole) { this.lawyerRole = lawyerRole; }

    public Long getLawyerContNo() { return lawyerContNo; }
    public void setLawyerContNo(Long lawyerContNo) { this.lawyerContNo = lawyerContNo; }
}