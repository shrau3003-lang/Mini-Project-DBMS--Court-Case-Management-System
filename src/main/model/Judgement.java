package main.model;

import java.time.LocalDate;

/** One row of the judgement table. caseTitle is display-only (from JOIN with cases). */
public class Judgement {

    private int judgementId;
    private int caseId;
    private LocalDate judgementDt;
    private String decision;
    private String judgementSum;

    private String caseTitle;      // not stored in judgement table

    public int getJudgementId() { return judgementId; }
    public void setJudgementId(int judgementId) { this.judgementId = judgementId; }

    public int getCaseId() { return caseId; }
    public void setCaseId(int caseId) { this.caseId = caseId; }

    public LocalDate getJudgementDt() { return judgementDt; }
    public void setJudgementDt(LocalDate judgementDt) { this.judgementDt = judgementDt; }

    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }

    public String getJudgementSum() { return judgementSum; }
    public void setJudgementSum(String judgementSum) { this.judgementSum = judgementSum; }

    public String getCaseTitle() { return caseTitle; }
    public void setCaseTitle(String caseTitle) { this.caseTitle = caseTitle; }
}