package com.ziad.pay.test.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ziad.pay.executer.DatabaseRun;
import com.ziad.pay.model.Notification;
import com.ziad.pay.services.NotificationServices;

class NotificationServicesTest {

    private static final String TEST_DB_FILE = "test_notificationservice.db";
    private static final String TEST_DB_URL = "jdbc:sqlite:" + TEST_DB_FILE;

    private NotificationServices notificationServices;

    @BeforeEach
    void setUp() {
        new File(TEST_DB_FILE).delete();
        DatabaseRun.setDB_URL(TEST_DB_URL);
        DatabaseRun.createTables();
        notificationServices = new NotificationServices();
    }

    @AfterEach
    void tearDown() {
        DatabaseRun.setDB_URL("jdbc:sqlite:my_dummy_database.db");
        new File(TEST_DB_FILE).delete();
    }

    @Test
    @DisplayName("createNotification: trims title/message and returns unread Notification")
    void createNotification_validInput_returnsUnreadNotification() {
        Notification created = notificationServices.createNotification("  Payment Alert  ", "  You received 100 EGP  ");

        assertNotNull(created);
        assertEquals("Payment Alert", created.getTitle());
        assertEquals("You received 100 EGP", created.getMsg());
        assertFalse(created.isSeen());
    }

    @Test
    @DisplayName("createNotification: throws IllegalArgumentException for null or blank title/message")
    void createNotification_invalidInputs_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> notificationServices.createNotification(null, "Body"));
        assertThrows(IllegalArgumentException.class, () -> notificationServices.createNotification("   ", "Body"));
        assertThrows(IllegalArgumentException.class, () -> notificationServices.createNotification("Title", null));
        assertThrows(IllegalArgumentException.class, () -> notificationServices.createNotification("Title", "   "));
    }

    @Test
    @DisplayName("getSummaryAlerts: returns empty list when user has no notifications")
    void getSummaryAlerts_noNotifications_returnsEmptyList() {
        List<String> summaries = notificationServices.getSummaryAlerts(1, 1);
        assertNotNull(summaries);
        assertTrue(summaries.isEmpty());
    }

    @Test
    @DisplayName("getSummaryAlerts: throws IllegalArgumentException when page is less than 1")
    void getSummaryAlerts_invalidPage_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> notificationServices.getSummaryAlerts(1, 0));
        assertThrows(IllegalArgumentException.class, () -> notificationServices.getSummaryAlerts(1, -2));
    }

    @Test
    @DisplayName("getDetails: throws IllegalArgumentException when notification ID does not exist")
    void getDetails_nonExistentId_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> notificationServices.getDetails(999));
    }

    @Test
    @DisplayName("markAsSeen: throws IllegalArgumentException when notification ID does not exist and keeps DB empty")
    void markAsSeen_nonExistentId_throwsIllegalArgumentException() throws SQLException {
        assertThrows(IllegalArgumentException.class, () -> notificationServices.markAsSeen(999));

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM notifications");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertEquals(0, rs.getInt(1));
        }
    }
}
