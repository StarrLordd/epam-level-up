package com.example.payment;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.Filter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;


@SpringBootApplication
public class PaymentApplication {

	public static void main(String[] args) {
		SpringApplication.run(PaymentApplication.class, args);
	}

	@Bean
	public FilterRegistrationBean<Filter> cachePolicyFilter() {

		FilterRegistrationBean<Filter> registration =
				new FilterRegistrationBean<>();

		registration.setFilter((request, response, chain) -> {

			HttpServletResponse httpResponse =
					(HttpServletResponse) response;

			httpResponse.setHeader(
					"Cache-Control", "no-store");

			chain.doFilter(request, response);
		});

		registration.addUrlPatterns("/*");
		registration.setDispatcherTypes(
				DispatcherType.REQUEST,
				DispatcherType.ERROR);

		return registration;
	}
}
