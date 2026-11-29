package main.model;

import java.time.LocalDate;

/** One row of the judge table. courtName is display-only (from JOIN). */
public class Judge {

    private int judgeId;
    private Integer courtId;       // nullable column
    private String judgeName;
    private String designation;
    private Long contNo;
    private LocalDate joiningDt;

    private String courtName;      // not stored in judge table

    public int getJudgeId() { return judgeId; }
    public void setJudgeId(int judgeId) { this.judgeId = judgeId; }

    public Integer getCourtId() { return courtId; }
    public void setCourtId(Integer courtId) { this.courtId = courtId; }

    public String getJudgeName() { return judgeName; }
    public void setJudgeName(String judgeName) { this.judgeName = judgeName; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public Long getContNo() { return contNo; }
    public void setContNo(Long contNo) { this.contNo = contNo; }

    public LocalDate getJoiningDt() { return joiningDt; }
    public void setJoiningDt(LocalDate joiningDt) { this.joiningDt = joiningDt; }

    public String getCourtName() { return courtName; }
    public void setCourtName(String courtName) { this.courtName = courtName; }
}