package service;

import model.BankTransferPayment;
import model.Payment;

public class BankTransferPaymentMethod implements PaymentMethod {
    @Override
    public String getName() {
        return "Bank transfer";
    }

    @Override
    public String getPrimaryInputLabel() {
        return "Bank name";
    }

    @Override
    public String getSecondaryInputLabel() {
        return "Account reference (4-20 digits)";
    }

    @Override
    public boolean isInputValid(String primaryInput, String secondaryInput) {
        return primaryInput != null && !primaryInput.trim().isEmpty()
                && secondaryInput != null && secondaryInput.matches("\\d{4,20}");
    }

    @Override
    public Payment createPayment(int paymentId, String primaryInput, String secondaryInput) {
        return new BankTransferPayment(paymentId, primaryInput, secondaryInput);
    }

    @Override
    public String toString() {
        return getName();
    }
}
