import java.io.*;
import java.net.Socket;
import java.util.List;
public class ClientHandler implements Runnable {
    private Socket clientSocket;
    private ObjectOutputStream oos;
    private ObjectInputStream ois;
    private DataManager dataManager;
    public ClientHandler(Socket socket) {
        try {
            this.clientSocket = socket;
            this.oos = new ObjectOutputStream(clientSocket.getOutputStream());
            this.ois = new ObjectInputStream(clientSocket.getInputStream());
            this.dataManager = DataManager.getInstance();
        } catch (IOException e) {
            AppLogger.log("ClientHandler error: " + e.getMessage());
        }
    }
    @Override
    public void run() {
        try {
            Request request;
            while ((request = (Request) ois.readObject()) != null) {
                handleRequest(request);
            }
        } catch (EOFException e) {
            System.out.println("Client disconnected.");
        } catch (Exception e) {
            AppLogger.log("Error in ClientHandler run: " + e.getMessage());
        } finally {
            closeConnection();
        }
    }
    private void handleRequest(Request request) throws IOException {
        String command = request.getCommand();
        System.out.println("Received command: " + command);
        switch (command) {
            case "LOGIN":
                String[] credentials = (String[]) request.getPayload();
                User user = dataManager.login(credentials[0], credentials[1]);
                oos.writeObject(user != null ? new Response("SUCCESS", user) : new Response("ERROR", "Invalid login"));
                break;
            case "REGISTER_PATIENT":
                Patient newPatient = (Patient) request.getPayload();
                Patient registeredPatient = dataManager.registerPatient(newPatient);
                oos.writeObject(registeredPatient != null ? new Response("SUCCESS", registeredPatient) : new Response("ERROR", "Registration failed"));
                break;
            case "GET_DOCTORS":
                oos.writeObject(new Response("SUCCESS", dataManager.getAllDoctors()));
                break;
            case "ADD_DOCTOR":
                Doctor doc = (Doctor) request.getPayload();
                boolean success = dataManager.addDoctor(doc);
                oos.writeObject(success ? new Response("SUCCESS", "Doctor added") : new Response("ERROR", "Failed to add doctor"));
                break;
            case "GET_MY_PATIENTS":
                String docId = (String) request.getPayload();
                oos.writeObject(new Response("SUCCESS", dataManager.getPatientsForDoctor(docId)));
                break;
            case "GET_ALL_PATIENTS":
                oos.writeObject(new Response("SUCCESS", dataManager.getAllPatients()));
                break;
            case "BOOK_APPOINTMENT":
                Appointment appt = (Appointment) request.getPayload();
                boolean booked = dataManager.bookAppointment(appt);
                oos.writeObject(new Response(booked ? "SUCCESS" : "ERROR", null));
                break;
            case "GET_SENSOR_DATA":
                String[] getPayload = (String[]) request.getPayload();
                String data = dataManager.getSensorData(getPayload[0], getPayload[1]);
                System.out.println("SERVER FORCE DEBUG: Data variable is -> " + data);
                oos.writeObject(new Response("SUCCESS", (Object) data));
                break;
            case "ADD_SENSOR_DATA":
                String[] addPayload = (String[]) request.getPayload();
                boolean added = dataManager.addSensorData(addPayload[0], addPayload[1], addPayload[2]);
                oos.writeObject(new Response(added ? "SUCCESS" : "ERROR", null));
                break;
            case "GET_PATIENT_HISTORY":
                String histPid = (String) request.getPayload();
                oos.writeObject(new Response("SUCCESS", dataManager.getPatientHistory(histPid)));
                break;
            case "CREATE_REQUEST":
                ConsultationRequest req = (ConsultationRequest) request.getPayload();
                boolean created = dataManager.createConsultationRequest(req);
                oos.writeObject(new Response(created ? "SUCCESS" : "ERROR", null));
                break;
            case "GET_OPEN_REQUESTS":
                String specialty = (String) request.getPayload();
                List<ConsultationRequest> openReqs = dataManager.getOpenRequestsBySpecialty(specialty);
                oos.writeObject(new Response("SUCCESS", openReqs));
                break;
            case "ACCEPT_REQUEST":
                String[] acceptPayload = (String[]) request.getPayload();
                boolean accepted = dataManager.acceptRequest(acceptPayload[0], acceptPayload[1]);
                oos.writeObject(new Response(accepted ? "SUCCESS" : "ERROR", null));
                break;
            case "DELETE_USER":
                String[] deletePayload = (String[]) request.getPayload();
                boolean deleted = dataManager.deleteUser(deletePayload[0], deletePayload[1]);
                oos.writeObject(new Response(deleted ? "SUCCESS" : "ERROR", null));
                break;
            case "UPDATE_USER":
                User u = (User) request.getPayload();
                boolean updated = dataManager.updateUser(u);
                oos.writeObject(new Response(updated ? "SUCCESS" : "ERROR", null));
                break;
            case "GET_STATS":
                int[] stats = new int[3];
                stats[0] = dataManager.getPatientCount();
                stats[1] = dataManager.getDoctorCount();
                stats[2] = dataManager.getAppointmentCount();
                oos.writeObject(new Response("SUCCESS", stats));
                break;
            case "RECOVER_PASSWORD":
                String[] recPayload = (String[]) request.getPayload();
                String password = dataManager.recoverPassword(recPayload[0], recPayload[1]);
                if (password != null) {
                    oos.writeObject(new Response("SUCCESS", (Object) password));
                } else {
                    oos.writeObject(new Response("ERROR", "Incorrect username or answer."));
                }
                break;
            default:
                oos.writeObject(new Response("ERROR", "Unknown command"));
                break;
        }
        oos.flush();
    }
    private void closeConnection() {
        try {
            if (oos != null) oos.close();
            if (ois != null) ois.close();
            if (clientSocket != null) clientSocket.close();
        } catch (IOException e) {}
    }
}