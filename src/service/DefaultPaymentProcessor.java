package service;

import model.Payment;

public class DefaultPaymentProcessor implements PaymentProcessor {
    @Override
    public boolean process(Payment payment, double amount) {
        // The concrete payment subtype supplies its own processing behavior.
        return payment != null && payment.process(amount);
    }
}
