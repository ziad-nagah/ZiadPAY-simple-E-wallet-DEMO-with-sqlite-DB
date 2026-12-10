package com.ziad.pay.test.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ziad.pay.executer.DatabaseRun;
import com.ziad.pay.model.Transaction;
import com.ziad.pay.model.User;
import com.ziad.pay.model.Wallet;
import com.ziad.pay.services.TransactionServices;

class TransactionServicesTest {

    private static final String TEST_DB_FILE = "test_transactionservice.db";
    private static final String TEST_DB_URL = "jdbc:sqlite:" + TEST_DB_FILE;

    private TransactionServices transactionServices;
    private Wallet senderWallet;
    private Wallet receiverWallet;

    @BeforeEach
    void setUp() {
        new File(TEST_DB_FILE).delete();
        DatabaseRun.setDB_URL(TEST_DB_URL);
        DatabaseRun.createTables();

        DatabaseRun.insertUser(new User("SenderUser", "01010000001", "pass123"));
        DatabaseRun.insertUser(new User("ReceiverUser", "01010000002", "pass123"));
        DatabaseRun.insertWallet(new Wallet("SenderWallet", 1, 500.0));
        DatabaseRun.insertWallet(new Wallet("ReceiverWallet", 2, 100.0));

        senderWallet = DatabaseRun.getWalletById(1);
        receiverWallet = DatabaseRun.getWalletById(2);
        transactionServices = new TransactionServices();
    }

    @AfterEach
    void tearDown() {
        DatabaseRun.setDB_URL("jdbc:sqlite:my_dummy_database.db");
        new File(TEST_DB_FILE).delete();
    }

    @Test
    @DisplayName("send: transfers amount, updates balances, and inserts COMPLETED transaction into SQLite")
    void send_validTransfer_updatesBalancesAndInsertsTransaction() throws SQLException {
        Transaction tx = transactionServices.send(senderWallet, receiverWallet, 150.0);

        assertNotNull(tx);
        assertEquals(350.0, senderWallet.getBalance(), 0.001);
        assertEquals(250.0, receiverWallet.getBalance(), 0.001);
        assertEquals("SEND", tx.getType());
        assertEquals("COMPLETED", tx.getStatus());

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
        assertThrows(IllegalArgumentException.class, () -> transactionServices.send(null, receiverWallet, 50.0));
        assertThrows(IllegalArgumentException.class, () -> transactionServices.send(senderWallet, null, 50.0));
        assertThrows(IllegalArgumentException.class, () -> transactionServices.send(senderWallet, senderWallet, 50.0));
        assertThrows(IllegalArgumentException.class, () -> transactionServices.send(senderWallet, receiverWallet, 0.0));
        assertThrows(IllegalArgumentException.class, () -> transactionServices.send(senderWallet, receiverWallet, -20.0));
    }

    @Test
    @DisplayName("send: throws IllegalStateException when sender wallet has insufficient balance")
    void send_insufficientBalance_throwsIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> transactionServices.send(senderWallet, receiverWallet, 1000.0));
    }

    @Test
    @DisplayName("requestRefund: throws IllegalArgumentException when original transaction is not found")
    void requestRefund_nonExistentTransaction_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> transactionServices.requestRefund(999));
    }

    @Test
    @DisplayName("requestRefund: throws IllegalStateException when transaction status is not COMPLETED")
    void requestRefund_notCompleted_throwsIllegalStateException() {
        Transaction tx = new Transaction(50.0, "SEND", 1, 2);
        tx.setStatus("PENDING");
        DatabaseRun.insertTransaction(tx);

        assertThrows(IllegalStateException.class, () -> transactionServices.requestRefund(1));
    }

    @Test
    @DisplayName("acceptRefund: throws IllegalArgumentException for null wallets or missing transaction")
    void acceptRefund_nullWalletsOrMissingTransaction_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> transactionServices.acceptRefund(1, true, null, receiverWallet));
        assertThrows(IllegalArgumentException.class, () -> transactionServices.acceptRefund(1, true, senderWallet, null));
        assertThrows(IllegalArgumentException.class, () -> transactionServices.acceptRefund(999, true, senderWallet, receiverWallet));
    }

    @Test
    @DisplayName("acceptRefund: throws IllegalStateException when transaction is not in REFUND_REQUESTED state")
    void acceptRefund_notRefundRequested_throwsIllegalStateException() {
        Transaction tx = new Transaction(50.0, "SEND", 1, 2);
        tx.setStatus("COMPLETED");
        DatabaseRun.insertTransaction(tx);

        assertThrows(IllegalStateException.class, () -> transactionServices.acceptRefund(1, true, senderWallet, receiverWallet));
    }
}
