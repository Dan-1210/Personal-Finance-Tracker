import java.util.Scanner;

public class MainApp {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        UserService userService = new UserService();
        FinanceService financeService = new FinanceService();

        System.out.println("=== Welcome to Finance Tracker ===");
        System.out.print("1. Register  2. Login : ");
        int choice = sc.nextInt();
        sc.nextLine();

        int userId = -1;
        if (choice == 1) {
            System.out.print("Enter username: ");
            String username = sc.nextLine();
            System.out.print("Enter password: ");
            String password = sc.nextLine();
            System.out.print("Enter email: ");
            String email = sc.nextLine();
            userService.register(username, password, email);
            System.out.println("Now login.");
        }

        System.out.print("Username: ");
        String username = sc.nextLine();
        System.out.print("Password: ");
        String password = sc.nextLine();
        userId = userService.login(username, password);

        if (userId == -1) {
            System.out.println("Invalid login. Exiting...");
            return;
        }

        System.out.println("Login successful!");

        while (true) {
            System.out.println("\n1. Add Category  2. Add Transaction  3. View Report  4. Exit");
            int opt = sc.nextInt();
            sc.nextLine();

            switch (opt) {
                case 1:
                    System.out.print("Category name: ");
                    String name = sc.nextLine();
                    System.out.print("Type (income/expense): ");
                    String type = sc.nextLine();
                    financeService.addCategory(userId, name, type);
                    break;
                case 2:
                    System.out.print("Category ID: ");
                    int catId = sc.nextInt();
                    System.out.print("Amount: ");
                    double amount = sc.nextDouble();
                    sc.nextLine();
                    System.out.print("Description: ");
                    String desc = sc.nextLine();
                    financeService.addTransaction(userId, catId, amount, desc);
                    break;
                case 3:
                    financeService.showReport(userId);
                    break;
                case 4:
                    System.out.println("Goodbye!");
                    sc.close();
                    return;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }
}
