import java.sql.*;
import java.util.*;
import java.io.FileWriter;
import java.io.IOException;

public class FinanceTracker {
    private static final String URL ="jdbc:mysql://localhost:3306/finance_tracker?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private static final String USER = "root"; // MySQL username
    private static final String PASSWORD = "mysql"; // MySQL password

    public static void main(String[] args) {
        try {
    Class.forName("com.mysql.cj.jdbc.Driver");
} catch (ClassNotFoundException e) {
    System.out.println("MySQL JDBC Driver not found!");
    e.printStackTrace();
    return;
}

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== Personal Finance Tracker ===");
            System.out.println("1. Add Transaction");
            System.out.println("2. View All Transactions");
            System.out.println("3. View Balance");
            System.out.println("4. Filter by Date");
            System.out.println("5. Filter by Category");
            System.out.println("6. Export to CSV");
            System.out.println("7. Exit");
            System.out.print("Choose an option: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> addTransaction(sc);
                case 2 -> viewTransactions();
                case 3 -> viewBalance();
                case 4 -> filterByDate(sc);
                case 5 -> filterByCategory(sc);
                case 6 -> exportToCSV();
                case 7 -> {
                    System.out.println("Exiting...");
                    sc.close();
                    return;
                }
                default -> System.out.println("Invalid option!");
            }
        }
    }

    private static void addTransaction(Scanner sc) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.print("Enter date (YYYY-MM-DD): ");
            String date = sc.nextLine();
            System.out.print("Enter type (Income/Expense): ");
            String type = sc.nextLine();
            System.out.print("Enter category: ");
            String category = sc.nextLine();
            System.out.print("Enter description: ");
            String description = sc.nextLine();
            System.out.print("Enter amount: ");
            double amount = sc.nextDouble();

            String sql = "INSERT INTO transactions (date, type, category, description, amount) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, date);
            pstmt.setString(2, type);
            pstmt.setString(3, category);
            pstmt.setString(4, description);
            pstmt.setDouble(5, amount);

            pstmt.executeUpdate();
            System.out.println("Transaction added successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void viewTransactions() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT * FROM transactions ORDER BY date DESC";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            System.out.println("\n--- All Transactions ---");
            while (rs.next()) {
                System.out.printf("%d | %s | %s | %s | %s | %.2f%n",
                        rs.getInt("id"),
                        rs.getDate("date"),
                        rs.getString("type"),
                        rs.getString("category"),
                        rs.getString("description"),
                        rs.getDouble("amount"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void viewBalance() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String incomeSQL = "SELECT SUM(amount) FROM transactions WHERE type='Income'";
            String expenseSQL = "SELECT SUM(amount) FROM transactions WHERE type='Expense'";

            Statement stmt = conn.createStatement();
            ResultSet rsIncome = stmt.executeQuery(incomeSQL);
            rsIncome.next();
            double totalIncome = rsIncome.getDouble(1);

            ResultSet rsExpense = stmt.executeQuery(expenseSQL);
            rsExpense.next();
            double totalExpense = rsExpense.getDouble(1);

            double balance = totalIncome - totalExpense;

            System.out.printf("\nTotal Income: %.2f%nTotal Expense: %.2f%nBalance: %.2f%n",
                    totalIncome, totalExpense, balance);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void filterByDate(Scanner sc) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.print("Enter date (YYYY-MM-DD): ");
            String date = sc.nextLine();

            String sql = "SELECT * FROM transactions WHERE date=?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, date);
            ResultSet rs = pstmt.executeQuery();

            System.out.println("\n--- Transactions on " + date + " ---");
            while (rs.next()) {
                System.out.printf("%d | %s | %s | %s | %.2f%n",
                        rs.getInt("id"),
                        rs.getString("type"),
                        rs.getString("category"),
                        rs.getString("description"),
                        rs.getDouble("amount"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void filterByCategory(Scanner sc) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.print("Enter category: ");
            String category = sc.nextLine();

            String sql = "SELECT * FROM transactions WHERE category=?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, category);
            ResultSet rs = pstmt.executeQuery();

            System.out.println("\n--- Transactions in category: " + category + " ---");
            while (rs.next()) {
                System.out.printf("%d | %s | %s | %s | %.2f%n",
                        rs.getInt("id"),
                        rs.getString("type"),
                        rs.getString("date"),
                        rs.getString("description"),
                        rs.getDouble("amount"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void exportToCSV() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT * FROM transactions";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            FileWriter csvWriter = new FileWriter("transactions.csv");
            csvWriter.append("ID,Date,Type,Category,Description,Amount\n");

            while (rs.next()) {
                csvWriter.append(rs.getInt("id") + ",");
                csvWriter.append(rs.getDate("date").toString() + ",");
                csvWriter.append(rs.getString("type") + ",");
                csvWriter.append(rs.getString("category") + ",");
                csvWriter.append(rs.getString("description") + ",");
                csvWriter.append(rs.getDouble("amount") + "\n");
            }

            csvWriter.flush();
            csvWriter.close();
            System.out.println("Transactions exported to transactions.csv");
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
    }
}
