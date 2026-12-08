package com.ziad.pay.test.executer ;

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
import org.junit.jupiter.api.Test;

import com.ziad.pay.executer.DatabaseRun;
import com.ziad.pay.model.Notification;
import com.ziad.pay.model.Transaction;
import com.ziad.pay.model.User;
import com.ziad.pay.model.Wallet;

public class DatabaseRunTest {

    private static final String TEST_DB_FILE = "test_db.sqlite";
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
    void insertUser_insertsRowAndEnforcesUniquePhone() throws SQLException {
        DatabaseRun.insertUser(new User("Ziad", "01000000001", "secret123"));
        DatabaseRun.insertUser(new User("Duplicate", "01000000001", "other"));

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM users");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertEquals(1, rs.getInt(1));
        }
    }

    @Test
    void getAllUsers_readsExistingUsers() {
        DatabaseRun.insertUser(new User("Ziad", "01000000001", "secret123"));
        DatabaseRun.getAllUsers();
        assertNotNull(DatabaseRun.getUserById(1));
    }

    @Test
    void getUserById_returnsUserOrNull() {
        DatabaseRun.insertUser(new User("Alice", "01000000002", "pw"));

        User found = DatabaseRun.getUserById(1);
        assertNotNull(found);
        assertEquals("Alice", found.getName());
        assertEquals("01000000002", found.getPhone());
        assertNull(DatabaseRun.getUserById(999));
    }

    @Test
    void userfindBy_supportsIdNamePhoneAndThrowsOnInvalidIndex() {
        DatabaseRun.insertUser(new User("Bob", "01000000003", "pw"));

        assertNotNull(DatabaseRun.userfindBy(0, 1));
        assertNotNull(DatabaseRun.userfindBy(1, "Bob"));
        assertNotNull(DatabaseRun.userfindBy(2, "01000000003"));
        assertNull(DatabaseRun.userfindBy(1, null));
        assertThrows(IllegalArgumentException.class, () -> DatabaseRun.userfindBy(99, "Bob"));
    }

    @Test
    void userUpdateBy_updatesFieldsAndHandlesEdgeCases() {
        DatabaseRun.insertUser(new User("Charlie", "01000000004", "oldpw"));

        assertTrue(DatabaseRun.userupdateBy(1, 0, "CharlieUpdated"));
        assertTrue(DatabaseRun.userupdateBy(1, 1, "01000000099"));
        assertTrue(DatabaseRun.userupdateBy(1, 2, "newpw"));
        assertEquals("CharlieUpdated", DatabaseRun.getUserById(1).getName());

        assertFalse(DatabaseRun.userupdateBy(999, 0, "NoOne"));
        assertFalse(DatabaseRun.userupdateBy(1, 0, null));
        assertThrows(IllegalArgumentException.class, () -> DatabaseRun.userupdateBy(1, 99, "x"));
    }

    @Test
    void deleteUserByUserId_deletesRow() {
        DatabaseRun.insertUser(new User("ToDelete", "01000000005", "pw"));

        assertTrue(DatabaseRun.deleteًUserByUserId(1));
        assertNull(DatabaseRun.getUserById(1));
        assertFalse(DatabaseRun.deleteًUserByUserId(1));
    }

    //----------wallet ops--------
    @Test
    void insertWallet_insertsRowIntoDatabase() throws SQLException {
        DatabaseRun.insertUser(new User("Owner", "01000000010", "pw"));
        DatabaseRun.insertWallet(new Wallet("MainWallet", 1, 250.50));

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT wallet_name, balance FROM wallets WHERE id = 1");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertEquals("MainWallet", rs.getString("wallet_name"));
            assertEquals(250.50, rs.getDouble("balance"), 0.001);
        }
    }

    @Test
    void getAllWallets_readsExistingWallets() {
        DatabaseRun.insertUser(new User("Owner", "01000000010", "pw"));
        DatabaseRun.insertWallet(new Wallet("MainWallet", 1, 100.0));
        DatabaseRun.getAllWallets();
        assertNotNull(DatabaseRun.getWalletById(1));
    }

    @Test
    void getWalletById_returnsWalletOrNull() {
        DatabaseRun.insertUser(new User("Owner", "01000000010", "pw"));
        DatabaseRun.insertWallet(new Wallet("Savings", 1, 100.0));

        Wallet found = DatabaseRun.getWalletById(1);
        assertNotNull(found);
        assertEquals("Savings", found.getWalletName());
        assertNull(DatabaseRun.getWalletById(999));
    }

    @Test
    void walletfindBy_supportsIndicesAndThrowsOnInvalidIndex() {
        DatabaseRun.insertUser(new User("Owner", "01000000010", "pw"));
        DatabaseRun.insertWallet(new Wallet("Travel", 1, 500.0));

        assertNotNull(DatabaseRun.walletfindBy(0, 1));
        assertNotNull(DatabaseRun.walletfindBy(1, "Travel"));
        assertNotNull(DatabaseRun.walletfindBy(2, 1));
        assertNull(DatabaseRun.walletfindBy(1, null));
        assertThrows(IllegalArgumentException.class, () -> DatabaseRun.walletfindBy(99, "Travel"));
    }

    @Test
    void walletupdateBy_updatesFieldsAndHandlesEdgeCases() {
        DatabaseRun.insertUser(new User("Owner", "01000000010", "pw"));
        DatabaseRun.insertWallet(new Wallet("OldName", 1, 50.0));

        assertTrue(DatabaseRun.walletupdateBy(1, 0, "NewName"));
        assertTrue(DatabaseRun.walletupdateBy(1, 2, 775.25));
        assertEquals("NewName", DatabaseRun.getWalletById(1).getWalletName());
        assertEquals(775.25, DatabaseRun.getWalletById(1).getBalance(), 0.001);

        assertFalse(DatabaseRun.walletupdateBy(999, 0, "Ghost"));
        assertFalse(DatabaseRun.walletupdateBy(1, 2, "not-a-number"));
        assertThrows(IllegalArgumentException.class, () -> DatabaseRun.walletupdateBy(1, 99, "x"));
    }

    //----------transaction ops--------
    @Test
    void insertTransaction_insertsRowWithStatus() throws SQLException {
        DatabaseRun.insertUser(new User("Sender", "01000000021", "pw1"));
        DatabaseRun.insertUser(new User("Receiver", "01000000022", "pw2"));

        Transaction tx = new Transaction(150.0, "SEND", 1, 2);
        tx.setStatus("COMPLETED");
        DatabaseRun.insertTransaction(tx);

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
    void getAllTransactions_readsExistingTransactions() {
        DatabaseRun.insertUser(new User("Sender", "01000000021", "pw1"));
        DatabaseRun.insertUser(new User("Receiver", "01000000022", "pw2"));
        Transaction tx = new Transaction(50.0, "SEND", 1, 2);
        tx.setStatus("COMPLETED");
        DatabaseRun.insertTransaction(tx);

        DatabaseRun.getAllTransactions();
        assertNotNull(DatabaseRun.getTransactionById(1));
    }

    @Test
    void getTransactionById_returnsTransactionOrNull() {
        DatabaseRun.insertUser(new User("Sender", "01000000021", "pw1"));
        DatabaseRun.insertUser(new User("Receiver", "01000000022", "pw2"));
        Transaction tx = new Transaction(75.0, "SEND", 1, 2);
        tx.setStatus("COMPLETED");
        DatabaseRun.insertTransaction(tx);

        Transaction found = DatabaseRun.getTransactionById(1);
        assertNotNull(found);
        assertEquals(75.0, found.getAmount(), 0.001);
        assertNull(DatabaseRun.getTransactionById(999));
    }

    @Test
    void transactionfindBy_supportsIndicesAndThrowsOnInvalidIndex() {
        DatabaseRun.insertUser(new User("Sender", "01000000021", "pw1"));
        DatabaseRun.insertUser(new User("Receiver", "01000000022", "pw2"));
        Transaction tx = new Transaction(200.0, "SEND", 1, 2);
        tx.setStatus("COMPLETED");
        DatabaseRun.insertTransaction(tx);

        assertNotNull(DatabaseRun.transactionfindBy(0, 1));
        assertNotNull(DatabaseRun.transactionfindBy(1, 1));
        assertNotNull(DatabaseRun.transactionfindBy(2, 2));
        assertNotNull(DatabaseRun.transactionfindBy(3, "SEND"));
        assertNull(DatabaseRun.transactionfindBy(3, null));
        assertThrows(IllegalArgumentException.class, () -> DatabaseRun.transactionfindBy(99, 1));
    }

    @Test
    void transactionUpdateBy_updatesFieldsAndHandlesEdgeCases() {
        DatabaseRun.insertUser(new User("Sender", "01000000021", "pw1"));
        DatabaseRun.insertUser(new User("Receiver", "01000000022", "pw2"));
        Transaction tx = new Transaction(100.0, "SEND", 1, 2);
        tx.setStatus("COMPLETED");
        DatabaseRun.insertTransaction(tx);

        assertTrue(DatabaseRun.transactionUpdateBy(1, 0, 300.0));
        assertTrue(DatabaseRun.transactionUpdateBy(1, 1, "REFUND"));
        assertEquals(300.0, DatabaseRun.getTransactionById(1).getAmount(), 0.001);

        assertFalse(DatabaseRun.transactionUpdateBy(999, 0, 10.0));
        assertFalse(DatabaseRun.transactionUpdateBy(1, 1, "invalid"));
        assertThrows(IllegalArgumentException.class, () -> DatabaseRun.transactionUpdateBy(1, 99, "x"));
    }

    //----------notification ops--------
    @Test
    void insertNotification_insertsRowWithTitle() throws SQLException {
        DatabaseRun.insertUser(new User("Notified", "01000000030", "pw"));

        Notification notification = new Notification("ALERT", 1, "you recived money","Payment received", false);
        notification.setTitle("Payment");
        DatabaseRun.insertNotification(notification);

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
    void notificatonfindBy_nullReturnsEmptyListAndInvalidIndexThrows() {
        List<Notification> empty = DatabaseRun.notificatonfindBy(1, null);
        assertTrue(empty.isEmpty());
        assertThrows(IllegalArgumentException.class, () -> DatabaseRun.notificatonfindBy(99, "ALERT"));
    }

    @Test
    void notificationUpdateBy_updatesFieldsAndHandlesEdgeCases() throws SQLException {
        DatabaseRun.insertUser(new User("Notified", "01000000030", "pw"));
        Notification notification = new Notification("INFO", 1, "w3elcome","Welcome", false);
        notification.setTitle("Hello");
        DatabaseRun.insertNotification(notification);

        assertTrue(DatabaseRun.notificationUpdateBy(1, 0, "SYSTEM"));
        assertTrue(DatabaseRun.notificationUpdateBy(1, 2, true));

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT type, seen FROM notifications WHERE id = 1");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertEquals("SYSTEM", rs.getString("type"));
            assertTrue(rs.getBoolean("seen"));
        }

        assertFalse(DatabaseRun.notificationUpdateBy(999, 0, "SYSTEM"));
        assertFalse(DatabaseRun.notificationUpdateBy(1, 2, "invalid-bool"));
        assertThrows(IllegalArgumentException.class, () -> DatabaseRun.notificationUpdateBy(1, 99, "x"));
    }

    @Test
    void deletenotificationByUserId_deletesRowsForUser() throws SQLException {
        DatabaseRun.insertUser(new User("Notified", "01000000030", "pw"));
        Notification notification = new Notification("INFO", 1, "Msg","title", false);
        notification.setTitle("Title");
        DatabaseRun.insertNotification(notification);

        assertTrue(DatabaseRun.deletenotificationByUserId(1));
        assertFalse(DatabaseRun.deletenotificationByUserId(1));
    }
}
