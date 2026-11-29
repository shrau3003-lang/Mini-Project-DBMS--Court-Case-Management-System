package main.model;

/** One row of the client table. */
public class Client {

    private int clientId;
    private String clientName;
    private String address;
    private String role;
    private Long contNo;

    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Long getContNo() { return contNo; }
    public void setContNo(Long contNo) { this.contNo = contNo; }
}