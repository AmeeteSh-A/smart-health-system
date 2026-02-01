import java.io.Serializable;
public class Doctor extends User implements Serializable {
    private static final long serialVersionUID = 3L;
    public enum Rank { JUNIOR_RESIDENT, SENIOR_RESIDENT, SPECIALIST, SENIOR_SPECIALIST }
    private String doctorId;
    private String department;
    private Rank rank;
    private boolean isHoD;
    private boolean isSurgeon;
    private String schedule;
    private String contact; 
    public Doctor(String username, String password, String name, String department, String rankStr, boolean isHoD, boolean isSurgeon, String schedule, String contact, String secQ, String secA) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.department = department;
        this.rank = Rank.valueOf(rankStr); 
        this.isHoD = isHoD;
        this.isSurgeon = isSurgeon;
        this.schedule = schedule;
        this.contact = contact;
        this.securityQuestion = secQ; 
        this.securityAnswer = secA;   
    }
    public String toCsvString() {
        return String.join(",", 
            doctorId, username, password, name, department, rank.toString(), 
            String.valueOf(isHoD), String.valueOf(isSurgeon), schedule, contact, 
            securityQuestion, securityAnswer
        );
    }
    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public Rank getRank() { return rank; }
    public void setRank(Rank rank) { this.rank = rank; }
    public boolean isHoD() { return isHoD; }
    public void setHoD(boolean hoD) { isHoD = hoD; }
    public boolean isSurgeon() { return isSurgeon; }
    public void setSurgeon(boolean surgeon) { isSurgeon = surgeon; }
    public String getSchedule() { return schedule; }
    public void setSchedule(String schedule) { this.schedule = schedule; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
}