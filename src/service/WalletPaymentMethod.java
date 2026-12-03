package service;

import model.Payment;
import model.WalletPayment;

public class WalletPaymentMethod implements PaymentMethod {
    @Override
    public String getName() {
        return "Wallet";
    }

    @Override
    public String getPrimaryInputLabel() {
        return "Wallet provider";
    }

    @Override
    public String getSecondaryInputLabel() {
        return "Wallet number (10-15 digits)";
    }

    @Override
    public boolean isInputValid(String primaryInput, String secondaryInput) {
        return primaryInput != null && !primaryInput.trim().isEmpty()
                && secondaryInput != null && secondaryInput.matches("\\d{10,15}");
    }

    @Override
    public Payment createPayment(int paymentId, String primaryInput, String secondaryInput) {
        return new WalletPayment(paymentId, primaryInput, secondaryInput);
    }

    @Override
    public String toString() {
        return getName();
    }
}
