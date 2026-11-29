package main.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** One row of the deleted_cases audit table. Every column can be NULL in that table. */
public class DeletedCase {

    private Integer caseId;
    private Integer courtId;
    private Integer judgeId;
    private String caseTitle;
    private String caseType;
    private String caseDis;
    private LocalDate filingDt;
    private String caseStatus;
    private LocalDateTime deletedAt;

    public Integer getCaseId() { return caseId; }
    public void setCaseId(Integer caseId) { this.caseId = caseId; }

    public Integer getCourtId() { return courtId; }
    public void setCourtId(Integer courtId) { this.courtId = courtId; }

    public Integer getJudgeId() { return judgeId; }
    public void setJudgeId(Integer judgeId) { this.judgeId = judgeId; }

    public String getCaseTitle() { return caseTitle; }
    public void setCaseTitle(String caseTitle) { this.caseTitle = caseTitle; }

    public String getCaseType() { return caseType; }
    public void setCaseType(String caseType) { this.caseType = caseType; }

    public String getCaseDis() { return caseDis; }
    public void setCaseDis(String caseDis) { this.caseDis = caseDis; }

    public LocalDate getFilingDt() { return filingDt; }
    public void setFilingDt(LocalDate filingDt) { this.filingDt = filingDt; }

    public String getCaseStatus() { return caseStatus; }
    public void setCaseStatus(String caseStatus) { this.caseStatus = caseStatus; }

    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }
}