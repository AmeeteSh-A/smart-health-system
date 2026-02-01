import org.junit.Test;
import static org.junit.Assert.*;
public class ProjectTests {
    @Test
    public void testPatientCreation() {
        Patient p = new Patient("ameetesh", "1234", "Ameetesh Awadh", "9876543210", "ameet@gmail.com", Patient.Location.REMOTE, "Pet?", "Dog");
        assertEquals("Ameetesh Awadh", p.getName());
        assertEquals(Patient.Location.REMOTE, p.getLocation());
        assertEquals("Dog", p.getSecurityAnswer()); 
    }
    @Test
    public void testPatientCsvString() {
        Patient p = new Patient("atirek", "1234", "Atirek Sharma", "9988776655", "atirek@yahoo.com", Patient.Location.OPD, "City?", "Delhi");
        p.setPatientId("GP/2025/101"); 
        String csv = p.toCsvString();
        assertTrue(csv.contains("GP/2025/101"));
        assertTrue(csv.contains("OPD"));
        assertTrue(csv.contains("Delhi")); 
    }
    @Test
    public void testPatientIdSetter() {
        Patient p = new Patient("anuj", "1234", "Anuj Kumar", "1122334455", "anuj@hotmail.com", Patient.Location.LOCAL, "Color?", "Red");
        p.setPatientId("P-500");
        assertEquals("P-500", p.getPatientId());
    }
    @Test
    public void testDoctorCreation() {
        Doctor d = new Doctor("salman", "1234", "Dr. Salman Khan", "Cardiology", "SPECIALIST", true, false, "Mon-Wed 10-2", "Room 101", "School?", "DPS");
        assertEquals("Cardiology", d.getDepartment());
        assertTrue(d.isHoD());
    }
    @Test
    public void testDoctorRankEnum() {
        Doctor d = new Doctor("srk", "1234", "Dr. Shahrukh Khan", "Neurology", "SENIOR_RESIDENT", false, false, "Tue-Thu 9-5", "Room 202", "Food?", "Pizza");
        assertEquals(Doctor.Rank.SENIOR_RESIDENT, d.getRank());
    }
    @Test
    public void testDoctorCsvGeneration() {
        Doctor d = new Doctor("salman", "1234", "Dr. Salman Khan", "Cardiology", "SPECIALIST", false, true, "9-5", "101", "Pet?", "Cat");
        d.setDoctorId("DOC-101");
        String csv = d.toCsvString();
        assertTrue(csv.contains("DOC-101"));
        assertTrue(csv.contains("Cardiology"));
        assertTrue(csv.contains("true"));
        assertTrue(csv.contains("Cat")); 
    }
    @Test
    public void testAppointmentCreation() {
        Appointment appt = new Appointment("P-500", "DOC-101", "25-11-2025");
        assertEquals("P-500", appt.getPatientId());
        assertEquals("DOC-101", appt.getDoctorId());
    }
    @Test
    public void testAppointmentCsv() {
        Appointment appt = new Appointment("P-101", "D-202", "01-01-2026");
        assertEquals("P-101,D-202,01-01-2026", appt.toCsvString());
    }
    @Test
    public void testSingletonInstance() {
        DataManager dm1 = DataManager.getInstance();
        DataManager dm2 = DataManager.getInstance();
        assertSame("DataManager should return the same instance", dm1, dm2);
    }
    @Test
    public void testAdminLoginCheck() {
        Admin a = new Admin("admin", "admin"); 
        assertEquals("System Administrator", a.getName());
    }
}