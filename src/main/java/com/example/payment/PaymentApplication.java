package com.example.payment;

import com.example.payment.adapter.PayPalProvider;
import com.example.payment.domain.CardPayment;
import com.example.payment.domain.PaymentMethod;
import com.example.payment.domain.UpiPayment;
import com.example.payment.domain.WalletPayment;
import com.example.payment.service.PaymentService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PaymentApplication {

	public static void main(String[] args) {
//		SpringApplication.run(PaymentApplication.class, args);
		PaymentService paymentService = new PaymentService();

		PaymentMethod card=new CardPayment("myCardToken123",210);
		PaymentMethod wallet=new WalletPayment("myWalletId123",230);
		PaymentMethod upi=new UpiPayment("myUpiId123",240);
		System.out.println(paymentService.processPayment(card));
		System.out.println(paymentService.processPayment(wallet));
		System.out.println(paymentService.processPayment(upi));

		PaymentProcessor processor = new PaymentProcessor(new PayPalProvider());
		System.out.println(processor.execute(card));
	}

}
