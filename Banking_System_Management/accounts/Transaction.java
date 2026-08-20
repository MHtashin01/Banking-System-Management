package accounts;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;

    private String type;
    private double amount;
    private double postBalance;
    private String timestamp;
    private String memo;

    public Transaction(String type, double amount, double postBalance, String memo) {
        this.type = type;
        this.amount = amount;
        this.postBalance = postBalance;
        this.memo = memo;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public String getType() { return type; }
    public double getAmount() { return amount; }
    public double getPostBalance() { return postBalance; }
    public String getTimestamp() { return timestamp; }
    public String getMemo() { return memo; }
}
