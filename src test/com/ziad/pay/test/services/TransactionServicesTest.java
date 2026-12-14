package com.ziad.pay.test.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ziad.pay.DAOs.TransactionDAO;
import com.ziad.pay.DAOs.WalletDAO;
import com.ziad.pay.DAOs.request.TransactionRequestDAO;
import com.ziad.pay.DAOs.request.UserRequestDAO;
import com.ziad.pay.DAOs.request.WalletRequestDAO;
import com.ziad.pay.executer.DatabaseRun;
import com.ziad.pay.mappers.impl.TransactionMapperImpl;
import com.ziad.pay.services.TransactionServices;

class TransactionServicesTest {

    private static final String TEST_DB_FILE = "test_transactionservice.db";
    private static final String TEST_DB_URL = "jdbc:sqlite:" + TEST_DB_FILE;

    private WalletDAO fromWallet;
    private WalletDAO toWallet;
    private TransactionServices transactionServices;

    @BeforeEach
    void setUp() throws Exception {
        new File(TEST_DB_FILE).delete();
        DatabaseRun.setDB_URL(TEST_DB_URL);
        DatabaseRun.createTables();

        DatabaseRun.insertUser(new UserRequestDAO("SenderUser", "01010000001", "pass123"));
        DatabaseRun.insertUser(new UserRequestDAO("ReceiverUser", "01010000002", "pass123"));
        DatabaseRun.insertWallet(new WalletRequestDAO("SenderWallet", 1, 500.0));
        DatabaseRun.insertWallet(new WalletRequestDAO("ReceiverWallet", 2, 100.0));

        fromWallet = new WalletDAO(1, "SenderWallet", 1, 500.0);
        toWallet = new WalletDAO(2, "ReceiverWallet", 2, 100.0);
        transactionServices = new TransactionServices(fromWallet, toWallet);

        Field mapperField = TransactionServices.class.getDeclaredField("transactionMapper");
        mapperField.setAccessible(true);
        mapperField.set(transactionServices, new TransactionMapperImpl());
    }

    @AfterEach
    void tearDown() {
        DatabaseRun.setDB_URL("jdbc:sqlite:my_dummy_database.db");
        new File(TEST_DB_FILE).delete();
    }

    @Test
    @DisplayName("send: transfers amount, updates balances, and inserts COMPLETED transaction into SQLite")
    void send_validTransfer_updatesBalancesAndInsertsTransaction() throws SQLException {
        assertTrue(transactionServices.send(150.0));
        assertEquals(350.0, fromWallet.getBalance(), 0.001);
        assertEquals(250.0, toWallet.getBalance(), 0.001);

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
    @DisplayName("send: throws IllegalArgumentException for null wallets, same wallet, or non-positive amount")
    void send_invalidArguments_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new TransactionServices(null, toWallet).send(50.0));
        assertThrows(IllegalArgumentException.class, () -> new TransactionServices(fromWallet, null).send(50.0));
        assertThrows(IllegalArgumentException.class, () -> new TransactionServices(fromWallet, fromWallet).send(50.0));
        assertThrows(IllegalArgumentException.class, () -> transactionServices.send(0.0));
        assertThrows(IllegalArgumentException.class, () -> transactionServices.send(-20.0));
    }

    @Test
    @DisplayName("send: throws IllegalStateException when sender wallet has insufficient balance")
    void send_insufficientBalance_throwsIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> transactionServices.send(1000.0));
    }

    @Test
    @DisplayName("requestRefund: throws IllegalStateException when DB transaction status is not COMPLETED")
    void requestRefund_notCompleted_throwsIllegalStateException() {
        DatabaseRun.insertTransaction(new TransactionRequestDAO(50.0, "SEND", 1, 2, "COMPLETED"));
        TransactionDAO original = new TransactionDAO(1, 50.0, "SEND", 1, 2, "COMPLETED");

        assertThrows(IllegalStateException.class, () -> transactionServices.requestRefund(original));
    }

    @Test
    @DisplayName("acceptRefund: throws IllegalArgumentException when wallets are null")
    void acceptRefund_nullWallets_throwsIllegalArgumentException() {
        TransactionDAO txDao = new TransactionDAO(1, 50.0, "SEND", 1, 2, "REFUND_REQUESTED");
        assertThrows(IllegalArgumentException.class, () -> new TransactionServices(null, toWallet).acceptRefund(true, txDao));
        assertThrows(IllegalArgumentException.class, () -> new TransactionServices(fromWallet, null).acceptRefund(true, txDao));
    }

    @Test
    @DisplayName("acceptRefund: choice=false records REFUSED transaction and returns false")
    void acceptRefund_refused_returnsFalseAndInsertsTransaction() throws SQLException {
        DatabaseRun.insertTransaction(new TransactionRequestDAO(50.0, "SEND", 1, 2, "COMPLETED"));
        TransactionDAO txDao = new TransactionDAO(1, 50.0, "SEND", 1, 2, "REFUND_REQUESTED");

        assertFalse(transactionServices.acceptRefund(false, txDao));

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM transactions");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertEquals(2, rs.getInt(1));
        }
    }

    @Test
    @DisplayName("acceptRefund: choice=true throws IllegalStateException when DB transaction is not REFUND_REQUESTED")
    void acceptRefund_notRefundRequested_throwsIllegalStateException() {
        DatabaseRun.insertTransaction(new TransactionRequestDAO(50.0, "SEND", 1, 2, "COMPLETED"));
        TransactionDAO txDao = new TransactionDAO(1, 50.0, "SEND", 1, 2, "COMPLETED");

        assertThrows(IllegalStateException.class, () -> transactionServices.acceptRefund(true, txDao));
    }
}
