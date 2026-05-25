package com.skillmatch.service.impl;

import com.skillmatch.dto.request.PaymentIntentRequest;
import com.skillmatch.dto.response.PaymentIntentResponse;
import com.skillmatch.exception.PaymentProcessingException;
import com.skillmatch.exception.ResourceNotFoundException;
import com.skillmatch.model.entity.EmpresaPerfil;
import com.skillmatch.model.entity.User;
import com.skillmatch.model.enums.Suscripcion;
import com.skillmatch.repository.EmpresaPerfilRepository;
import com.skillmatch.repository.UserRepository;
import com.skillmatch.service.StripeService;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Customer;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;
import com.stripe.param.CustomerCreateParams;
import com.stripe.param.PaymentIntentCreateParams;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class StripeServiceImpl implements StripeService {

    private final UserRepository userRepository;
    private final EmpresaPerfilRepository empresaPerfilRepository;

    @Value("${app.stripe.secret-key}")
    private String secretKey;

    @Value("${app.stripe.webhook-secret}")
    private String webhookSecret;

    @PostConstruct
    public void init() {
        Stripe.apiKey = secretKey;
    }

    @Override
    public PaymentIntentResponse createPaymentIntent(PaymentIntentRequest request, Long empresaUserId) {
        User user = userRepository.findById(empresaUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", empresaUserId));

        EmpresaPerfil empresa = empresaPerfilRepository.findByUserId(empresaUserId)
                .orElseThrow(() -> new ResourceNotFoundException("EmpresaPerfil", "userId", empresaUserId));

        try {
            long amount = getAmountForPriceId(request.getPriceId());
            String description = getDescriptionForPriceId(request.getPriceId());

            String customerId = empresa.getStripeCustomerId();
            if (customerId == null) {
                Customer customer = Customer.create(CustomerCreateParams.builder()
                        .setEmail(user.getEmail())
                        .setName(user.getNombre() + " " + user.getApellido())
                        .putMetadata("empresaUserId", String.valueOf(empresaUserId))
                        .build());
                customerId = customer.getId();
                empresa.setStripeCustomerId(customerId);
                empresaPerfilRepository.save(empresa);
            }

            PaymentIntentCreateParams paramsWithCustomer = PaymentIntentCreateParams.builder()
                    .setAmount(amount)
                    .setCurrency("usd")
                    .setDescription(description)
                    .setCustomer(customerId)
                    .setReceiptEmail(user.getEmail())
                    .putMetadata("empresaUserId", String.valueOf(empresaUserId))
                    .putMetadata("priceId", request.getPriceId())
                    .build();

            PaymentIntent paymentIntent = PaymentIntent.create(paramsWithCustomer);

            log.info("PaymentIntent creado para empresa: {}", empresaUserId);

            return PaymentIntentResponse.builder()
                    .clientSecret(paymentIntent.getClientSecret())
                    .paymentIntentId(paymentIntent.getId())
                    .amount(String.valueOf(paymentIntent.getAmount() / 100.0))
                    .currency(paymentIntent.getCurrency())
                    .build();

        } catch (StripeException e) {
            log.error("Error creando PaymentIntent: {}", e.getMessage());
            throw new PaymentProcessingException("Error al procesar el pago: " + e.getMessage(), e);
        }
    }

    @Override
    public String handleWebhook(String payload, String sigHeader) {
        try {
            Event event = Webhook.constructEvent(payload, sigHeader, webhookSecret);

            switch (event.getType()) {
                case "payment_intent.succeeded" -> {
                    PaymentIntent paymentIntent = (PaymentIntent) event.getDataObjectDeserializer()
                            .getObject()
                            .orElseThrow(() -> new PaymentProcessingException("No se pudo deserializar el PaymentIntent"));

                    String empresaUserIdStr = paymentIntent.getMetadata().get("empresaUserId");
                    if (empresaUserIdStr != null) {
                        Long empresaUserId = Long.parseLong(empresaUserIdStr);
                        actualizarSuscripcion(empresaUserId, Suscripcion.PRO);
                    }
                }
                default -> log.debug("Evento no manejado: {}", event.getType());
            }

            return "OK";
        } catch (StripeException e) {
            log.error("Error en webhook: {}", e.getMessage());
            throw new PaymentProcessingException("Error en webhook: " + e.getMessage(), e);
        }
    }

    private void actualizarSuscripcion(Long empresaUserId, Suscripcion suscripcion) {
        empresaPerfilRepository.findByUserId(empresaUserId).ifPresent(empresa -> {
            empresa.setSuscripcion(suscripcion);
            empresaPerfilRepository.save(empresa);
            log.info("Suscripcion actualizada para empresa {}: {}", empresaUserId, suscripcion);
        });
    }

    private long getAmountForPriceId(String priceId) {
        if (priceId == null) return 9900L;
        return switch (priceId) {
            case "price_pro" -> 9900L;
            case "price_enterprise" -> 29900L;
            default -> {
                log.warn("PriceId desconocido: {}, usando monto por defecto 99.00", priceId);
                yield 9900L;
            }
        };
    }

    private String getDescriptionForPriceId(String priceId) {
        if (priceId == null) return "Suscripcion SkillMatch";
        return switch (priceId) {
            case "price_pro" -> "Suscripcion PRO SkillMatch";
            case "price_enterprise" -> "Suscripcion Enterprise SkillMatch";
            default -> "Suscripcion SkillMatch";
        };
    }
}
