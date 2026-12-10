package com.ziad.pay.test.services;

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

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ziad.pay.executer.DatabaseRun;
import com.ziad.pay.model.User;
import com.ziad.pay.services.UserService;

public class UserServiceTest {

    private static final String TEST_DB_FILE = "test_userservice.db";
    private static final String TEST_DB_URL = "jdbc:sqlite:" + TEST_DB_FILE;

    private UserService userService;

    @BeforeEach
    void setUp() {
        new File(TEST_DB_FILE).delete();
        DatabaseRun.setDB_URL(TEST_DB_URL);
        DatabaseRun.createTables();
        userService = new UserService();
    }

    @AfterEach
    void tearDown() {
        DatabaseRun.setDB_URL("jdbc:sqlite:my_dummy_database.db");
        new File(TEST_DB_FILE).delete();
    }

    @Test
    @DisplayName("signUp: inserts trimmed user into SQLite when input is valid")
    void signUp_validInput_insertsUserIntoDatabase() throws SQLException {
        User created = userService.signUp("  Ziad  ", "  01012345678  ", "secret123");

        assertNotNull(created);
        assertEquals("Ziad", created.getName());
        assertEquals("01012345678", created.getPhone());

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT user_name, phone, passwd FROM users WHERE phone = ?")) {
            ps.setString(1, "01012345678");
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertEquals("Ziad", rs.getString("user_name"));
                assertEquals("01012345678", rs.getString("phone"));
                assertEquals("secret123", rs.getString("passwd"));
            }
        }
    }

    @Test
    @DisplayName("signUp: throws IllegalArgumentException for blank/null fields or short password")
    void signUp_invalidInputs_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> userService.signUp(null, "01012345678", "secret123"));
        assertThrows(IllegalArgumentException.class, () -> userService.signUp("   ", "01012345678", "secret123"));
        assertThrows(IllegalArgumentException.class, () -> userService.signUp("Ziad", "", "secret123"));
        assertThrows(IllegalArgumentException.class, () -> userService.signUp("Ziad", "01012345678", "12345"));
        assertThrows(IllegalArgumentException.class, () -> userService.signUp("Ziad", "01012345678", null));
    }

    @Test
    @DisplayName("signUp: throws IllegalStateException on duplicate username or phone")
    void signUp_duplicateUsernameOrPhone_throwsIllegalStateException() {
        userService.signUp("Ziad", "01012345678", "secret123");

        assertThrows(IllegalStateException.class, () -> userService.signUp("Ziad", "01099999999", "secret123"));
        assertThrows(IllegalStateException.class, () -> userService.signUp("OtherUser", "01012345678", "secret123"));
    }

    @Test
    @DisplayName("login: returns User for valid credentials and null for invalid inputs")
    void login_validAndInvalidCredentials() {
        User seeded = userService.signUp("Alice", "01022223333", "pass1234");
        UserService serviceWithUser = new UserService(seeded);

        User loggedIn = serviceWithUser.login("Alice", "pass1234");
        assertNotNull(loggedIn);
        assertEquals("Alice", loggedIn.getName());

        assertNull(serviceWithUser.login("Alice", "wrongpass"));
        assertNull(serviceWithUser.login("NonExistent", "pass1234"));
        assertNull(serviceWithUser.login("", "pass1234"));
        assertNull(serviceWithUser.login("Alice", null));
    }

    @Test
    @DisplayName("updateAccount: updates DB row for valid user and returns false for invalid inputs/ID")
    void updateAccount_validAndInvalidCases() throws SQLException {
        userService.signUp("Bob", "01033334444", "pass1234");

        assertFalse(userService.updateAccount(1, "", "01055556666"));
        assertFalse(userService.updateAccount(1, "BobNew", null));
        assertFalse(userService.updateAccount(999, "Ghost", "01055556666"));
        assertTrue(userService.updateAccount(1, "BobNew", "01055556666"));

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT user_name, phone FROM users WHERE id = 1");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertEquals("01055556666", rs.getString("phone"));
        }
    }

    @Test
    @DisplayName("deleteAccount: removes user from SQLite and returns false for missing ID")
    void deleteAccount_existingAndNonExistentUser() throws SQLException {
        userService.signUp("ToDelete", "01044445555", "pass1234");

        assertTrue(userService.deleteAccount(1));
        assertFalse(userService.deleteAccount(1));
        assertFalse(userService.deleteAccount(999));

        try (Connection conn = DatabaseRun.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM users");
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertEquals(0, rs.getInt(1));
        }
    }
}
