package java.com.bnpl.common.model;

import java.io.Serializable;
import java.math.BigDecimal;

public class User implements Serializable {
    private String id;
    private String username;
    private String password;
    private String email;
    private BigDecimal creditLimit;
    private BigDecimal currentDebt;
    private String status; // ACTIVE, INACTIVE, BLOCKED

    public User() {}

    public User(String id, String username, String password, String email) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.email = email;
        this.creditLimit = new BigDecimal("1000.00");
        this.currentDebt = new BigDecimal("0.00");
        this.status = "ACTIVE";
    }

    // Getters et Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public BigDecimal getCreditLimit() { return creditLimit; }
    public void setCreditLimit(BigDecimal creditLimit) { this.creditLimit = creditLimit; }

    public BigDecimal getCurrentDebt() { return currentDebt; }
    public void setCurrentDebt(BigDecimal currentDebt) { this.currentDebt = currentDebt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "User{" +
                "id='" + id + '\'' +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", creditLimit=" + creditLimit +
                ", currentDebt=" + currentDebt +
                ", status='" + status + '\'' +
                '}';
    }
}
