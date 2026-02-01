import java.io.Serializable;
public class Appointment implements Serializable {
    private static final long serialVersionUID = 50L;
    private String patientId;
    private String doctorId;
    private String date; 
    public Appointment(String patientId, String doctorId, String date) {
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
    }
    public String toCsvString() {
        return patientId + "," + doctorId + "," + date;
    }
    public String getPatientId() { return patientId; }
    public String getDoctorId() { return doctorId; }
    public String getDate() { return date; }
}