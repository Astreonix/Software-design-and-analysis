package service;

import model.Payment;

public interface PaymentMethod {
    String getName();
    String getPrimaryInputLabel();
    String getSecondaryInputLabel();
    boolean isInputValid(String primaryInput, String secondaryInput);
    Payment createPayment(int paymentId, String primaryInput, String secondaryInput);
}
