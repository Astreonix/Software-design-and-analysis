package model;

public class BankTransferPayment extends Payment {
    private String bankName;
    private String accountReference;

    public BankTransferPayment(int paymentId, String bankName, String accountReference) {
        super(paymentId);
        this.bankName = bankName;
        this.accountReference = accountReference;
    }

    @Override
    public boolean process(double amount) {
        if (amount > 0 && bankName != null && !bankName.trim().isEmpty()
                && accountReference != null && accountReference.matches("\\d{4,20}")) {
            setAmount(amount);
            setPaymentStatus("Paid");
            setTransactionRef("BANK-" + accountReference.substring(accountReference.length() - 4));
            return true;
        }
        markFailed("Bank transfer details are invalid");
        return false;
    }

    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }
    public String getAccountReference() { return accountReference; }
    public void setAccountReference(String accountReference) { this.accountReference = accountReference; }
}
