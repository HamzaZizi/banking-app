package com.harness.demo.cibanking.service;

import com.harness.demo.cibanking.model.Notification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationServiceTest {

    private NotificationService service;

    @BeforeEach
    void setUp() {
        service = new NotificationService();
    }

    @Test
    void getNotifications_returnsAllSeededNotifications() {
        List<Notification> notifications = service.getNotifications();
        assertThat(notifications).hasSize(6);
        assertThat(notifications).extracting(Notification::getId)
                .containsExactly("ntf-001", "ntf-002", "ntf-003", "ntf-004", "ntf-005", "ntf-006");
    }

    @Test
    void getUnreadCount_countsOnlyUnreadNotifications() {
        long unreadCount = service.getUnreadCount();
        assertThat(unreadCount).isEqualTo(2);
    }

    @Test
    void markRead_marksNotificationAsRead() {
        Notification notification = service.markRead("ntf-001");
        assertThat(notification).isNotNull();
        assertThat(notification.isRead()).isTrue();
    }

    @Test
    void markRead_returnsNullForUnknownId() {
        Notification result = service.markRead("unknown-notification");
        assertThat(result).isNull();
    }

    @Test
    void markRead_decreasesUnreadCount() {
        long beforeCount = service.getUnreadCount();
        service.markRead("ntf-001");
        long afterCount = service.getUnreadCount();
        assertThat(afterCount).isEqualTo(beforeCount - 1);
    }

    @Test
    void markRead_idempotentForAlreadyReadNotification() {
        service.markRead("ntf-003");
        long countBefore = service.getUnreadCount();

        service.markRead("ntf-003");
        long countAfter = service.getUnreadCount();

        assertThat(countAfter).isEqualTo(countBefore);
    }

    @Test
    void getNotifications_containsExpectedTypes() {
        List<Notification> notifications = service.getNotifications();
        assertThat(notifications).extracting(Notification::getType)
                .contains("SECURITY", "PAYMENT", "INFO", "OFFER");
    }
}
