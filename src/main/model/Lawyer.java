package main.model;

/** One row of the lawyer table. */
public class Lawyer {

    private int lawyerId;
    private String lawyerName;
    private String role;
    private Long contNo;

    public int getLawyerId() { return lawyerId; }
    public void setLawyerId(int lawyerId) { this.lawyerId = lawyerId; }

    public String getLawyerName() { return lawyerName; }
    public void setLawyerName(String lawyerName) { this.lawyerName = lawyerName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Long getContNo() { return contNo; }
    public void setContNo(Long contNo) { this.contNo = contNo; }
}