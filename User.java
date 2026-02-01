import java.io.Serializable;
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;
    protected String username;
    protected String password;
    protected String name;
    protected String phone;
    protected String securityQuestion;
    protected String securityAnswer;
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getSecurityQuestion() { return securityQuestion; }
    public String getSecurityAnswer() { return securityAnswer; }
    public void setPassword(String password) { this.password = password; }
    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setSecurityQuestion(String q) { this.securityQuestion = q; }
    public void setSecurityAnswer(String a) { this.securityAnswer = a; }
}