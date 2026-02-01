import java.io.*;
import java.net.Socket;
public class Client {
    private static Client instance;
    private Socket socket;
    private ObjectOutputStream oos;
    private ObjectInputStream ois;
    private Client() {
    }
    public static synchronized Client getInstance() {
        if (instance == null) {
            instance = new Client();
        }
        return instance;
    }
    public boolean connect(String host, int port) {
        try {
            socket = new Socket(host, port);
            oos = new ObjectOutputStream(socket.getOutputStream());
            ois = new ObjectInputStream(socket.getInputStream());
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    public Response sendRequest(Request request) {
        try {
            oos.writeObject(request);
            oos.flush();
            Response res = (Response) ois.readObject();
            if (request.getCommand().equals("GET_SENSOR_DATA")) {
                System.out.println("CLIENT DEBUG: Sent GET_SENSOR_DATA");
                System.out.println("CLIENT DEBUG: Received Status: " + res.getStatus());
                System.out.println("CLIENT DEBUG: Received Data: " + res.getData());
            }
            return res;
        } catch (Exception e) {
            e.printStackTrace();
            return new Response("ERROR", "Connection error: " + e.getMessage());
        }
    }
    public void disconnect() {
       try {
            if (oos != null) oos.close();
            if (ois != null) ois.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}