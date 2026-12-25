package com.placementportal.repository;

import com.placementportal.entity.Notification;
import com.placementportal.entity.RecipientType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Query("""
            SELECT n FROM Notification n
            WHERE (n.recipientType = :allType)
               OR (n.recipientType = :studentType AND n.recipientId = :studentId)
            ORDER BY n.createdAt DESC
            """)
    List<Notification> findForStudent(
            @Param("allType") RecipientType allType,
            @Param("studentType") RecipientType studentType,
            @Param("studentId") Long studentId
    );

    List<Notification> findTop50ByOrderByCreatedAtDesc();

    void deleteByRecipientTypeAndRecipientId(RecipientType recipientType, Long recipientId);
}
