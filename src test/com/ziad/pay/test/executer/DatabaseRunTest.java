package com.ziad.pay.test.executer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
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

import com.ziad.pay.DAOs.NotificationDAO;
import com.ziad.pay.DAOs.request.NotificationRequestDAO;
import com.ziad.pay.DAOs.request.TransactionRequestDAO;
import com.ziad.pay.DAOs.request.UserRequestDAO;
import com.ziad.pay.DAOs.request.WalletRequestDAO;
import com.ziad.pay.executer.DatabaseRun;
import com.ziad.pay.model.Notification;
import com.ziad.pay.model.Transaction;
import com.ziad.pay.model.User;
import com.ziad.pay.model.Wallet;

public class DatabaseRunTest {

    private static final String TEST_DB_FILE = "test_databaserun.db";
    private static final String TEST_DB_URL = "jdbc:sqlite:" + TEST_DB_FILE;

    @BeforeEach
    void setUp() {
        new File(TEST_DB_FILE).delete();
        DatabaseRun.setDB_URL(TEST_DB_URL);
        DatabaseRun.createTables();
    }

    @AfterEach
    void tearDown() {
        DatabaseRun.setDB_URL("jdbc:sqlite:my_dummy_database.db");
        new File(TEST_DB_FILE).delete();
    }

    //----------user ops--------
    @Test
    @DisplayName("insertUser: inserts UserRequestDAO row and enforces unique phone constraint")
    void insertUser_insertsRowAndEnforcesUniquePhone() throws SQLException {
        DatabaseRun.insertUser(new UserRequestDAO("Ziad", "01000000001", "secret123"));
        DatabaseRun.insertUser(new UserRequestDAO("Duplicate", "01000000001", "other"));

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM users");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertEquals(1, rs.getInt(1));
        }
    }

    @Test
    @DisplayName("getUserById: returns User for existing ID and null for missing ID")
    void getUserById_returnsUserOrNull() {
        DatabaseRun.insertUser(new UserRequestDAO("Alice", "01000000002", "pw"));

        User found = DatabaseRun.getUserById(1);
        assertNotNull(found);
        assertEquals("Alice", found.getName());
        assertEquals("01000000002", found.getPhone());
        assertNull(DatabaseRun.getUserById(999));
    }

    @Test
    @DisplayName("userfindBy: finds by id, user_name, phone and throws on invalid index")
    void userfindBy_supportsIdNamePhoneAndThrowsOnInvalidIndex() {
        DatabaseRun.insertUser(new UserRequestDAO("Bob", "01000000003", "pw"));

        assertNotNull(DatabaseRun.userfindBy(0, 1));
        assertNotNull(DatabaseRun.userfindBy(1, "Bob"));
        assertNotNull(DatabaseRun.userfindBy(2, "01000000003"));
        assertNull(DatabaseRun.userfindBy(1, null));
        assertThrows(IllegalArgumentException.class, () -> DatabaseRun.userfindBy(99, "Bob"));
    }

    @Test
    @DisplayName("userupdateBy: updates user fields and handles missing ID or invalid index")
    void userupdateBy_updatesFieldsAndHandlesEdgeCases() {
        DatabaseRun.insertUser(new UserRequestDAO("Charlie", "01000000004", "oldpw"));

        assertTrue(DatabaseRun.userupdateBy(1, 0, "CharlieUpdated"));
        assertTrue(DatabaseRun.userupdateBy(1, 1, "01000000099"));
        assertTrue(DatabaseRun.userupdateBy(1, 2, "newpw"));
        assertEquals("CharlieUpdated", DatabaseRun.getUserById(1).getName());

        assertFalse(DatabaseRun.userupdateBy(999, 0, "NoOne"));
        assertFalse(DatabaseRun.userupdateBy(1, 0, null));
        assertThrows(IllegalArgumentException.class, () -> DatabaseRun.userupdateBy(1, 99, "x"));
    }

    @Test
    @DisplayName("deleteUserByUserId: removes user row and returns false for missing ID")
    void deleteUserByUserId_deletesRow() {
        DatabaseRun.insertUser(new UserRequestDAO("ToDelete", "01000000005", "pw"));

        assertTrue(DatabaseRun.deleteًUserByUserId(1));
        assertNull(DatabaseRun.getUserById(1));
        assertFalse(DatabaseRun.deleteًUserByUserId(1));
    }

    //----------wallet ops--------
    @Test
    @DisplayName("insertWallet: inserts WalletRequestDAO row into SQLite")
    void insertWallet_insertsRowIntoDatabase() throws SQLException {
        DatabaseRun.insertUser(new UserRequestDAO("Owner", "01000000010", "pw"));
        DatabaseRun.insertWallet(new WalletRequestDAO("MainWallet", 1, 250.50));

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT wallet_name, balance FROM wallets WHERE id = 1");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertEquals("MainWallet", rs.getString("wallet_name"));
            assertEquals(250.50, rs.getDouble("balance"), 0.001);
        }
    }

    @Test
    @DisplayName("getWalletById: returns Wallet for existing ID and null for missing ID")
    void getWalletById_returnsWalletOrNull() {
        DatabaseRun.insertUser(new UserRequestDAO("Owner", "01000000010", "pw"));
        DatabaseRun.insertWallet(new WalletRequestDAO("Savings", 1, 100.0));

        Wallet found = DatabaseRun.getWalletById(1);
        assertNotNull(found);
        assertEquals("Savings", found.getWalletName());
        assertNull(DatabaseRun.getWalletById(999));
    }

    @Test
    @DisplayName("walletfindBy: finds by id, user, wallet_name and throws on invalid index")
    void walletfindBy_supportsIndicesAndThrowsOnInvalidIndex() {
        DatabaseRun.insertUser(new UserRequestDAO("Owner", "01000000010", "pw"));
        DatabaseRun.insertWallet(new WalletRequestDAO("Travel", 1, 500.0));

        assertNotNull(DatabaseRun.walletfindBy(0, 1));
        assertNotNull(DatabaseRun.walletfindBy(1, 1));
        assertNotNull(DatabaseRun.walletfindBy(2, "Travel"));
        assertNull(DatabaseRun.walletfindBy(1, null));
        assertThrows(IllegalArgumentException.class, () -> DatabaseRun.walletfindBy(99, "Travel"));
    }

    @Test
    @DisplayName("walletupdateBy: updates wallet fields and handles invalid numeric/index cases")
    void walletupdateBy_updatesFieldsAndHandlesEdgeCases() {
        DatabaseRun.insertUser(new UserRequestDAO("Owner", "01000000010", "pw"));
        DatabaseRun.insertWallet(new WalletRequestDAO("OldName", 1, 50.0));

        assertTrue(DatabaseRun.walletupdateBy(1, 0, "NewName"));
        assertTrue(DatabaseRun.walletupdateBy(1, 2, 775.25));
        assertEquals("NewName", DatabaseRun.getWalletById(1).getWalletName());
        assertEquals(775.25, DatabaseRun.getWalletById(1).getBalance(), 0.001);

        assertFalse(DatabaseRun.walletupdateBy(999, 0, "Ghost"));
        assertFalse(DatabaseRun.walletupdateBy(1, 2, "not-a-number"));
        assertThrows(IllegalArgumentException.class, () -> DatabaseRun.walletupdateBy(1, 99, "x"));
    }

    @Test
    @DisplayName("deletewalletByUserId: deletes wallet rows for user")
    void deletewalletByUserId_deletesRows() {
        DatabaseRun.insertUser(new UserRequestDAO("Owner", "01000000010", "pw"));
        DatabaseRun.insertWallet(new WalletRequestDAO("Temp", 1, 20.0));

        assertTrue(DatabaseRun.deletewalletByUserId(1));
        assertFalse(DatabaseRun.deletewalletByUserId(1));
    }

    //----------transaction ops--------
    @Test
    @DisplayName("insertTransaction: inserts TransactionRequestDAO with COMPLETED status")
    void insertTransaction_insertsRowWithStatus() throws SQLException {
        DatabaseRun.insertUser(new UserRequestDAO("Sender", "01000000021", "pw1"));
        DatabaseRun.insertUser(new UserRequestDAO("Receiver", "01000000022", "pw2"));

        DatabaseRun.insertTransaction(new TransactionRequestDAO(150.0, "SEND", 1, 2, "COMPLETED"));

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT amount, type, sender, reciver, status FROM transactions WHERE id = 1");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertEquals(150.0, rs.getDouble("amount"), 0.001);
            assertEquals("SEND", rs.getString("type"));
            assertEquals(1, rs.getInt("sender"));
            assertEquals(2, rs.getInt("reciver"));
            assertEquals("COMPLETED", rs.getString("status"));
        }
    }

    @Test
    @DisplayName("getTransactionById: returns Transaction for existing ID and null for missing ID")
    void getTransactionById_returnsTransactionOrNull() {
        DatabaseRun.insertUser(new UserRequestDAO("Sender", "01000000021", "pw1"));
        DatabaseRun.insertUser(new UserRequestDAO("Receiver", "01000000022", "pw2"));
        DatabaseRun.insertTransaction(new TransactionRequestDAO(75.0, "SEND", 1, 2, "COMPLETED"));

        Transaction found = DatabaseRun.getTransactionById(1);
        assertNotNull(found);
        assertEquals(75.0, found.getAmount(), 0.001);
        assertNull(DatabaseRun.getTransactionById(999));
    }

    @Test
    @DisplayName("transactionfindBy: finds by id, sender, reciver, type and throws on invalid index")
    void transactionfindBy_supportsIndicesAndThrowsOnInvalidIndex() {
        DatabaseRun.insertUser(new UserRequestDAO("Sender", "01000000021", "pw1"));
        DatabaseRun.insertUser(new UserRequestDAO("Receiver", "01000000022", "pw2"));
        DatabaseRun.insertTransaction(new TransactionRequestDAO(200.0, "SEND", 1, 2, "COMPLETED"));

        assertNotNull(DatabaseRun.transactionfindBy(0, 1));
        assertNotNull(DatabaseRun.transactionfindBy(1, 1));
        assertNotNull(DatabaseRun.transactionfindBy(2, 2));
        assertNotNull(DatabaseRun.transactionfindBy(3, "SEND"));
        assertNull(DatabaseRun.transactionfindBy(3, null));
        assertThrows(IllegalArgumentException.class, () -> DatabaseRun.transactionfindBy(99, 1));
    }

    @Test
    @DisplayName("transactionUpdateBy: updates transaction fields and handles invalid cases")
    void transactionUpdateBy_updatesFieldsAndHandlesEdgeCases() {
        DatabaseRun.insertUser(new UserRequestDAO("Sender", "01000000021", "pw1"));
        DatabaseRun.insertUser(new UserRequestDAO("Receiver", "01000000022", "pw2"));
        DatabaseRun.insertTransaction(new TransactionRequestDAO(100.0, "SEND", 1, 2, "COMPLETED"));

        assertTrue(DatabaseRun.transactionUpdateBy(1, 0, 300.0));
        assertTrue(DatabaseRun.transactionUpdateBy(1, 1, "REFUND"));
        assertEquals(300.0, DatabaseRun.getTransactionById(1).getAmount(), 0.001);

        assertFalse(DatabaseRun.transactionUpdateBy(999, 0, 10.0));
        assertFalse(DatabaseRun.transactionUpdateBy(1, 0, "invalid"));
        assertThrows(IllegalArgumentException.class, () -> DatabaseRun.transactionUpdateBy(1, 99, "x"));
    }

    //----------notification ops--------
    @Test
    @DisplayName("insertNotification: inserts NotificationRequestDAO with title into SQLite")
    void insertNotification_insertsRowWithTitle() throws SQLException {
        DatabaseRun.insertUser(new UserRequestDAO("Notified", "01000000030", "pw"));
        DatabaseRun.insertNotification(new NotificationRequestDAO("ALERT", 1, "Payment received", "Payment", false));

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT type, user_id, msg, title, seen FROM notifications WHERE id = 1");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertEquals("ALERT", rs.getString("type"));
            assertEquals(1, rs.getInt("user_id"));
            assertEquals("Payment received", rs.getString("msg"));
            assertEquals("Payment", rs.getString("title"));
            assertFalse(rs.getBoolean("seen"));
        }
    }

    @Test
    @DisplayName("getNotificationById: returns Notification for existing ID and null for missing ID")
    void getNotificationById_returnsNotificationOrNull() {
        DatabaseRun.insertUser(new UserRequestDAO("Notified", "01000000030", "pw"));
        DatabaseRun.insertNotification(new NotificationRequestDAO("INFO", 1, "Welcome", "Hello", false));

        Notification found = DatabaseRun.getNotificationById(1);
        assertNotNull(found);
        assertEquals("INFO", found.getType());
        assertEquals("Welcome", found.getMsg());
        assertNull(DatabaseRun.getNotificationById(999));
    }

    @Test
    @DisplayName("notificatonfindBy: returns empty list for null value and throws on invalid index")
    void notificatonfindBy_nullReturnsEmptyListAndInvalidIndexThrows() {
        List<NotificationDAO> empty = DatabaseRun.notificatonfindBy(1, null);
        assertTrue(empty.isEmpty());
        assertThrows(IllegalArgumentException.class, () -> DatabaseRun.notificatonfindBy(99, "ALERT"));
    }

    @Test
    @DisplayName("notificationUpdateBy: updates title, type, seen and handles invalid boolean/index")
    void notificationUpdateBy_updatesFieldsAndHandlesEdgeCases() throws SQLException {
        DatabaseRun.insertUser(new UserRequestDAO("Notified", "01000000030", "pw"));
        DatabaseRun.insertNotification(new NotificationRequestDAO("INFO", 1, "Welcome", "Hello", false));

        assertTrue(DatabaseRun.notificationUpdateBy(1, 0, "UpdatedTitle"));
        assertTrue(DatabaseRun.notificationUpdateBy(1, 2, true));
        assertTrue(DatabaseRun.notificationUpdateBy(1, 4, "SYSTEM"));

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT title, type, seen FROM notifications WHERE id = 1");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertEquals("UpdatedTitle", rs.getString("title"));
            assertEquals("SYSTEM", rs.getString("type"));
            assertTrue(rs.getBoolean("seen"));
        }

        assertFalse(DatabaseRun.notificationUpdateBy(999, 0, "Missing"));
        assertFalse(DatabaseRun.notificationUpdateBy(1, 2, "invalid-bool"));
        assertThrows(IllegalArgumentException.class, () -> DatabaseRun.notificationUpdateBy(1, 99, "x"));
    }

    @Test
    @DisplayName("deletenotificationByUserId: deletes notification rows for user")
    void deletenotificationByUserId_deletesRowsForUser() {
        DatabaseRun.insertUser(new UserRequestDAO("Notified", "01000000030", "pw"));
        DatabaseRun.insertNotification(new NotificationRequestDAO("INFO", 1, "Msg", "Title", false));

        assertTrue(DatabaseRun.deletenotificationByUserId(1));
        assertFalse(DatabaseRun.deletenotificationByUserId(1));
    }
}
