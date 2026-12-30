package com.example.orders.controller;

import com.example.orders.PaymentService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/")
    public String getAmount(){
        return "Hello! Total Amount is: "+120;
    }

    @PostMapping("/{amount}")
    public String pay(@PathVariable double amount){
        return paymentService.makePayment(amount);
    }

}
