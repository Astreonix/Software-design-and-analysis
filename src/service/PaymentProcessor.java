package service;

import model.Payment;

public interface PaymentProcessor {
    boolean process(Payment payment, double amount);
}
