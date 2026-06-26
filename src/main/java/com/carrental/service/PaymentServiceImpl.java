package com.carrental.service;

import com.carrental.entity.Booking;
import com.carrental.entity.Payment;
import com.carrental.repository.BookingRepository;
import com.carrental.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;

    @Autowired
    public PaymentServiceImpl(PaymentRepository paymentRepository, BookingRepository bookingRepository) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
    }

    @Override
    public Payment processPayment(Long bookingId, String paymentMethod, String cardNumber) throws Exception {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new Exception("Booking not found!"));

        if ("CANCELLED".equals(booking.getStatus()) || "REJECTED".equals(booking.getStatus())) {
            throw new Exception("Cannot pay for a " + booking.getStatus() + " booking.");
        }

        // Mock payment processing: check if card info is basic length for form validation
        if ("Credit Card".equalsIgnoreCase(paymentMethod) && (cardNumber == null || cardNumber.trim().length() < 16)) {
            throw new Exception("Invalid credit card details!");
        }

        // Generate Transaction ID
        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();

        Payment payment = new Payment(booking, booking.getTotalPrice(), paymentMethod, "COMPLETED", transactionId);
        
        // Save payment
        Payment savedPayment = paymentRepository.save(payment);

        return savedPayment;
    }

    @Override
    public BigDecimal getTotalRevenue() {
        return paymentRepository.getTotalRevenue();
    }

    @Override
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }
}
