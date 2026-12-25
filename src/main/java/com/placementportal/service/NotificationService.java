package com.placementportal.service;

import com.placementportal.dto.request.NotificationCreateRequest;
import com.placementportal.dto.response.NotificationResponse;
import com.placementportal.entity.Notification;
import com.placementportal.entity.NotificationType;
import com.placementportal.entity.RecipientType;
import com.placementportal.exception.ResourceNotFoundException;
import com.placementportal.repository.NotificationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public NotificationResponse createNotification(NotificationCreateRequest request) {
        if (request.getRecipientType() == RecipientType.STUDENT && request.getRecipientId() == null) {
            throw new IllegalArgumentException("Recipient student ID is required for student notifications");
        }
        Notification n = new Notification();
        n.setRecipientType(request.getRecipientType());
        n.setRecipientId(request.getRecipientType() == RecipientType.ALL_STUDENTS ? null : request.getRecipientId());
        n.setTitle(request.getTitle().trim());
        n.setMessage(request.getMessage().trim());
        n.setType(request.getType() != null ? request.getType() : NotificationType.ANNOUNCEMENT);
        n.setIsRead(false);
        return mapToResponse(notificationRepository.save(n));
    }

    @Transactional
    public void notifyStudent(Long studentId, String title, String message, NotificationType type) {
        Notification n = new Notification();
        n.setRecipientType(RecipientType.STUDENT);
        n.setRecipientId(studentId);
        n.setTitle(title);
        n.setMessage(message);
        n.setType(type);
        n.setIsRead(false);
        notificationRepository.save(n);
    }

    @Transactional
    public void notifyAllStudents(String title, String message, NotificationType type) {
        Notification n = new Notification();
        n.setRecipientType(RecipientType.ALL_STUDENTS);
        n.setRecipientId(null);
        n.setTitle(title);
        n.setMessage(message);
        n.setType(type);
        n.setIsRead(false);
        notificationRepository.save(n);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getStudentNotifications(Long studentId) {
        return notificationRepository
                .findForStudent(RecipientType.ALL_STUDENTS, RecipientType.STUDENT, studentId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getRecentNotifications() {
        return notificationRepository.findTop50ByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public NotificationResponse markAsRead(Long notificationId, Long studentId) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (n.getRecipientType() == RecipientType.STUDENT && !studentId.equals(n.getRecipientId())) {
            throw new ResourceNotFoundException("Notification not found");
        }
        n.setIsRead(true);
        return mapToResponse(notificationRepository.save(n));
    }

    @Transactional
    public void markAllAsRead(Long studentId) {
        List<Notification> list = notificationRepository
                .findForStudent(RecipientType.ALL_STUDENTS, RecipientType.STUDENT, studentId);
        for (Notification n : list) {
            if (!Boolean.TRUE.equals(n.getIsRead())) {
                n.setIsRead(true);
            }
        }
        notificationRepository.saveAll(list);
    }

    public NotificationResponse mapToResponse(Notification n) {
        NotificationResponse r = new NotificationResponse();
        r.setId(n.getId());
        r.setRecipientType(n.getRecipientType());
        r.setRecipientId(n.getRecipientId());
        r.setTitle(n.getTitle());
        r.setMessage(n.getMessage());
        r.setType(n.getType());
        r.setIsRead(Boolean.TRUE.equals(n.getIsRead()));
        r.setCreatedAt(n.getCreatedAt());
        return r;
    }
}
