import java.io.Serializable;
public class Response implements Serializable {
    private static final long serialVersionUID = 999L; 
    private String status; 
    private Object data;
    private String errorMessage;
    public Response(String status, Object data) {
        this.status = status;
        this.data = data;
        this.errorMessage = null;
        System.out.println("RESPONSE DEBUG (Inside Constructor): Creating Response. Status=" + status + ", Data=" + data);
    }
    public Response(String status, String errorMessage) {
        this.status = status;
        this.data = null;
        this.errorMessage = errorMessage;
    }
    public String getStatus() { return status; }
    public Object getData() { return data; }
    public String getErrorMessage() { return errorMessage; }
}