package com.execute.ziad.pay;
	import java.sql.Connection;
	import java.sql.DriverManager;
	import java.sql.PreparedStatement;
	import java.sql.ResultSet;
	import java.sql.SQLException;
	import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.model.ziad.pay.Notification;
import com.model.ziad.pay.Transaction;
import com.model.ziad.pay.User;
import com.model.ziad.pay.Wallet;

	public class DatabaseRun {

	    // 1. مسار واسم ملف الداتابيز (هيتعمل أوتوماتيك في فولدر المشروع)
	    private static final String DB_URL = "jdbc:sqlite:my_dummy_database.db";

	    // دالة الاتصال بالداتابيز
	    public static Connection getConnection() throws SQLException {
	        return DriverManager.getConnection(DB_URL);
	    }

	    // 2. دالة إنشاء الجداول (بتتنادى مرة واحدة في بداية البرنامج)
	    public static void createTables() {
	        // عدل أسماء الجداول والعواميد هنا براحتك
	        String usersTable = """
	            CREATE TABLE IF NOT EXISTS users (
	                id INTEGER PRIMARY KEY AUTOINCREMENT,
	                user_name TEXT NOT NULL,
	                phone TEXT UNIQUE NOT NULL,
	                passwd TEXT NOT NULL,
	        		);
	        """;

	        String walletsTable = """
	            CREATE TABLE IF NOT EXISTS wallets (
	                id INTEGER PRIMARY KEY AUTOINCREMENT,
	                wallet_name TEXT NOT NULL,
	                user INTEGER,
	                balance REAL DEFAULT 0.0,
	                FOREIGN KEY (user) REFERENCES users(id)
	            );
	        """;
	        String transactionsTable = """
		            CREATE TABLE IF NOT EXISTS transactions (
		                id INTEGER PRIMARY KEY AUTOINCREMENT,
		                amount DOUBLE,
		                type TEXT NOT NULL,
		                from INTEGER NOT NULL,
		                to INTEGER NOT NULL,
		                FOREIGN KEY (from) REFERENCES users(id),
		                FOREIGN KEY (to) REFERENCES users(id)
		            );
		        """;
	        String notificationsTable = """
		            CREATE TABLE IF NOT EXISTS notifications (
		                id INTEGER PRIMARY KEY AUTOINCREMENT,
		                type TEXT NOT NULL,
		                user_id INTEGER,
		                msg TEXT  NOT NULL,
		                seen INTEGER NOT NULL DEFAULT 0 CHECK (seen IN (0, 1))
		                FOREIGN KEY (user_id) REFERENCES users(id)
		            );
		        """;


	        try (Connection conn = getConnection();
	             Statement stmt = conn.createStatement()) {
	            
	            // تفعيل الـ Foreign Keys في SQLite
	            stmt.execute("PRAGMA foreign_keys = ON;");
	            
	            // تنفيذ أوامر إنشاء الجداول
	            stmt.execute(usersTable);
	            stmt.execute(walletsTable);
	            stmt.execute(transactionsTable);
	            stmt.execute(notificationsTable);
	            
	            System.out.println("Tables created successfully!");
	            
	        } catch (SQLException e) {
	            System.err.println("Error creating tables: " + e.getMessage());
	        }
	    }

	    // 3. اسطمبة إضافة بيانات (Insert)
	    public static void insertUser(User user) {
	        String sql = "INSERT INTO users(user_name, phone, passwd) VALUES(?, ?, ?)";

	        try (Connection conn = getConnection();
	             PreparedStatement pstmt = conn.prepareStatement(sql)) {
	            
	            pstmt.setString(1, user.getName());
	            pstmt.setString(2, user.getPhone());
	            pstmt.setString(3, user.getPasswd());
	            pstmt.executeUpdate();
	            
	            System.out.println("User added: ");
	            
	        } catch (SQLException e) {
	            System.err.println("Error inserting user: " + e.getMessage());
	        }
	    }
	    //------------------------------------------
       public static void insertWAllet(Wallet wallet) {
	        String sql = "INSERT INTO wallets(wallet_name, user, balance) VALUES(?, ?, ?)";
    	   try(Connection conn = getConnection();
  	             PreparedStatement pstmt = conn.prepareStatement(sql)){
    		    pstmt.setString(1, wallet.getWalletName());
	            pstmt.setInt(2, wallet.getUser());
	            pstmt.setDouble(3, wallet.getBalance());
	            pstmt.executeUpdate();
	            
	            System.out.println("User added: ");
    		   
    	   }catch(SQLException e) {
	            System.err.println("Error inserting wallet: " + e.getMessage());

  	             }
       }
       //----------------------------------------
       public static void insertTransaction(Transaction transaction) {
    	   String sql = "INSERT INTO transactions(amount, type, from, to) VALUES(?, ?, ?, ?)";
	   try(Connection conn = getConnection();
	             PreparedStatement pstmt = conn.prepareStatement(sql)){
  		        pstmt.setDouble(1, transaction.getAmount());
	            pstmt.setString(2, transaction.getType());
	            pstmt.setInt(3, transaction.getFrom());
	            pstmt.setInt(4, transaction.getTo());
	            pstmt.executeUpdate();
	            
	            System.out.println("transaction added: ");
  		   
  	   }catch(SQLException e) {
	            System.err.println("Error inserting transaction: " + e.getMessage());

	             }
	   }
     //----------------------------------------
       public static void insertNotification(Notification notifacation) {
    	   String sql = "INSERT INTO transactions(type, user_id, msg, seen) VALUES(?, ?, ?, ?)";
	   try(Connection conn = getConnection();
	             PreparedStatement pstmt = conn.prepareStatement(sql)){
  		        pstmt.setString(1, notifacation.getType());
	            pstmt.setInt(2, notifacation.getUser());
	            pstmt.setString(3, notifacation.getMsg());
	            pstmt.setBoolean(4, notifacation.isSeen());
	            pstmt.executeUpdate();
	            
	            System.out.println("transaction added: ");
  		   
  	   }catch(SQLException e) {
	            System.err.println("Error inserting notificaton: " + e.getMessage());

	             }
	   }
       //-----------------------------------
	    public static void getAllUsers() {
	        String sql = "SELECT id, name, phone, passwd FROM users";

	        try (Connection conn = getConnection();
	             Statement stmt = conn.createStatement();
	             ResultSet rs = stmt.executeQuery(sql)) {
	        	System.out.printf("%-5s | %-20s | %-15s | %-15s%n", "id", "name", "phone", "passwd");	            
	            while (rs.next()) {
	                int id = rs.getInt("id");
	                String name = rs.getString("name");
	                String phone = rs.getString("phone");
	                String passwd = rs.getString("passwd");
	                
	                System.out.printf("%-5d | %-20s | %-15s | %-15s%n", id, name, phone, passwd);	            }
	            
	        } catch (SQLException e) {
	            System.err.println("Error reading users: " + e.getMessage());
	        }
	        
	    }
	    public static void getAllWallets() {
	        String sql = "SELECT id, wallet_name, user, balance FROM wallets";

	        try (Connection conn = getConnection();
	             Statement stmt = conn.createStatement();
	             ResultSet rs = stmt.executeQuery(sql)) {

	            System.out.printf("%-5s | %-20s | %-10s | %-12s%n", "id", "wallet_name", "user", "balance");

	            while (rs.next()) {
	                int id = rs.getInt("id");
	                String walletName = rs.getString("wallet_name");
	                int user = rs.getInt("user");
	                double balance = rs.getDouble("balance");

	                System.out.printf("%-5d | %-20s | %-10d | %-12.2f%n", id, walletName, user, balance);
	            }

	        } catch (SQLException e) {
	            System.err.println("Error reading wallets: " + e.getMessage());
	        }
	    }

	    // ----------------------------------------
	    public static void getAllTransactions() {
	        String sql = "SELECT id, amount, type, `from`, `to` FROM transactions";

	        try (Connection conn = getConnection();
	             Statement stmt = conn.createStatement();
	             ResultSet rs = stmt.executeQuery(sql)) {

	            System.out.printf("%-5s | %-12s | %-15s | %-8s | %-8s%n", "id", "amount", "type", "from", "to");

	            while (rs.next()) {
	                int id = rs.getInt("id");
	                double amount = rs.getDouble("amount");
	                String type = rs.getString("type");
	                int from = rs.getInt("from");
	                int to = rs.getInt("to");
                 
                  
	                System.out.printf("%-5d | %-12.2f | %-15s | %-8d | %-8d%n", id, amount, type, from, to);
	            }

	        } catch (SQLException e) {
	            System.err.println("Error reading transactions: " + e.getMessage());
	        }
	    }

	    // ----------------------------------------
	    public static void getAllNotifications() {
	        String sql = "SELECT id, type, user_id, msg, seen FROM notifications";
            
	        try (Connection conn = getConnection();
	             Statement stmt = conn.createStatement();
	             ResultSet rs = stmt.executeQuery(sql)) {

	            System.out.printf("%-5s | %-15s | %-10s | %-30s | %-6s%n", "id", "type", "user_id", "msg", "seen");
	            
	            while (rs.next()) {
	            	Notification notifi = new Notification(rs.getInt("id"),rs.getString("type"),rs.getInt("user_id"),rs.getString("msg"),rs.getBoolean("seen"));
	                System.out.printf(notifi.toString());
	            }

	        } catch (SQLException e) {
	            System.err.println("Error reading notifications: " + e.getMessage());
	        }
	    }
	public static void main(String[] args) {
		// TODO Auto-generated method stub

	}

}
