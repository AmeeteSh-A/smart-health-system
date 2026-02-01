import java.io.Serializable;
public class Admin extends User implements Serializable {
    private static final long serialVersionUID = 4L;
    public Admin(String username, String password) {
        this.username = username;
        this.password = password;
        this.name = "System Administrator";
    }
}