package model;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class User {
    private long userId;
    private String username;
    private String password;
    private BigDecimal availableFunds;
    private LocalDateTime createdAt;

    public User(long userId, String username, String password, BigDecimal availableFunds) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.availableFunds = availableFunds;
        this.createdAt =  LocalDateTime.now();
    }

     public long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }


    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public BigDecimal getAvailableFunds() {
        return availableFunds;
    }

    public void setAvailableFunds(BigDecimal availableFunds) {
        this.availableFunds = availableFunds;
    }
    
}
