package com.skillmatch.service;

import com.skillmatch.dto.request.PaymentIntentRequest;
import com.skillmatch.dto.response.PaymentIntentResponse;

public interface StripeService {
    PaymentIntentResponse createPaymentIntent(PaymentIntentRequest request, Long empresaUserId);
    String handleWebhook(String payload, String sigHeader);
}
