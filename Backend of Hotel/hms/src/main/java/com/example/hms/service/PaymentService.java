package com.example.hms.service;

import com.example.hms.entity.Payment;
import com.example.hms.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public Payment savePayment(Payment payment) {
        return paymentRepository.save(payment);
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public Payment getPaymentById(Integer id) {
        return paymentRepository.findById(id).orElse(null);
    }

    public Payment updatePayment(Integer id, Payment payment) {
        Payment existing = getPaymentById(id);
        if (existing == null) {
            return null;
        }
        existing.setBookingId(payment.getBookingId());
        existing.setReceivedBy(payment.getReceivedBy());
        existing.setAmount(payment.getAmount());
        existing.setPaymentDate(payment.getPaymentDate());
        existing.setMethod(payment.getMethod());
        existing.setStatus(payment.getStatus());
        return paymentRepository.save(existing);
    }

    public void deletePayment(Integer id) {
        paymentRepository.deleteById(id);
    }
}
