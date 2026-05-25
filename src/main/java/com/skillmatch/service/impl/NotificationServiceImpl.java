package com.skillmatch.service.impl;

import com.skillmatch.dto.response.NotificationResponse;
import com.skillmatch.event.NotificacionEmailEvent;
import com.skillmatch.exception.ResourceNotFoundException;
import com.skillmatch.model.entity.Notification;
import com.skillmatch.repository.NotificationRepository;
import com.skillmatch.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public void createNotification(Long userId, String tipo, String mensaje) {
        Notification notification = Notification.builder()
                .userId(userId)
                .tipo(tipo)
                .mensaje(mensaje)
                .build();

        notification = notificationRepository.save(notification);

        eventPublisher.publishEvent(new NotificacionEmailEvent(
                this, String.valueOf(userId), tipo, Map.of("mensaje", mensaje)));

        log.info("Notificación creada para usuario {}: {}", userId, tipo);
    }

    @Override
    public List<NotificationResponse> getNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(n -> NotificationResponse.builder()
                        .id(n.getId())
                        .userId(n.getUserId())
                        .tipo(n.getTipo())
                        .mensaje(n.getMensaje())
                        .leida(n.isLeida())
                        .createdAt(n.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", notificationId));
        notification.setLeida(true);
        notificationRepository.save(notification);
        log.info("Notificación marcada como leída: {}", notificationId);
    }
}
