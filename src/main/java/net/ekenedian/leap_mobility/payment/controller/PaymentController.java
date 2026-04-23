package net.ekenedian.leap_mobility.payment.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.ekenedian.leap_mobility.payment.dto.CustomerPaymentRequest;
import net.ekenedian.leap_mobility.payment.dto.PaymentAcceptedResponse;
import net.ekenedian.leap_mobility.payment.service.PaymentIngressService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentIngressService paymentIngressService;

    @PostMapping
    public ResponseEntity<PaymentAcceptedResponse> acceptPayment(@Valid @RequestBody CustomerPaymentRequest request) {
        String reference;
        try {
            reference = paymentIngressService.enqueue(request);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage(), exception);
        }
        PaymentAcceptedResponse response = new PaymentAcceptedResponse(reference, "QUEUED");
        return ResponseEntity.accepted().body(response);
    }
}
