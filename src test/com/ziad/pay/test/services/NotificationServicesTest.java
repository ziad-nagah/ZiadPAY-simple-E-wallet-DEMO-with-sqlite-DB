package com.ziad.pay.test.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ziad.pay.DAOs.NotificationDAO;
import com.ziad.pay.DAOs.NotificationTypeTitleMsgDAO;
import com.ziad.pay.DAOs.UserDAO;
import com.ziad.pay.DAOs.request.UserRequestDAO;
import com.ziad.pay.executer.DatabaseRun;
import com.ziad.pay.mappers.impl.NotificationMapperImpl;
import com.ziad.pay.services.NotificationServices;

class NotificationServicesTest {

    private static final String TEST_DB_FILE = "test_notificationservice.db";
    private static final String TEST_DB_URL = "jdbc:sqlite:" + TEST_DB_FILE;

    private UserDAO userDao;
    private NotificationServices notificationServices;

    @BeforeEach
    void setUp() throws Exception {
        new File(TEST_DB_FILE).delete();
        DatabaseRun.setDB_URL(TEST_DB_URL);
        DatabaseRun.createTables();

        DatabaseRun.insertUser(new UserRequestDAO("NotifiedUser", "01012345678", "pass123"));
        userDao = new UserDAO(1, "NotifiedUser", "01012345678", "pass123");
        notificationServices = new NotificationServices(userDao);

        Field mapperField = NotificationServices.class.getDeclaredField("notificationMapper");
        mapperField.setAccessible(true);
        mapperField.set(notificationServices, new NotificationMapperImpl());
    }

    @AfterEach
    void tearDown() {
        DatabaseRun.setDB_URL("jdbc:sqlite:my_dummy_database.db");
        new File(TEST_DB_FILE).delete();
    }

    @Test
    @DisplayName("createNotification: trims fields, inserts unread notification into SQLite, and returns true")
    void createNotification_validInput_insertsIntoDatabase() throws SQLException {
        NotificationTypeTitleMsgDAO dto = new NotificationTypeTitleMsgDAO("  ALERT  ", "  Payment Alert  ", "  You received 100 EGP  ");
        assertTrue(notificationServices.createNotification(dto));

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT type, user_id, msg, title, seen FROM notifications WHERE id = 1");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertEquals("ALERT", rs.getString("type"));
            assertEquals(1, rs.getInt("user_id"));
            assertEquals("You received 100 EGP", rs.getString("msg"));
            assertEquals("Payment Alert", rs.getString("title"));
            assertFalse(rs.getBoolean("seen"));
        }
    }

    @Test
    @DisplayName("createNotification: throws IllegalArgumentException for blank title or message")
    void createNotification_invalidInputs_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> notificationServices.createNotification(new NotificationTypeTitleMsgDAO("ALERT", null, "Body")));
        assertThrows(IllegalArgumentException.class,
                () -> notificationServices.createNotification(new NotificationTypeTitleMsgDAO("ALERT", "   ", "Body")));
        assertThrows(IllegalArgumentException.class,
                () -> notificationServices.createNotification(new NotificationTypeTitleMsgDAO("ALERT", "Title", null)));
        assertThrows(IllegalArgumentException.class,
                () -> notificationServices.createNotification(new NotificationTypeTitleMsgDAO("ALERT", "Title", "   ")));
    }

    @Test
    @DisplayName("getSummaryAlerts: returns empty list when user has no notifications and throws on invalid page")
    void getSummaryAlerts_emptyAndInvalidPage() {
        List<String> summaries = notificationServices.getSummaryAlerts(1);
        assertNotNull(summaries);
        assertTrue(summaries.isEmpty());

        assertThrows(IllegalArgumentException.class, () -> notificationServices.getSummaryAlerts(0));
        assertThrows(IllegalArgumentException.class, () -> notificationServices.getSummaryAlerts(-2));
    }

    @Test
    @DisplayName("getDetails: returns formatted details and marks notification seen in SQLite")
    void getDetails_existingNotification_returnsDetailsAndMarksSeen() throws SQLException {
        notificationServices.createNotification(new NotificationTypeTitleMsgDAO("INFO", "Welcome", "Hello Ziad"));

        String details = notificationServices.getDetails(new NotificationDAO(1, "INFO", 1, "Hello Ziad", "Welcome", false));
        assertTrue(details.contains("ID: 1"));
        assertTrue(details.contains("Message: Hello Ziad"));

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT seen FROM notifications WHERE id = 1");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertTrue(rs.getBoolean("seen"));
        }
    }

    @Test
    @DisplayName("markAsSeen: marks unseen notification seen in SQLite and returns false when already seen")
    void markAsSeen_togglesSeenStateInDatabase() throws SQLException {
        notificationServices.createNotification(new NotificationTypeTitleMsgDAO("INFO", "Welcome", "Hello Ziad"));

        assertTrue(notificationServices.markAsSeen(1));
        assertFalse(notificationServices.markAsSeen(1));

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT seen FROM notifications WHERE id = 1");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertTrue(rs.getBoolean("seen"));
        }
    }
}
