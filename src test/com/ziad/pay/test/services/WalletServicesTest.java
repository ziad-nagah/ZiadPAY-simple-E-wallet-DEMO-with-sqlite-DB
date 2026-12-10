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
import com.ziad.pay.model.User;
import com.ziad.pay.model.Wallet;
import com.ziad.pay.services.WalletServices;

class WalletServicesTest {

    private static final String TEST_DB_FILE = "test_walletservice.db";
    private static final String TEST_DB_URL = "jdbc:sqlite:" + TEST_DB_FILE;

    private User user;
    private Wallet wallet;

    @BeforeEach
    void setUp() {
        new File(TEST_DB_FILE).delete();
        DatabaseRun.setDB_URL(TEST_DB_URL);
        DatabaseRun.createTables();

        DatabaseRun.insertUser(new User("WalletOwner", "01011112222", "pass123"));
        user = DatabaseRun.getUserById(1);
        wallet = new Wallet("Default", user.getId(), 0.0);
        wallet.setId(1);
    }

    @AfterEach
    void tearDown() {
        DatabaseRun.setDB_URL("jdbc:sqlite:my_dummy_database.db");
        new File(TEST_DB_FILE).delete();
    }

    @Test
    @DisplayName("createWallet: inserts wallet into SQLite when user and inputs are valid")
    void createWallet_validInput_insertsIntoDatabase() throws SQLException {
        WalletServices services = new WalletServices(user, wallet);
        Wallet created = services.createWallet("MainWallet", 250.75);

        assertNotNull(created);
        assertEquals("MainWallet", created.getWalletName());
        assertEquals(250.75, created.getBalance(), 0.001);

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT wallet_name, user, balance FROM wallets WHERE user = ?")) {
            ps.setInt(1, user.getId());
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertEquals("MainWallet", rs.getString("wallet_name"));
                assertEquals(user.getId(), rs.getInt("user"));
                assertEquals(250.75, rs.getDouble("balance"), 0.001);
            }
        }
    }

    @Test
    @DisplayName("createWallet: throws IllegalStateException when user is null and IllegalArgumentException for invalid inputs")
    void createWallet_invalidStateOrInputs_throwsException() {
        WalletServices noUserServices = new WalletServices(null, wallet);
        assertThrows(IllegalStateException.class, () -> noUserServices.createWallet("Main", 100.0));

        WalletServices services = new WalletServices(user, wallet);
        assertThrows(IllegalArgumentException.class, () -> services.createWallet(null, 100.0));
        assertThrows(IllegalArgumentException.class, () -> services.createWallet("   ", 100.0));
        assertThrows(IllegalArgumentException.class, () -> services.createWallet("Main", -10.0));
    }

    @Test
    @DisplayName("connectToUser: throws IllegalArgumentException when user or wallet is null")
    void connectToUser_nullUserOrWallet_throwsIllegalArgumentException() {
        WalletServices noUser = new WalletServices(null, wallet);
        assertThrows(IllegalArgumentException.class, () -> noUser.connectToUser(wallet));

        WalletServices withUser = new WalletServices(user, wallet);
        assertThrows(IllegalArgumentException.class, () -> withUser.connectToUser(null));
    }

    @Test
    @DisplayName("deposit: increases wallet balance for positive amount")
    void deposit_positiveAmount_updatesBalance() {
        wallet.setBalance(100.0);
        WalletServices services = new WalletServices(user, wallet);

        services.deposit(50.5);
        assertEquals(150.5, wallet.getBalance(), 0.001);
    }

    @Test
    @DisplayName("deposit: throws IllegalStateException when wallet is null and IllegalArgumentException for non-positive amount")
    void deposit_invalidStateOrAmount_throwsException() {
        WalletServices noWallet = new WalletServices(user, null);
        assertThrows(IllegalStateException.class, () -> noWallet.deposit(50.0));

        WalletServices services = new WalletServices(user, wallet);
        assertThrows(IllegalArgumentException.class, () -> services.deposit(0.0));
        assertThrows(IllegalArgumentException.class, () -> services.deposit(-25.0));
    }

    @Test
    @DisplayName("withdraw: decreases wallet balance when sufficient funds exist")
    void withdraw_sufficientBalance_updatesBalance() {
        wallet.setBalance(200.0);
        WalletServices services = new WalletServices(user, wallet);

        services.withdraw(75.0);
        assertEquals(125.0, wallet.getBalance(), 0.001);
    }

    @Test
    @DisplayName("withdraw: throws exceptions for null wallet, non-positive amount, or insufficient balance")
    void withdraw_invalidStateOrAmount_throwsException() {
        WalletServices noWallet = new WalletServices(user, null);
        assertThrows(IllegalStateException.class, () -> noWallet.withdraw(50.0));

        wallet.setBalance(50.0);
        WalletServices services = new WalletServices(user, wallet);
        assertThrows(IllegalArgumentException.class, () -> services.withdraw(0.0));
        assertThrows(IllegalArgumentException.class, () -> services.withdraw(-10.0));
        assertThrows(IllegalStateException.class, () -> services.withdraw(100.0));
    }
}
