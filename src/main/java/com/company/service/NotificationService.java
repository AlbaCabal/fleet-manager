package com.company.service;

import com.company.database.NotificationDAO;
import com.company.model.Notification;

import java.util.ArrayList;

public class NotificationService {
    private final NotificationDAO notificationDAO;

    public NotificationService() {
        this(new NotificationDAO());
    }

    public NotificationService(NotificationDAO notificationDAO) {
        this.notificationDAO = notificationDAO;
    }

    /**
     * Get all notifications.
     */
    public ArrayList<Notification> getAll() {
        return notificationDAO.getAll();
    }

    /**
     * Search notification by ID.
     */
    public Notification searchById(int id) {
        if (id <= 0) return null;
        return notificationDAO.searchById(id);
    }

    /**
     * Mark notification as read.
     * @return message describing the outcome
     */
    public String markAsRead(int id) {
        Notification notification = notificationDAO.searchById(id);
        if (notification == null) {
            return "Notification doesn't exist.";
        }
        if (notification.isRead()) {
            return "Notification was already marked as read.";
        }
        notification.setRead(true);
        boolean ok = notificationDAO.update(notification);
        return ok ? "Notification updated successfully." : "Error updating the notification.";
    }

    /**
     * Delete notification.
     * @return message describing the outcome
     */
    public String deleteNotification(int id) {
        if (id <= 0) {
            return "Invalid ID.";
        }
        boolean ok = notificationDAO.delete(id);
        return ok ? "Notification successfully deleted." : "Error deleting the notification.";
    }

    /**
     * Notifications of one employee. Never returns null.
     */
    public ArrayList<Notification> getByEmployeeId(long employeeId) {
        if (employeeId <= 0) {
            return new ArrayList<>();
        }
        return notificationDAO.getByEmployeeId(employeeId);
    }
}
