// Main.java
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Database db = new Database();
        db.connect();
        while (true) {
            System.out.println("Select role:\n1. Cashier\n2. Admin");
            int choice = scanner.nextInt();
            scanner.nextLine();

            /*
            System.out.print("Enter username: ");
            String username = scanner.nextLine();
            System.out.print("Enter password: ");
            String password = scanner.nextLine();

            if (!db.validateUser(choice, username, password)) {
                System.out.println("Invalid credentials. Please try again.\n");
                continue;
            }
            */

            if (choice == 2) {
                StoreManager admin = new StoreManager(db);
                admin.showMenu();
            } else {
                Cashier cashier=new Cashier(db);
                cashier.showMenu();
            }
            break;
        }
        db.disconnect();
    }
}