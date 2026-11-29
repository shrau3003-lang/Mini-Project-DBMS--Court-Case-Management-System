package main.model;

import java.time.LocalDate;

/** One row of the cases table. courtName and judgeName are display-only (from JOIN). */
public class LegalCase {

    private int caseId;
    private Integer courtId;     // nullable column
    private Integer judgeId;     // nullable column
    private String caseTitle;
    private String caseType;
    private String caseDis;
    private LocalDate filingDt;
    private String caseStatus;

    private String courtName;    // not stored in cases table
    private String judgeName;    // not stored in cases table

    public int getCaseId() { return caseId; }
    public void setCaseId(int caseId) { this.caseId = caseId; }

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

    public String getCourtName() { return courtName; }
    public void setCourtName(String courtName) { this.courtName = courtName; }

    public String getJudgeName() { return judgeName; }
    public void setJudgeName(String judgeName) { this.judgeName = judgeName; }
}