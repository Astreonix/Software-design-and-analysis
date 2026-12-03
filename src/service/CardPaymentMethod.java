package service;

import model.CardPayment;
import model.Payment;

public class CardPaymentMethod implements PaymentMethod {
    @Override
    public String getName() {
        return "Card";
    }

    @Override
    public String getPrimaryInputLabel() {
        return "Cardholder name";
    }

    @Override
    public String getSecondaryInputLabel() {
        return "Card last four digits";
    }

    @Override
    public boolean isInputValid(String primaryInput, String secondaryInput) {
        return primaryInput != null && !primaryInput.trim().isEmpty()
                && secondaryInput != null && secondaryInput.matches("\\d{4}");
    }

    @Override
    public Payment createPayment(int paymentId, String primaryInput, String secondaryInput) {
        return new CardPayment(paymentId, primaryInput, secondaryInput);
    }

    @Override
    public String toString() {
        return getName();
    }
}
