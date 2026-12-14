package com.ziad.pay.test.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

import com.ziad.pay.DAOs.request.UserRequestDAO;
import com.ziad.pay.DAOs.request.WalletRequestDAO;
import com.ziad.pay.executer.DatabaseRun;
import com.ziad.pay.mappers.impl.UserMapperImpl;
import com.ziad.pay.mappers.impl.WalletMapperImpl;
import com.ziad.pay.services.WalletServices;

class WalletServicesTest {

    private static final String TEST_DB_FILE = "test_walletservice.db";
    private static final String TEST_DB_URL = "jdbc:sqlite:" + TEST_DB_FILE;

    private UserRequestDAO userRequest;
    private WalletRequestDAO walletRequest;

    @BeforeEach
    void setUp() {
        new File(TEST_DB_FILE).delete();
        DatabaseRun.setDB_URL(TEST_DB_URL);
        DatabaseRun.createTables();

        userRequest = new UserRequestDAO("WalletOwner", "01011112222", "pass123");
        DatabaseRun.insertUser(userRequest);
        walletRequest = new WalletRequestDAO("MainWallet", 1, 200.0);
    }

    @AfterEach
    void tearDown() {
        DatabaseRun.setDB_URL("jdbc:sqlite:my_dummy_database.db");
        new File(TEST_DB_FILE).delete();
    }

    private WalletServices createServiceWithMappers(UserRequestDAO user, WalletRequestDAO wallet) throws Exception {
        WalletServices services = new WalletServices(user, wallet);
        Field userMapperField = WalletServices.class.getDeclaredField("userMapper");
        userMapperField.setAccessible(true);
        userMapperField.set(services, new UserMapperImpl());

        Field walletMapperField = WalletServices.class.getDeclaredField("walletMapper");
        walletMapperField.setAccessible(true);
        walletMapperField.set(services, new WalletMapperImpl());
        return services;
    }

    @Test
    @DisplayName("createWallet: inserts wallet row into SQLite and returns true")
    void createWallet_validInput_insertsIntoDatabase() throws SQLException {
        WalletServices services = new WalletServices(userRequest, walletRequest);
        assertTrue(services.createWallet());

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT wallet_name, user, balance FROM wallets WHERE user = 1");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertEquals("MainWallet", rs.getString("wallet_name"));
            assertEquals(1, rs.getInt("user"));
            assertEquals(200.0, rs.getDouble("balance"), 0.001);
        }
    }

    @Test
    @DisplayName("createWallet: throws IllegalStateException when user is null and IllegalArgumentException for blank name")
    void createWallet_invalidStateOrName_throwsException() {
        WalletServices noUser = new WalletServices(null, walletRequest);
        assertThrows(IllegalStateException.class, noUser::createWallet);

        WalletServices blankName = new WalletServices(userRequest, new WalletRequestDAO("   ", 1, 100.0));
        assertThrows(IllegalArgumentException.class, blankName::createWallet);
    }

    @Test
    @DisplayName("connectToUser: throws IllegalArgumentException when user or wallet is null")
    void connectToUser_nullUserOrWallet_throwsIllegalArgumentException() throws Exception {
        WalletServices noUser = createServiceWithMappers(null, walletRequest);
        assertThrows(IllegalArgumentException.class, noUser::connectToUser);

        WalletServices noWallet = createServiceWithMappers(userRequest, null);
        assertThrows(IllegalArgumentException.class, noWallet::connectToUser);
    }

    @Test
    @DisplayName("deposit: throws IllegalStateException for null wallet and IllegalArgumentException for non-positive amount")
    void deposit_invalidStateOrAmount_throwsException() {
        WalletServices noWallet = new WalletServices(userRequest, null);
        assertThrows(IllegalStateException.class, () -> noWallet.deposit(50.0));

        WalletServices services = new WalletServices(userRequest, walletRequest);
        assertThrows(IllegalArgumentException.class, () -> services.deposit(0.0));
        assertThrows(IllegalArgumentException.class, () -> services.deposit(-25.0));
    }

    @Test
    @DisplayName("withdraw: throws exceptions for null wallet, non-positive amount, or insufficient balance")
    void withdraw_invalidStateOrAmount_throwsException() {
        WalletServices noWallet = new WalletServices(userRequest, null);
        assertThrows(IllegalStateException.class, () -> noWallet.withdraw(50.0));

        WalletServices services = new WalletServices(userRequest, walletRequest);
        assertThrows(IllegalArgumentException.class, () -> services.withdraw(0.0));
        assertThrows(IllegalArgumentException.class, () -> services.withdraw(-10.0));
        assertThrows(IllegalStateException.class, () -> services.withdraw(500.0));
    }
}
