package java.com.bnpl.common.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

public class Loan implements Serializable {
    private String loanId;
    private String userId;
    private BigDecimal amount;
    private BigDecimal remainingAmount;
    private int installmentCount;
    private BigDecimal installmentAmount;
    private Date startDate;
    private Date dueDate;
    private String status; // PENDING, APPROVED, ACTIVE, PAID, DEFAULTED

    public Loan() {}

    public Loan(String loanId, String userId, BigDecimal amount, int installmentCount) {
        this.loanId = loanId;
        this.userId = userId;
        this.amount = amount;
        this.remainingAmount = amount;
        this.installmentCount = installmentCount;
        this.installmentAmount = amount.divide(new BigDecimal(installmentCount), 2, BigDecimal.ROUND_HALF_UP);
        this.startDate = new Date();
        this.status = "PENDING";
    }

    // Getters et Setters
    public String getLoanId() { return loanId; }
    public void setLoanId(String loanId) { this.loanId = loanId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public BigDecimal getRemainingAmount() { return remainingAmount; }
    public void setRemainingAmount(BigDecimal remainingAmount) { this.remainingAmount = remainingAmount; }

    public int getInstallmentCount() { return installmentCount; }
    public void setInstallmentCount(int installmentCount) { this.installmentCount = installmentCount; }

    public BigDecimal getInstallmentAmount() { return installmentAmount; }
    public void setInstallmentAmount(BigDecimal installmentAmount) { this.installmentAmount = installmentAmount; }

    public Date getStartDate() { return startDate; }
    public void setStartDate(Date startDate) { this.startDate = startDate; }

    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "Loan{" +
                "loanId='" + loanId + '\'' +
                ", userId='" + userId + '\'' +
                ", amount=" + amount +
                ", remainingAmount=" + remainingAmount +
                ", installmentCount=" + installmentCount +
                ", installmentAmount=" + installmentAmount +
                ", startDate=" + startDate +
                ", status='" + status + '\'' +
                '}';
    }
}
