package com.ziad.pay.executer;
	import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.ziad.pay.DAOs.request.NotificationRequestDAO;
import com.ziad.pay.DAOs.request.TransactionRequestDAO;
import com.ziad.pay.DAOs.request.UserRequestDAO;
import com.ziad.pay.DAOs.request.WalletRequestDAO;
import com.ziad.pay.DAOs.risponse.NotificationRisponseDAO;
import com.ziad.pay.model.Notification;
import com.ziad.pay.model.Transaction;
import com.ziad.pay.model.User;
import com.ziad.pay.model.Wallet;

	public class DatabaseRun {

	    // 1. مسار واسم ملف الداتابيز (هيتعمل أوتوماتيك في فولدر المشروع)
	    private static  String DB_URL = "jdbc:sqlite:my_dummy_database.db";
	    

	    public static void setDB_URL(String dB_URL) {
			DB_URL = dB_URL;
		}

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
	                passwd TEXT NOT NULL
	            );
	        """;;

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
		                sender INTEGER NOT NULL,
		                reciver INTEGER NOT NULL,
		                status TEXT,
		                FOREIGN KEY (sender) REFERENCES users(id),
		                FOREIGN KEY (reciver) REFERENCES users(id)
		            );
		        """;
	        String notificationsTable = """
		            CREATE TABLE IF NOT EXISTS notifications (
		                id INTEGER PRIMARY KEY AUTOINCREMENT,
		                type TEXT NOT NULL,
		                user_id INTEGER,
		                msg TEXT  NOT NULL,
		                title TEXT,
		                seen INTEGER NOT NULL DEFAULT 0 CHECK (seen IN (0, 1)),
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
	    public static void insertUser(UserRequestDAO userDAO) { //name , phone , passwd
	        String sql = "INSERT INTO users(user_name, phone, passwd) VALUES(?, ?, ?)";

	        try (Connection conn = getConnection();
	             PreparedStatement pstmt = conn.prepareStatement(sql)) {
	            
	            pstmt.setString(1, userDAO.getName());
	            pstmt.setString(2, userDAO.getPhone());
	            pstmt.setString(3, userDAO.getPasswd());
	            pstmt.executeUpdate();
	            
	            System.out.println("User added: ");
	            
	        } catch (SQLException e) {
	            System.err.println("Error inserting user: " + e.getMessage());
	        }
	    }
	    //------------------------------------------
       public static void insertWallet(WalletRequestDAO walletDAO) { // name user balance
	        String sql = "INSERT INTO wallets(wallet_name, user, balance) VALUES(?, ?, ?)";
    	   try(Connection conn = getConnection();
  	             PreparedStatement pstmt = conn.prepareStatement(sql)){
    		    pstmt.setString(1, walletDAO.getWalletName());
	            pstmt.setInt(2, walletDAO.getUser());
	            pstmt.setDouble(3, walletDAO.getBalance());
	            pstmt.executeUpdate();
	            
	            System.out.println("wallet added: ");
    		   
    	   }catch(SQLException e) {
	            System.err.println("Error inserting wallet: " + e.getMessage());

  	             }
       }
       //----------------------------------------
       public static void insertTransaction(TransactionRequestDAO transactionDAO) { // amount type sender reciver
    	   String sql = "INSERT INTO transactions(amount, type, sender, reciver, status) VALUES(?, ?, ?, ?, ?)";
	   try(Connection conn = getConnection();
	             PreparedStatement pstmt = conn.prepareStatement(sql)){
  		        pstmt.setDouble(1, transactionDAO.getAmount());
	            pstmt.setString(2, transactionDAO.getType());
	            pstmt.setInt(3, transactionDAO.getSender());
	            pstmt.setInt(4, transactionDAO.getReciver());
	            pstmt.setString(5, "COMPLETED");
	            pstmt.executeUpdate();
	            
	            System.out.println("transaction added: ");
  		   
  	   }catch(SQLException e) {
	            System.err.println("Error inserting transaction: " + e.getMessage());

	             }
	   }
     //----------------------------------------
       public static void insertNotification(NotificationRequestDAO notifacationDAO) { //type,user,msg.seen,title
    	   String sql = "INSERT INTO notifications(type, user_id, msg, seen, title) VALUES(?, ?, ?, ?, ?)";
	   try(Connection conn = getConnection();
	             PreparedStatement pstmt = conn.prepareStatement(sql)){
  		        pstmt.setString(1, notifacationDAO.getType());
	            pstmt.setInt(2, notifacationDAO.getUser());
	            pstmt.setString(3, notifacationDAO.getMsg());
	            pstmt.setBoolean(4, notifacationDAO.isSeen());
	            pstmt.setString(5, notifacationDAO.getTitle());
	            pstmt.executeUpdate();
	            
	            System.out.println("transaction added: ");
  		   
  	   }catch(SQLException e) {
	            System.err.println("Error inserting notificaton: " + e.getMessage());

	             }
	   }
       //-----------------------------------
       public static void getAllUsers() { // id username,phone,passwd 
    	    String sql = "SELECT id, user_name, phone, passwd FROM users";

    	    try (Connection conn = getConnection();
    	         Statement stmt = conn.createStatement();
    	         ResultSet rs = stmt.executeQuery(sql)) {


    	        while (rs.next()) {
    	            User user = new User(
    	                rs.getInt("id"),
    	                rs.getString("user_name"),
    	                rs.getString("phone"),
    	                rs.getString("passwd")
    	            );
    	            System.out.println(user.toString());
    	        }

    	    } catch (SQLException e) {
    	        System.err.println("Error reading users: " + e.getMessage());
    	    }
    	}

    	// ----------------------------------------
    	public static void getAllWallets() { //id , wallet_name , user,balance
    	    String sql = "SELECT id, wallet_name, user, balance FROM wallets";

    	    try (Connection conn = getConnection();
    	         Statement stmt = conn.createStatement();
    	         ResultSet rs = stmt.executeQuery(sql)) {


    	        while (rs.next()) {
    	            Wallet wallet = new Wallet(
    	                rs.getInt("id"),
    	                rs.getString("wallet_name"),
    	                rs.getInt("user"),
    	                rs.getDouble("balance")
    	            );
    	            System.out.println(wallet.toString());
    	        }

    	    } catch (SQLException e) {
    	        System.err.println("Error reading wallets: " + e.getMessage());
    	    }
    	}

    	// ----------------------------------------
    	public static void getAllTransactions() { //id,amount,type,sender,reciver
    	    String sql = "SELECT id, amount, type, sender, reciver FROM transactions";

    	    try (Connection conn = getConnection();
    	         Statement stmt = conn.createStatement();
    	         ResultSet rs = stmt.executeQuery(sql)) {


    	        while (rs.next()) {
    	            Transaction tx = new Transaction(
    	                rs.getInt("id"),
    	                rs.getDouble("amount"),
    	                rs.getString("type"),
    	                rs.getInt("sender"),
    	                rs.getInt("reciver")
    	            );
    	            System.out.println(tx.toString());
    	        }

    	    } catch (SQLException e) {
    	        System.err.println("Error reading transactions: " + e.getMessage());
    	    }
    	}
	    // ----------------------------------------
	    public static void getAllNotifications() { // id,type,user,msg,seen
	        String sql = "SELECT id, type, user_id, msg, seen FROM notifications";
            
	        try (Connection conn = getConnection();
	             Statement stmt = conn.createStatement();
	             ResultSet rs = stmt.executeQuery(sql)) {	            
	            while (rs.next()) {
	            	Notification notifi = new Notification(
	            			rs.getInt("id"),
	            			rs.getString("type"),
	            			rs.getInt("user_id"),
	            			rs.getString("msg"),
	            			rs.getBoolean("seen"));
	                System.out.println(notifi.toString());         
	            }

	        } catch (SQLException e) {
	            System.err.println("Error reading notifications: " + e.getMessage());
	        }
	    }
	    //-----------------------------------------
	 // 1. جلب بيانات مستخدم بالـ id
	    public static User getUserById(int id) {
	        String sql = "SELECT id, user_name, phone, passwd FROM users WHERE id = ?";

	        try (Connection conn = getConnection();
	             PreparedStatement pstmt = conn.prepareStatement(sql)) {

	            pstmt.setInt(1, id);

	            try (ResultSet rs = pstmt.executeQuery()) {
	                if (rs.next()) {
	                    return new User(
	                        rs.getInt("id"),
	                        rs.getString("user_name"),
	                        rs.getString("phone"),
	                        rs.getString("passwd")
	                    );
	                }
	            }

	        } catch (SQLException e) {
	            System.err.println("Error finding user by id (" + id + "): " + e.getMessage());
	        }

	        return null;
	    }

	    // ----------------------------------------
	    // 2. جلب بيانات محفظة بالـ id
	    public static Wallet getWalletById(int id) {
	        String sql = "SELECT id, wallet_name, user, balance FROM wallets WHERE id = ?";

	        try (Connection conn = getConnection();
	             PreparedStatement pstmt = conn.prepareStatement(sql)) {

	            pstmt.setInt(1, id);

	            try (ResultSet rs = pstmt.executeQuery()) {
	                if (rs.next()) {
	                    return new Wallet(
	                        rs.getInt("id"),
	                        rs.getString("wallet_name"),
	                        rs.getInt("user"),
	                        rs.getDouble("balance")
	                    );
	                }
	            }

	        } catch (SQLException e) {
	            System.err.println("Error finding wallet by id (" + id + "): " + e.getMessage());
	        }

	        return null;
	    }

	    // ----------------------------------------
	    // 3. جلب بيانات معاملة مالية بالـ id
	    public static Transaction getTransactionById(int id) {
	        String sql = "SELECT id, amount, type, sender, reciver FROM transactions WHERE id = ?";

	        try (Connection conn = getConnection();
	             PreparedStatement pstmt = conn.prepareStatement(sql)) {

	            pstmt.setInt(1, id);

	            try (ResultSet rs = pstmt.executeQuery()) {
	                if (rs.next()) {
	                    return new Transaction(
	                        rs.getInt("id"),
	                        rs.getDouble("amount"),
	                        rs.getString("type"),
	                        rs.getInt("sender"),
	                        rs.getInt("reciver")
	                    );
	                }
	            }

	        } catch (SQLException e) {
	            System.err.println("Error finding transaction by id (" + id + "): " + e.getMessage());
	        }

	        return null;
	    }

	    // ----------------------------------------
	    public static Notification getNotificationById(int id) {
	        String sql = "SELECT id, type, user_id, msg, seen FROM notifications WHERE id = ?";

	        try (Connection conn = getConnection();
	             PreparedStatement pstmt = conn.prepareStatement(sql)) {

	            pstmt.setInt(1, id);

	            try (ResultSet rs = pstmt.executeQuery()) {
	                if (rs.next()) {
	                    return new Notification(
	                        rs.getInt("id"),
	                        rs.getString("type"),
	                        rs.getInt("user_id"),
	                        rs.getString("msg"),
	                        rs.getBoolean("seen")
	                    );
	                }
	            }

	        } catch (SQLException e) {
	            System.err.println("Error finding notification by id (" + id + "): " + e.getMessage());
	        }

	        return null;
	    }
	    //----------------------------------------------------------


	        // 0 -> id (int), 1 -> username (String), 2 -> phone (String)
	        public static User userfindBy(int fieldIndex, Object value) {
	            if (value == null) {
	                return null;
	            }

	            String column;
	            switch (fieldIndex) {
	                case 0:
	                    column = "id";
	                    break;
	                case 1:
	                    column = "user_name";
	                    break;
	                case 2:
	                    column = "phone";
	                    break;
	                default:
	                    throw new IllegalArgumentException("Unsupported User search index: " + fieldIndex);
	            }

	            String sql = "SELECT id, user_name, phone, passwd FROM users WHERE " + column + " = ?";

	            try (Connection conn = getConnection();
	                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

	                if (fieldIndex == 0) {
	                    pstmt.setInt(1, Integer.parseInt(value.toString().trim()));
	                } else {
	                    pstmt.setString(1, value.toString().trim());
	                }

	                try (ResultSet rs = pstmt.executeQuery()) {
	                    if (rs.next()) {
	                        return new User(
	                            rs.getInt("id"),
	                            rs.getString("user_name"),
	                            rs.getString("phone"),
	                            rs.getString("passwd")
	                        );
	                    }
	                }

	            } catch (SQLException | NumberFormatException e) {
	                System.err.println("Error in UserDAO.findBy (index=" + fieldIndex + "): " + e.getMessage());
	            }

	            return null;
	        }
	    
	    //---------------------------------------------------------- 
	        // 0 -> id (int), 1 -> user_id (int), 2 -> wallet_name (String), 3 -> Balance (double)
	        public static Wallet walletfindBy(int fieldIndex, Object value) {
	            if (value == null) {
	                return null;
	            }

	            String column;
	            switch (fieldIndex) {
	                case 0:
	                    column = "id";
	                    break;
	                case 1:
	                    column = "user";
	                    break;
	                case 2:
	                    column = "wallet_name";
	                    break;
	                case 3:
	                    column = "balance";
	                    break;
	                default:
	                    throw new IllegalArgumentException("Unsupported Wallet search index: " + fieldIndex);
	            }

	            String sql = "SELECT id, wallet_name, user, balance FROM wallets WHERE " + column + " = ?";

	            try (Connection conn = getConnection();
	                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

	                if (fieldIndex == 0 || fieldIndex == 1) {
	                    pstmt.setInt(1, Integer.parseInt(value.toString().trim()));
	                } else {
	                    pstmt.setString(1, value.toString().trim());
	                }

	                try (ResultSet rs = pstmt.executeQuery()) {
	                    if (rs.next()) {
	                        return new Wallet(
	                            rs.getInt("id"),
	                            rs.getString("wallet_name"),
	                            rs.getInt("user"),
	                            rs.getDouble("balance")
	                        );
	                    }
	                }

	            } catch (SQLException | NumberFormatException e) {
	                System.err.println("Error in WalletDAO.findBy (index=" + fieldIndex + "): " + e.getMessage());
	            }

	            return null;
	        }
	    
	    //---------------------------------------------------------------

	            // 0 -> id (int), 1 -> from_wallet_id (int), 2 -> to_wallet_id (int), 3 -> type (String)
	            public static Transaction transactionfindBy(int fieldIndex, Object value) {
	                if (value == null) {
	                    return null;
	                }

	                String column;
	                switch (fieldIndex) {
	                    case 0:
	                        column = "id";
	                        break;
	                    case 1:
	                        column = "sender";
	                        break;
	                    case 2:
	                        column = "reciver";
	                        break;
	                    case 3:
	                        column = "type";
	                        break;
	                    default:
	                        throw new IllegalArgumentException("Unsupported Transaction search index: " + fieldIndex);
	                }

	                String sql = "SELECT id, amount, type, sender, reciver FROM transactions WHERE " + column + " = ?";

	                try (Connection conn = getConnection();
	                     PreparedStatement pstmt = conn.prepareStatement(sql)) {

	                    if (fieldIndex >= 0 && fieldIndex <= 2) {
	                        pstmt.setInt(1, Integer.parseInt(value.toString().trim()));
	                    } else {
	                        pstmt.setString(1, value.toString().trim());
	                    }

	                    try (ResultSet rs = pstmt.executeQuery()) {
	                        if (rs.next()) {
	                            return new Transaction(
	                                rs.getInt("id"),
	                                rs.getDouble("amount"),
	                                rs.getString("type"),
	                                rs.getInt("sender"),
	                                rs.getInt("reciver")
	                            );
	                        }
	                    }

	                } catch (SQLException | NumberFormatException e) {
	                    System.err.println("Error in TransactionDAO.findBy (index=" + fieldIndex + "): " + e.getMessage());
	                }

	                return null;
	            }
	        //-------------------------------------------------

	                // 0 -> id (int), 1 -> user_id (int), 2 -> type (String), 3 -> seen (boolean)
	                public static List<NotificationRisponseDAO> notificatonfindBy(int fieldIndex, Object value) {
	                    List<NotificationRisponseDAO> results = new ArrayList<>();
	                    if (value == null) {
	                        return results;
	                    }

	                    String column;
	                    switch (fieldIndex) {
	                        case 0:
	                            column = "id";
	                            break;
	                        case 1:
	                            column = "user_id";
	                            break;
	                        case 2:
	                            column = "type";
	                            break;
	                        case 3:
	                            column = "seen";
	                            break;
	                        case 4:    
	                            column = "title";
	                            break;
	                        default:
	                            throw new IllegalArgumentException("Unsupported Notification search index: " + fieldIndex);
	                    }

	                    String sql = "SELECT id, type, user_id, message, seen FROM notifications WHERE " + column + " = ?";

	                    try (Connection conn = getConnection();
	                         PreparedStatement pstmt = conn.prepareStatement(sql)) {

	                        if (fieldIndex == 0 || fieldIndex == 1) {
	                            pstmt.setInt(1, Integer.parseInt(value.toString().trim()));
	                        } else if (fieldIndex == 3) {
	                            boolean seenFlag = (value instanceof Boolean)
	                                    ? (Boolean) value
	                                    : Boolean.parseBoolean(value.toString().trim());
	                            pstmt.setBoolean(1, seenFlag);
	                        } else {
	                            pstmt.setString(1, value.toString().trim());
	                        }

	                        try (ResultSet rs = pstmt.executeQuery()) {
	                            while (rs.next()) {
	                                results.add(new NotificationRisponseDAO(
	                                    rs.getInt("id"),
	                                    rs.getString("type"),
	                                    rs.getInt("user_id"),
	                                    rs.getString("message"),
	                                    rs.getString("title"),
	                                    rs.getBoolean("seen")
	                                ));
	                            }
	                        }

	                    } catch (SQLException | NumberFormatException e) {
	                        System.err.println("Error in NotificationDAO.findBy (index=" + fieldIndex + "): " + e.getMessage());
	                    }

	                    return results;
	                }
	                //--------------------------------------------------
	                public static boolean  userupdateBy(int id, int fieldIndex, Object newValue) {
	                    if (newValue == null) {
	                        return false;
	                    }

	                    String column;
	                    switch (fieldIndex) {
	                        case 0:
	                            column = "user_name";
	                            break;
	                        case 1:
	                            column = "phone";
	                            break;
	                        case 2:
	                            column = "passwd";
	                            break;
	                        default:
	                            throw new IllegalArgumentException("Unsupported User update index: " + fieldIndex);
	                    }

	                    String sql = "UPDATE users SET " + column + " = ? WHERE id = ?";

	                    try (Connection conn = getConnection();
	                         PreparedStatement pstmt = conn.prepareStatement(sql)) {

	                        pstmt.setString(1, newValue.toString().trim());
	                        pstmt.setInt(2, id);

	                        return pstmt.executeUpdate() > 0;

	                    } catch (SQLException e) {
	                        System.err.println("Error in UserDAO.updateBy (id=" + id + ", index=" + fieldIndex + "): " + e.getMessage());
	                        return false;
	                    }
	                }
	                //--------------------------------------------------
	                public static boolean walletupdateBy(int id, int fieldIndex, Object newValue) {
	                    if (newValue == null) {
	                        return false;
	                    }

	                    String column;
	                    switch (fieldIndex) {
	                        case 0:
	                            column = "wallet_name";
	                            break;
	                        case 1:
	                            column = "user";
	                            break;
	                        case 2:
	                            column = "balance";
	                            break;
	                        default:
	                            throw new IllegalArgumentException("Unsupported Wallet update index: " + fieldIndex);
	                    }

	                    String sql = "UPDATE wallets SET " + column + " = ? WHERE id = ?";

	                    try (Connection conn = getConnection();
	                         PreparedStatement pstmt = conn.prepareStatement(sql)) {

	                        if (fieldIndex == 1) {
	                            pstmt.setInt(1, Integer.parseInt(newValue.toString().trim()));
	                        } else if (fieldIndex == 2) {
	                            double balance = (newValue instanceof Number)
	                                    ? ((Number) newValue).doubleValue()
	                                    : Double.parseDouble(newValue.toString().trim());
	                            pstmt.setDouble(1, balance);
	                        } else {
	                            pstmt.setString(1, newValue.toString().trim());
	                        }

	                        pstmt.setInt(2, id);
	                        return pstmt.executeUpdate() > 0;

	                    } catch (SQLException | NumberFormatException e) {
	                        System.err.println("Error in WalletDAO.updateBy (id=" + id + ", index=" + fieldIndex + "): " + e.getMessage());
	                        return false;
	                    }
	                }
	                //---------------------------------------------------------------
	                public static boolean transactionUpdateBy(int id, int fieldIndex, Object newValue) {
	                    if (newValue == null) {
	                        return false;
	                    }

	                    String column;
	                    switch (fieldIndex) {
	                        case 0:
	                            column = "amount";
	                            break;
	                        case 1:
	                            column = "type";
	                            break;
	                        case 2:
	                            column = "sender";
	                            break;
	                        case 3:
	                            column = "reciver";
	                            break;
	                        default:
	                            throw new IllegalArgumentException("Unsupported Transaction update index: " + fieldIndex);
	                    }

	                    String sql = "UPDATE transactions SET " + column + " = ? WHERE id = ?";

	                    try (Connection conn = getConnection();
	                         PreparedStatement pstmt = conn.prepareStatement(sql)) {

	                        if (fieldIndex == 0) {
	                            double amount = (newValue instanceof Number)
	                                    ? ((Number) newValue).doubleValue()
	                                    : Double.parseDouble(newValue.toString().trim());
	                            pstmt.setDouble(1, amount);
	                        } else if (fieldIndex == 2 || fieldIndex == 3) {
	                            pstmt.setInt(1, Integer.parseInt(newValue.toString().trim()));
	                        } else {
	                            pstmt.setString(1, newValue.toString().trim());
	                        }

	                        pstmt.setInt(2, id);
	                        return pstmt.executeUpdate() > 0;

	                    } catch (SQLException | NumberFormatException e) {
	                        System.err.println("Error in TransactionDAO.updateBy (id=" + id + ", index=" + fieldIndex + "): " + e.getMessage());
	                        return false;
	                    }
	                }
	                //------------------------------------------------
	                public static boolean notificationUpdateBy(int id, int fieldIndex, Object newValue) {
	                    if (newValue == null) {
	                        return false;
	                    }

	                    String column;
	                    switch (fieldIndex) {
	                        case 0:
	                            column = "title";
	                            break;
	                        case 1:
	                            column = "message";
	                            break;
	                        case 2:
	                            column = "seen";
	                            break;
	                        case 3:
	                            column = "user_id";
	                            break;
	                        case 4:
	                        	column = "type";
	                        	break;
	                        default:
	                            throw new IllegalArgumentException("Unsupported Notification update index: " + fieldIndex);
	                    }

	                    String sql = "UPDATE notifications SET " + column + " = ? WHERE id = ?";

	                    try (Connection conn = getConnection();
	                         PreparedStatement pstmt = conn.prepareStatement(sql)) {

	                        if (fieldIndex == 2) {
	                            boolean seen;
	                            if (newValue instanceof Boolean) {
	                                seen = (Boolean) newValue;
	                            } else if (newValue instanceof Number) {
	                                seen = ((Number) newValue).intValue() != 0;
	                            } else {
	                                String val = newValue.toString().trim().toLowerCase();
	                                if ("true".equals(val) || "1".equals(val)) {
	                                    seen = true;
	                                } else if ("false".equals(val) || "0".equals(val)) {
	                                    seen = false;
	                                } else {
	                                    throw new IllegalArgumentException("Invalid boolean value for seen: " + newValue);
	                                }
	                            }
	                            pstmt.setBoolean(1, seen);
	                        } else if (fieldIndex == 3) {
	                            pstmt.setInt(1, Integer.parseInt(newValue.toString().trim()));
	                        } else {
	                            pstmt.setString(1, newValue.toString().trim());
	                        }

	                        pstmt.setInt(2, id);
	                        return pstmt.executeUpdate() > 0;

	                    } catch (SQLException | IllegalArgumentException e) {
	                        System.err.println("Error in NotificationDAO.updateBy (id=" + id + ", index=" + fieldIndex + "): " + e.getMessage());
	                        return false;
	                    }
	                }
	                //------------------------------------------------
	                public static boolean deleteًUserByUserId(int userId) {
	                    String sql = "DELETE FROM users WHERE id = ?";

	                    try (Connection conn = getConnection();
	                         PreparedStatement pstmt = conn.prepareStatement(sql)) {

	                        pstmt.setInt(1, userId);
	                        return pstmt.executeUpdate() > 0;

	                    } catch (SQLException e) {
	                        System.err.println("Error in UserDAO.deleteByUserId (userId=" + userId + "): " + e.getMessage());
	                        return false;
	                    }
	                }
	                //-------------------------------------------------
	                public static boolean deletewalletByUserId(int userId) {
	                    String sql = "DELETE FROM wallets WHERE user = ?";

	                    try (Connection conn = getConnection();
	                         PreparedStatement pstmt = conn.prepareStatement(sql)) {

	                        pstmt.setInt(1, userId);
	                        return pstmt.executeUpdate() > 0;

	                    } catch (SQLException e) {
	                        System.err.println("Error in WalletDAO.deleteByUserId (userId=" + userId + "): " + e.getMessage());
	                        return false;
	                    }
	                }
	                //-------------------------------------------------
	                public static boolean deletetransactionByUserId(int userId) {
	                    String sql = "DELETE FROM transactions WHERE user_id = ?";

	                    try (Connection conn = getConnection();
	                         PreparedStatement pstmt = conn.prepareStatement(sql)) {

	                        pstmt.setInt(1, userId);
	                        return pstmt.executeUpdate() > 0;

	                    } catch (SQLException e) {
	                        System.err.println("Error in TransactionDAO.deleteByUserId (userId=" + userId + "): " + e.getMessage());
	                        return false;
	                    }
	                }
	                //------------------------------------------------
	                public static boolean deletenotificationByUserId(int userId) {
	                    String sql = "DELETE FROM notifications WHERE user_id = ?";

	                    try (Connection conn = getConnection();
	                         PreparedStatement pstmt = conn.prepareStatement(sql)) {

	                        pstmt.setInt(1, userId);
	                        return pstmt.executeUpdate() > 0;

	                    } catch (SQLException e) {
	                        System.err.println("Error in NotificationDAO.deleteByUserId (userId=" + userId + "): " + e.getMessage());
	                        return false;}
	                    }
	                //----------------------------------------------------
	                    


}
