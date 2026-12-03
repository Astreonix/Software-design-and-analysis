package service;

import model.CashOnDeliveryPayment;
import model.Payment;

public class CashOnDeliveryPaymentMethod implements PaymentMethod {
    @Override
    public String getName() {
        return "Cash on delivery";
    }

    @Override
    public String getPrimaryInputLabel() {
        return "";
    }

    @Override
    public String getSecondaryInputLabel() {
        return "";
    }

    @Override
    public boolean isInputValid(String primaryInput, String secondaryInput) {
        return true;
    }

    @Override
    public Payment createPayment(int paymentId, String primaryInput, String secondaryInput) {
        return new CashOnDeliveryPayment(paymentId);
    }

    @Override
    public String toString() {
        return getName();
    }
}
