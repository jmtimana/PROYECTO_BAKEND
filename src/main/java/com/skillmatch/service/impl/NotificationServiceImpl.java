package com.skillmatch.service.impl;

import com.skillmatch.dto.response.NotificationResponse;
import com.skillmatch.event.NotificacionEmailEvent;
import com.skillmatch.exception.ResourceNotFoundException;
import com.skillmatch.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final ApplicationEventPublisher eventPublisher;
    private final Map<Long, List<InternalNotification>> notificationsStore = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    @Override
    public void createNotification(Long userId, String tipo, String mensaje) {
        InternalNotification notification = new InternalNotification(
                idCounter.getAndIncrement(), userId, tipo, mensaje, false, LocalDateTime.now());

        notificationsStore.computeIfAbsent(userId, k -> new ArrayList<>()).add(notification);

        eventPublisher.publishEvent(new NotificacionEmailEvent(
                this, String.valueOf(userId), tipo, Map.of("mensaje", mensaje)));

        log.info("Notificación creada para usuario {}: {}", userId, tipo);
    }

    @Override
    public List<NotificationResponse> getNotifications(Long userId) {
        return notificationsStore.getOrDefault(userId, new ArrayList<>())
                .stream()
                .map(n -> NotificationResponse.builder()
                        .id(n.id())
                        .userId(n.userId())
                        .tipo(n.tipo())
                        .mensaje(n.mensaje())
                        .leida(n.leida())
                        .createdAt(n.createdAt())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public void markAsRead(Long notificationId) {
        for (List<InternalNotification> notifications : notificationsStore.values()) {
            for (int i = 0; i < notifications.size(); i++) {
                if (notifications.get(i).id().equals(notificationId)) {
                    InternalNotification n = notifications.get(i);
                    notifications.set(i, new InternalNotification(
                            n.id(), n.userId(), n.tipo(), n.mensaje(), true, n.createdAt()));
                    log.info("Notificación marcada como leída: {}", notificationId);
                    return;
                }
            }
        }
        throw new ResourceNotFoundException("Notification", "id", notificationId);
    }

    private record InternalNotification(Long id, Long userId, String tipo, String mensaje,
                                        Boolean leida, LocalDateTime createdAt) {}
}
