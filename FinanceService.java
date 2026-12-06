import java.sql.*;

public class FinanceService {

    // Add a new category
    public void addCategory(int userId, String name, String type) {
        String sql = "INSERT INTO categories(user_id, category_name, type) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, name);
            ps.setString(3, type);
            ps.executeUpdate();
            System.out.println("Category added successfully.");
        } catch (SQLException e) {
            System.out.println("Error adding category: " + e.getMessage());
        }
    }

    // Add a transaction using category ID
    public void addTransaction(int userId, int categoryId, double amount, String desc) {
        String sql = "INSERT INTO transactions(user_id, category_id, amount, description, date) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, categoryId);
            ps.setDouble(3, amount);
            ps.setString(4, desc);
            ps.setDate(5, java.sql.Date.valueOf(java.time.LocalDate.now()));
            ps.executeUpdate();
            System.out.println("Transaction added successfully.");
        } catch (SQLException e) {
            System.out.println("Error adding transaction: " + e.getMessage());
        }
    }

    // 🔹 New: Add transaction by category name
    public void addTransactionByName(int userId, String categoryName, double amount, String desc) {
        try (Connection conn = DBConnection.getConnection()) {
            // Get category ID
            int categoryId = getCategoryIdByName(userId, categoryName);
            if (categoryId == -1) {
                System.out.println("Category not found: " + categoryName);
                return;
            }

            // Add transaction
            addTransaction(userId, categoryId, amount, desc);

        } catch (SQLException e) {
            System.out.println("Error adding transaction by name: " + e.getMessage());
        }
    }

    // 🔹 Helper: Get category ID from name
    public int getCategoryIdByName(int userId, String categoryName) throws SQLException {
        String sql = "SELECT category_id FROM categories WHERE user_id=? AND category_name=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, categoryName);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("category_id");
            }
        }
        return -1; // not found
    }

    // Show income/expense report
    public void showReport(int userId) {
        String incomeSql = "SELECT SUM(amount) AS total_income FROM transactions t JOIN categories c ON t.category_id=c.category_id WHERE c.type='income' AND t.user_id=?";
        String expenseSql = "SELECT SUM(amount) AS total_expense FROM transactions t JOIN categories c ON t.category_id=c.category_id WHERE c.type='expense' AND t.user_id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement incomeStmt = conn.prepareStatement(incomeSql);
             PreparedStatement expenseStmt = conn.prepareStatement(expenseSql)) {

            incomeStmt.setInt(1, userId);
            expenseStmt.setInt(1, userId);

            ResultSet incomeRs = incomeStmt.executeQuery();
            ResultSet expenseRs = expenseStmt.executeQuery();

            double totalIncome = 0, totalExpense = 0;
            if (incomeRs.next()) totalIncome = incomeRs.getDouble("total_income");
            if (expenseRs.next()) totalExpense = expenseRs.getDouble("total_expense");

            System.out.println("------ Financial Report ------");
            System.out.println("Total Income: " + totalIncome);
            System.out.println("Total Expense: " + totalExpense);

            if (totalExpense > totalIncome)
                System.out.println("⚠️ Warning: You have overspent!");
            else
                System.out.println("✅ You are within your budget.");

        } catch (SQLException e) {
            System.out.println("Error generating report: " + e.getMessage());
        }
    }
}
