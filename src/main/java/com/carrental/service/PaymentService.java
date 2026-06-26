package com.carrental.service;

import com.carrental.entity.Payment;
import java.math.BigDecimal;
import java.util.List;

public interface PaymentService {
    Payment processPayment(Long bookingId, String paymentMethod, String cardNumber) throws Exception;
    BigDecimal getTotalRevenue();
    List<Payment> getAllPayments();
}
