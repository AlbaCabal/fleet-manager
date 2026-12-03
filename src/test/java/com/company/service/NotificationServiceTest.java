package com.company.service;

import com.company.database.NotificationDAO;
import com.company.model.Notification;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** Needs a MySQL database with schema.sql + seed.sql loaded (run with -Pintegration). */
@Tag("integration")
class NotificationServiceTest {

    @Test
    void searchByIdDoesNotExist() {
        NotificationService service = new NotificationService();
        assertNull(service.searchById(-1));
    }

    @Test
    void getAll() {
        NotificationService service = new NotificationService();
        assertNotNull(service.getAll());
    }

    @Test
    void deleteNotificationIdInvalid() {
        NotificationService service = new NotificationService();
        assertEquals("Invalid ID.", service.deleteNotification(0));
    }

    @Test
    void markAsReadNoExists() {
        NotificationService service = new NotificationService();
        assertEquals("Notification doesn't exist.", service.markAsRead(999999));
    }

    @Test
    void markAsRead() {
        NotificationDAO dao = new NotificationDAO();
        NotificationService service = new NotificationService();

        Notification n = new Notification(
                0,
                1,
                1L,
                1,
                LocalDate.now(),
                false,
                "Test"
        );
        dao.insert(n);
        String result = service.markAsRead(n.getId());
        assertEquals("Notification updated successfully.", result);
        dao.delete(n.getId());
    }
}