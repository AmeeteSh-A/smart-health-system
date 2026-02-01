import java.io.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
public class DataManager {
    private static final DataManager instance = new DataManager();
    private static final String PATIENTS_FILE = "patients.csv";
    private static final String DOCTORS_FILE = "doctors.csv";
    private static final String ADMIN_FILE = "admin.csv";
    private static final String APPOINTMENTS_FILE = "appointments.csv";
    private static final String SENSOR_FILE = "sensordata.csv";
    private static final String REQUESTS_FILE = "requests.csv";
    private DataManager() { }
    public static DataManager getInstance() { return instance; }
    public synchronized User login(String username, String password) {
        try (BufferedReader br = new BufferedReader(new FileReader(ADMIN_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length >= 2 && data[0].trim().equals(username) && data[1].trim().equals(password)) {
                    return new Admin(username, password);
                }
            }
        } catch (IOException e) {}
        try (BufferedReader br = new BufferedReader(new FileReader(DOCTORS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length > 9 && data[1].equals(username) && data[2].equals(password)) {
                    String secQ = (data.length > 10) ? data[10] : "";
                    String secA = (data.length > 11) ? data[11] : "";
                    Doctor doc = new Doctor(data[1], data[2], data[3], data[4], data[5], 
                                            Boolean.parseBoolean(data[6]), Boolean.parseBoolean(data[7]), data[8], data[9], secQ, secA);
                    doc.setDoctorId(data[0]);
                    return doc;
                }
            }
        } catch (IOException e) {}
        try (BufferedReader br = new BufferedReader(new FileReader(PATIENTS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length >= 7 && data[1].equals(username) && data[2].equals(password)) {
                    String secQ = (data.length > 7) ? data[7] : "";
                    String secA = (data.length > 8) ? data[8] : "";
                    Patient.Location loc = Patient.Location.valueOf(data[6]);
                    Patient p = new Patient(data[1], data[2], data[3], data[4], data[5], loc, secQ, secA);
                    p.setPatientId(data[0]);
                    return p;
                }
            }
        } catch (IOException e) {}
        return null;
    }
    public synchronized Patient registerPatient(Patient newPatient) {
        String datePart = new SimpleDateFormat("yyyy/MMdd").format(new Date());
        String uniqueId = "GP/" + datePart + "/" + System.currentTimeMillis() % 10000; 
        newPatient.setPatientId(uniqueId);
        try (PrintWriter pw = new PrintWriter(new FileWriter(PATIENTS_FILE, true))) {
            pw.println(newPatient.toCsvString());
            return newPatient;
        } catch (IOException e) { return null; }
    }
    public synchronized boolean addDoctor(Doctor doc) {
        String newId = "DOC-" + System.currentTimeMillis();
        doc.setDoctorId(newId);
        try (PrintWriter pw = new PrintWriter(new FileWriter(DOCTORS_FILE, true))) {
            pw.println(doc.toCsvString());
            return true;
        } catch (IOException e) { return false; }
    }
    public synchronized List<Doctor> getAllDoctors() {
        List<Doctor> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(DOCTORS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length > 9) {
                    String secQ = (data.length > 10) ? data[10] : "";
                    String secA = (data.length > 11) ? data[11] : "";
                    Doctor doc = new Doctor(data[1], data[2], data[3], data[4], data[5], 
                                            Boolean.parseBoolean(data[6]), Boolean.parseBoolean(data[7]), data[8], data[9], secQ, secA);
                    doc.setDoctorId(data[0]);
                    list.add(doc);
                }
            }
        } catch (IOException e) {}
        return list;
    }
    public synchronized boolean bookAppointment(Appointment appt) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(APPOINTMENTS_FILE, true))) {
            pw.println(appt.toCsvString());
            return true;
        } catch (IOException e) { return false; }
    }
    public synchronized List<Patient> getPatientsForDoctor(String doctorId) {
        List<String> patientIds = new ArrayList<>();
        List<Patient> assignedPatients = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(APPOINTMENTS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length >= 2 && data[1].equals(doctorId)) {
                    patientIds.add(data[0]);
                }
            }
        } catch (IOException e) {}
        try (BufferedReader br = new BufferedReader(new FileReader(PATIENTS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length >= 7 && patientIds.contains(data[0])) {
                    boolean alreadyAdded = false;
                    for(Patient existing : assignedPatients) {
                        if(existing.getPatientId().equals(data[0])) alreadyAdded = true;
                    }
                    if(!alreadyAdded) {
                        String secQ = (data.length > 7) ? data[7] : "";
                        String secA = (data.length > 8) ? data[8] : "";
                        Patient.Location loc = Patient.Location.valueOf(data[6]);
                        Patient p = new Patient(data[1], data[2], data[3], data[4], data[5], loc, secQ, secA);
                        p.setPatientId(data[0]);
                        assignedPatients.add(p);
                    }
                }
            }
        } catch (IOException e) {}
        return assignedPatients;
    }
    public synchronized List<Patient> getAllPatients() {
        List<Patient> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(PATIENTS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length >= 7) {
                    try {
                        String secQ = (data.length > 7) ? data[7] : "";
                        String secA = (data.length > 8) ? data[8] : "";
                        Patient.Location loc = Patient.Location.valueOf(data[6]);
                        Patient p = new Patient(data[1], data[2], data[3], data[4], data[5], loc, secQ, secA);
                        p.setPatientId(data[0]);
                        list.add(p);
                    } catch (Exception e) {}
                }
            }
        } catch (IOException e) {}
        return list;
    }
    public synchronized boolean addSensorData(String patientId, String doctorId, String dataString) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(SENSOR_FILE, true))) {
            pw.println(patientId + "::" + doctorId + "::" + dataString + "::" + new Date().toString());
            return true;
        } catch (IOException e) { return false; }
    }
    public synchronized String getSensorData(String patientId, String doctorId) {
        String lastFound = "Pending Checkup";
        try (BufferedReader br = new BufferedReader(new FileReader(SENSOR_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split("::");
                if (data.length > 2) {
                    if (data[0].trim().equals(patientId) && data[1].trim().equals(doctorId)) {
                        lastFound = data[2];
                    }
                }
            }
        } catch (IOException e) {}
        return lastFound;
    }
    public synchronized List<String[]> getPatientHistory(String patientId) {
        List<String[]> history = new ArrayList<>();
        Map<String, String> doctorNames = new HashMap<>();
        Map<String, String> doctorDepts = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(DOCTORS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length > 4) {
                    doctorNames.put(data[0], data[3]);
                    doctorDepts.put(data[0], data[4]);
                }
            }
        } catch (IOException e) {}
        try (BufferedReader br = new BufferedReader(new FileReader(APPOINTMENTS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length >= 3 && data[0].equals(patientId)) {
                    String docId = data[1];
                    String date = data[2];
                    String docName = doctorNames.getOrDefault(docId, "Unknown Doctor");
                    String dept = doctorDepts.getOrDefault(docId, "General");
                    String specificVitals = getSensorData(patientId, docId);
                    String[] row = { date, docName, dept, specificVitals };
                    history.add(row);
                }
            }
        } catch (IOException e) {}
        return history;
    }
    public synchronized boolean createConsultationRequest(ConsultationRequest req) {
        String reqId = "REQ-" + System.currentTimeMillis();
        req.setRequestId(reqId);
        try (PrintWriter pw = new PrintWriter(new FileWriter(REQUESTS_FILE, true))) {
            pw.println(req.toCsvString());
            return true;
        } catch (IOException e) { return false; }
    }
    public synchronized List<ConsultationRequest> getOpenRequestsBySpecialty(String specialty) {
        List<ConsultationRequest> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(REQUESTS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split("::");
                if (data.length >= 7) {
                    if (data[3].equalsIgnoreCase(specialty) && data[5].equals("OPEN")) {
                        ConsultationRequest req = new ConsultationRequest(data[1], data[2], data[3], data[4]);
                        req.setRequestId(data[0]);
                        req.setStatus(data[5]);
                        req.setAssignedDoctorId(data[6]);
                        list.add(req);
                    }
                }
            }
        } catch (IOException e) {}
        return list;
    }
    public synchronized boolean acceptRequest(String requestId, String doctorId) {
        List<String> allLines = new ArrayList<>();
        boolean found = false;
        try (BufferedReader br = new BufferedReader(new FileReader(REQUESTS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split("::");
                if (data[0].equals(requestId) && data[5].equals("OPEN")) {
                    String updatedLine = data[0] + "::" + data[1] + "::" + data[2] + "::" + data[3] + "::" + data[4] + "::ACCEPTED::" + doctorId;
                    allLines.add(updatedLine);
                    found = true;
                    Appointment autoAppt = new Appointment(data[1], doctorId, new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
                    bookAppointment(autoAppt);
                } else {
                    allLines.add(line);
                }
            }
        } catch (IOException e) { return false; }
        if (found) {
            try (PrintWriter pw = new PrintWriter(new FileWriter(REQUESTS_FILE))) {
                for (String line : allLines) pw.println(line);
                return true;
            } catch (IOException e) { return false; }
        }
        return false;
    }
    public synchronized boolean deleteUser(String id, String userType) {
        String fileName = userType.equals("DOCTOR") ? DOCTORS_FILE : PATIENTS_FILE;
        List<String> allLines = new ArrayList<>();
        boolean found = false;
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length > 0 && data[0].equals(id)) {
                    found = true;
                } else {
                    allLines.add(line);
                }
            }
        } catch (IOException e) { return false; }
        if (found) {
            try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
                for (String line : allLines) pw.println(line);
                return true;
            } catch (IOException e) { return false; }
        }
        return false;
    }
    public synchronized boolean updateUser(User user) {
        String fileName;
        String id;
        String csvLine;
        if (user instanceof Patient) {
            fileName = PATIENTS_FILE;
            id = ((Patient) user).getPatientId();
            csvLine = ((Patient) user).toCsvString();
        } else if (user instanceof Doctor) {
            fileName = DOCTORS_FILE;
            id = ((Doctor) user).getDoctorId();
            csvLine = ((Doctor) user).toCsvString();
        } else {
            return false;
        }
        List<String> allLines = new ArrayList<>();
        boolean found = false;
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length > 0 && data[0].equals(id)) {
                    allLines.add(csvLine);
                    found = true;
                } else {
                    allLines.add(line);
                }
            }
        } catch (IOException e) { return false; }
        if (found) {
            try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
                for (String line : allLines) pw.println(line);
                return true;
            } catch (IOException e) { return false; }
        }
        return false;
    }
    public synchronized int getPatientCount() {
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(PATIENTS_FILE))) {
            while (br.readLine() != null) count++;
        } catch (IOException e) {}
        return count;
    }
    public synchronized int getDoctorCount() {
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(DOCTORS_FILE))) {
            while (br.readLine() != null) count++;
        } catch (IOException e) {}
        return count;
    }
    public synchronized int getAppointmentCount() {
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(APPOINTMENTS_FILE))) {
            while (br.readLine() != null) count++;
        } catch (IOException e) {}
        return count;
    }
    public synchronized String recoverPassword(String username, String answer) {
        try (BufferedReader br = new BufferedReader(new FileReader(PATIENTS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length > 8 && data[1].equals(username)) {
                    if (data[8].equalsIgnoreCase(answer)) return data[2];
                }
            }
        } catch (IOException e) {}
        try (BufferedReader br = new BufferedReader(new FileReader(DOCTORS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length > 11 && data[1].equals(username)) {
                    if (data[11].equalsIgnoreCase(answer)) return data[2];
                }
            }
        } catch (IOException e) {}
        return null; 
    }
}
class AppLogger {
    private static final String LOG_FILE = "shs_errors.log";
    public static synchronized void log(String message) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            pw.println(new Date() + " - " + message);
        } catch (IOException e) {}
    }
}