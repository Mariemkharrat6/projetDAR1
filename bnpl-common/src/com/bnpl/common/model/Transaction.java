package java.com.bnpl.common.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

public class Transaction implements Serializable {
    private String transactionId;
    private String loanId;
    private String userId;
    private BigDecimal amount;
    private Date transactionDate;
    private String type; // PAYMENT, LOAN_DISBURSEMENT, FEE
    private String status; // SUCCESS, FAILED, PENDING

    public Transaction() {}

    public Transaction(String transactionId, String loanId, String userId, BigDecimal amount, String type) {
        this.transactionId = transactionId;
        this.loanId = loanId;
        this.userId = userId;
        this.amount = amount;
        this.transactionDate = new Date();
        this.type = type;
        this.status = "SUCCESS";
    }

    // Getters et Setters
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getLoanId() { return loanId; }
    public void setLoanId(String loanId) { this.loanId = loanId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public Date getTransactionDate() { return transactionDate; }
    public void setTransactionDate(Date transactionDate) { this.transactionDate = transactionDate; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "Transaction{" +
                "transactionId='" + transactionId + '\'' +
                ", loanId='" + loanId + '\'' +
                ", userId='" + userId + '\'' +
                ", amount=" + amount +
                ", transactionDate=" + transactionDate +
                ", type='" + type + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
