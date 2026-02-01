import java.io.Serializable;
public class Patient extends User implements Serializable {
    private static final long serialVersionUID = 2L;
    private String patientId;
    private String email;
    private Location location;
    public enum Location { OPD, LOCAL, REMOTE }
    public Patient(String username, String password, String name, String phone, String email, Location location, String secQ, String secA) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.location = location;
        this.securityQuestion = secQ; 
        this.securityAnswer = secA;   
    }
    public String toCsvString() {
        return String.join(",", 
            patientId, username, password, name, phone, email, location.toString(), securityQuestion, securityAnswer
        );
    }
    public String getPatientId() { return patientId; }
    public String getEmail() { return email; }
    public Location getLocation() { return location; }
    public void setPatientId(String patientId) { this.patientId = patientId; }
    public void setEmail(String email) { this.email = email; }
}