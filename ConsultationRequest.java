import java.io.Serializable;
public class ConsultationRequest implements Serializable {
    private static final long serialVersionUID = 60L;
    private String requestId;
    private String patientId;
    private String patientName;
    private String requiredSpecialty; 
    private String symptoms;
    private String status; 
    private String assignedDoctorId; 
    public ConsultationRequest(String patientId, String patientName, String requiredSpecialty, String symptoms) {
        this.patientId = patientId;
        this.patientName = patientName;
        this.requiredSpecialty = requiredSpecialty;
        this.symptoms = symptoms;
        this.status = "OPEN";
        this.assignedDoctorId = "NONE";
    }
    public String getRequestId() { return requestId; }
    public void setRequestId(String id) { this.requestId = id; }
    public String getPatientId() { return patientId; }
    public String getPatientName() { return patientName; }
    public String getRequiredSpecialty() { return requiredSpecialty; }
    public String getSymptoms() { return symptoms; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAssignedDoctorId() { return assignedDoctorId; }
    public void setAssignedDoctorId(String docId) { this.assignedDoctorId = docId; }
    public String toCsvString() {
        return requestId + "::" + patientId + "::" + patientName + "::" + requiredSpecialty + "::" + symptoms + "::" + status + "::" + assignedDoctorId;
    }
}