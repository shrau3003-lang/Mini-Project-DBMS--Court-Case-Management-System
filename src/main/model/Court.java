package main.model;

/** One row of the court table. */
public class Court {

    private int courtId;
    private String courtName;
    private String courtType;
    private String location;
    private Long contNo;

    public int getCourtId() { return courtId; }
    public void setCourtId(int courtId) { this.courtId = courtId; }

    public String getCourtName() { return courtName; }
    public void setCourtName(String courtName) { this.courtName = courtName; }

    public String getCourtType() { return courtType; }
    public void setCourtType(String courtType) { this.courtType = courtType; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public Long getContNo() { return contNo; }
    public void setContNo(Long contNo) { this.contNo = contNo; }
}