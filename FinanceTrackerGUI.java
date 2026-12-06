import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class FinanceTrackerGUI extends JFrame {
    private UserService userService = new UserService();
    private FinanceService financeService = new FinanceService();
    private int userId = -1;

    private JTextField txtUsername, txtEmail;
    private JPasswordField txtPassword;
    private JTable reportTable;
    private DefaultTableModel tableModel;
    private JLabel lblSummary;

    public FinanceTrackerGUI() {
        setTitle("Personal Finance Tracker");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setLayout(new CardLayout());

        JPanel loginPanel = createLoginPanel();
        JPanel mainPanel = createMainPanel();

        add(loginPanel, "login");
        add(mainPanel, "main");

        ((CardLayout) getContentPane().getLayout()).show(getContentPane(), "login");
    }

    // 🔹 Login/Register Panel
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 80, 40, 80));

        JLabel lblUser = new JLabel("Username:");
        txtUsername = new JTextField();
        JLabel lblPass = new JLabel("Password:");
        txtPassword = new JPasswordField();
        JLabel lblEmail = new JLabel("Email (for registration):");
        txtEmail = new JTextField();

        JButton btnLogin = new JButton("Login");
        JButton btnRegister = new JButton("Register");

        panel.add(lblUser); panel.add(txtUsername);
        panel.add(lblPass); panel.add(txtPassword);
        panel.add(lblEmail); panel.add(txtEmail);
        panel.add(new JLabel()); panel.add(btnLogin);
        panel.add(new JLabel()); panel.add(btnRegister);

        btnLogin.addActionListener(e -> handleLogin());
        btnRegister.addActionListener(e -> handleRegister());

        return panel;
    }

    // 🔹 Main App Panel
    private JPanel createMainPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel topPanel = new JPanel();
        JButton btnAddCat = new JButton("Add Category");
        JButton btnAddTrans = new JButton("Add Transaction");
        JButton btnShowReport = new JButton("View Report");
        JButton btnViewCategories = new JButton("View All Categories");
        JButton btnLogout = new JButton("Logout");

        topPanel.add(btnAddCat);
        topPanel.add(btnAddTrans);
        topPanel.add(btnShowReport);
        topPanel.add(btnViewCategories);
        topPanel.add(btnLogout);

        panel.add(topPanel, BorderLayout.NORTH);

        String[] cols = {"Category Name", "Type", "Total Amount"};
        tableModel = new DefaultTableModel(cols, 0);
        reportTable = new JTable(tableModel);
        panel.add(new JScrollPane(reportTable), BorderLayout.CENTER);

        lblSummary = new JLabel("Summary: ");
        lblSummary.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(lblSummary, BorderLayout.SOUTH);

        btnAddCat.addActionListener(e -> addCategoryDialog());
        btnAddTrans.addActionListener(e -> addTransactionDialog());
        btnShowReport.addActionListener(e -> showDetailedReport());
        btnViewCategories.addActionListener(e -> viewAllCategories());
        btnLogout.addActionListener(e -> logout());

        return panel;
    }

    // 🔹 Handle Login
    private void handleLogin() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());
        userId = userService.login(username, password);

        if (userId != -1) {
            JOptionPane.showMessageDialog(this, "Login Successful!");
            ((CardLayout) getContentPane().getLayout()).show(getContentPane(), "main");
            showDetailedReport();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials!");
        }
    }

    // 🔹 Handle Register
    private void handleRegister() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());
        String email = txtEmail.getText();

        if (userService.register(username, password, email))
            JOptionPane.showMessageDialog(this, "Registered successfully! Please login now.");
        else
            JOptionPane.showMessageDialog(this, "Registration failed.");
    }

    // 🔹 Add Category Dialog
    private void addCategoryDialog() {
        JTextField nameField = new JTextField();
        JTextField typeField = new JTextField();

        Object[] message = {
                "Category Name:", nameField,
                "Type (income/expense):", typeField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Add Category", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            financeService.addCategory(userId, nameField.getText(), typeField.getText());
            showDetailedReport();
        }
    }

    // 🔹 Add Transaction Dialog
    private void addTransactionDialog() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No categories available. Add a category first.");
            return;
        }

        Vector<String> categories = new Vector<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            categories.add(tableModel.getValueAt(i, 0).toString());
        }

        JComboBox<String> catCombo = new JComboBox<>(categories);
        JTextField amtField = new JTextField();
        JTextField descField = new JTextField();

        Object[] message = {
                "Select Category:", catCombo,
                "Amount:", amtField,
                "Description:", descField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Add Transaction", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String selectedCat = (String) catCombo.getSelectedItem();
                double amount = Double.parseDouble(amtField.getText());
                String desc = descField.getText();

                int catId = -1;
                String sql = "SELECT category_id FROM categories WHERE user_id=? AND category_name=?";
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, userId);
                    ps.setString(2, selectedCat);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) catId = rs.getInt("category_id");
                }

                if (catId != -1) {
                    financeService.addTransaction(userId, catId, amount, desc);
                    JOptionPane.showMessageDialog(this, "Transaction added successfully!");
                    showDetailedReport();
                } else {
                    JOptionPane.showMessageDialog(this, "Category not found!");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid amount!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            }
        }
    }

    // 🔹 Show Detailed Report with Monthly and Amount filter
    private void showDetailedReport() {
        tableModel.setRowCount(0);

        String monthYear = JOptionPane.showInputDialog(this,
                "Enter month and year (MM-YYYY) or leave blank for all:",
                "Monthly Report", JOptionPane.QUESTION_MESSAGE);

        String filterAmountStr = JOptionPane.showInputDialog(this,
                "Enter exact amount to filter (or leave blank for all):",
                "Filter by Amount", JOptionPane.QUESTION_MESSAGE);

        Double filterAmount = null;
        if (filterAmountStr != null && !filterAmountStr.trim().isEmpty()) {
            try {
                filterAmount = Double.parseDouble(filterAmountStr.trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid amount. Ignoring filter.");
            }
        }

        String sql = "SELECT c.category_name, c.type, IFNULL(SUM(t.amount),0) AS total_amount " +
                     "FROM categories c " +
                     "LEFT JOIN transactions t ON c.category_id = t.category_id " +
                     "WHERE c.user_id=? ";

        if (monthYear != null && !monthYear.trim().isEmpty()) {
            sql += " AND DATE_FORMAT(t.date, '%m-%Y') = ? ";
        }

        sql += " GROUP BY c.category_name, c.type ";

        if (filterAmount != null) {
            sql = "SELECT * FROM (" + sql + ") AS temp WHERE total_amount = ?";
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            int idx = 1;
            stmt.setInt(idx++, userId);

            if (monthYear != null && !monthYear.trim().isEmpty()) {
                stmt.setString(idx++, monthYear);
            }

            if (filterAmount != null) {
                stmt.setDouble(idx, filterAmount);
            }

            ResultSet rs = stmt.executeQuery();
            double totalIncome = 0, totalExpense = 0;

            while (rs.next()) {
                String name = rs.getString("category_name");
                String type = rs.getString("type");
                double amount = rs.getDouble("total_amount");

                tableModel.addRow(new Object[]{name, type, amount});

                if ("income".equalsIgnoreCase(type)) totalIncome += amount;
                else if ("expense".equalsIgnoreCase(type)) totalExpense += amount;
            }

            double balance = totalIncome - totalExpense;
            String status;
            if (balance < 0) status = "⚠️ Negative Balance";
            else if (balance == 0) status = "ℹ️ Balanced budget";
            else status = "✅ Positive Balance";

            lblSummary.setText(String.format(
                    "Total Income: %.2f | Total Expense: %.2f | Balance: %.2f | %s",
                    totalIncome, totalExpense, balance, status));

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error generating report: " + e.getMessage());
        }
    }

    // 🔹 View All Categories
    private void viewAllCategories() {
        tableModel.setRowCount(0);
        String sql = "SELECT category_name, type FROM categories WHERE user_id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getString("category_name"),
                        rs.getString("type"),
                        0.00
                });
            }

            lblSummary.setText("Showing all categories.");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error fetching categories: " + e.getMessage());
        }
    }

    // 🔹 Logout
    private void logout() {
        userId = -1;
        ((CardLayout) getContentPane().getLayout()).show(getContentPane(), "login");
    }

    // 🔹 Main
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FinanceTrackerGUI().setVisible(true));
    }
}
