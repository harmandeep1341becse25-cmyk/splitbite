import model.*;
import service.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.io.IOException;

public class Main {
    private static final Scanner sc = new Scanner(System.in); // static shared scanner
    private static final UserService userService = new UserService();
    private static final GroupService groupService = new GroupService();
    private static final ExpenseService expenseService = new ExpenseService();
    private static final ReportService reportService = new ReportService();

    public static void main(String[] args) {
        System.out.println("==================================");
        System.out.println("       Welcome to SplitBite       ");
        System.out.println("==================================");
        while (true) {
            System.out.println("\\n1. Register\\n2. Login\\n3. Exit");
            int choice = readInt("Choose: ");
            try {
                switch (choice) {
                    case 1: register(); break;
                    case 2:
                        User user = login();
                        if (user != null) userMenu(user);
                        break;
                    case 3: System.out.println("Thank you for using SplitBite!"); return;
                    default: System.out.println("Invalid choice.");
                }
            } catch (SQLException ex) {
                System.out.println("Database error: " + ex.getMessage());
            } catch (IllegalArgumentException ex) {
                System.out.println("Input error: " + ex.getMessage());
            } catch (Exception ex) {
                System.out.println("Unexpected error: " + ex.getMessage());
            } finally {
                // The scanner remains open because the application menu continues.
            }
        }
    }

    private static void register() throws SQLException {
        System.out.print("Name: "); String name = sc.nextLine();
        System.out.print("Email: "); String email = sc.nextLine();
        System.out.print("Password (minimum 6 characters): "); String password = sc.nextLine();
        userService.register(name,email,password);
        System.out.println("Registration successful. Please log in.");
    }

    private static User login() throws SQLException {
        System.out.print("Email: "); String email = sc.nextLine();
        System.out.print("Password: "); String password = sc.nextLine();
        User user = userService.login(email,password);
        if (user == null) System.out.println("Invalid email or password.");
        else System.out.println("Welcome, " + user.getName() + "!");
        return user;
    }

    private static void userMenu(User user) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\\n========== SplitBite Menu ==========");
            System.out.println("1. View Profile");
            System.out.println("2. Create Food Group");
            System.out.println("3. View Available Groups");
            System.out.println("4. Join a Group");
            System.out.println("5. View My Joined Groups");
            System.out.println("6. View Group Members");
            System.out.println("7. Add Group Food Bill & View My Expenses");
            System.out.println("8. View Dashboard");
            System.out.println("9. Close a Group");
            System.out.println("10. Logout");
            int choice = readInt("Choose: ");
            try {
                switch (choice) {
                    case 1: viewProfile(user); break;
                    case 2: createGroup(user); break;
                    case 3: showGroups(groupService.availableGroups()); break;
                    case 4: joinGroup(user); break;
                    case 5: showGroups(groupService.myGroups(user.getUserId(),false)); break;
                    case 6: showMembers(); break;
                    case 7: manageBillsAndExpenses(user); break;
                    case 8: dashboard(user); break;
                    case 9: closeGroup(user); break;
                    case 10: loggedIn = false; System.out.println("Logged out."); break;
                    default: System.out.println("Invalid choice.");
                }
            } catch (SQLException ex) {
                System.out.println("Database error: " + ex.getMessage());
            } catch (IllegalArgumentException ex) {
                System.out.println("Input error: " + ex.getMessage());
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private static void viewProfile(User u) {
        System.out.println("\\nUser ID: " + u.getUserId());
        System.out.println("Name: " + u.getName());
        System.out.println("Email: " + u.getEmail());
        System.out.println("Role: " + u.getRole()); // polymorphic overridden method
    }

    private static void createGroup(User u) throws SQLException, SplitBiteValidationException {
        System.out.print("Group name: "); String name = sc.nextLine();
        System.out.print("Cuisine/food type: "); String cuisine = sc.nextLine();
        System.out.print("Restaurant/location: "); String location = sc.nextLine();
        LocalDate date = LocalDate.parse(readLine("Date (YYYY-MM-DD): "));
        LocalTime time = LocalTime.parse(readLine("Time (HH:MM): "));
        int max = readInt("Maximum members (including you): ");
        double budget = readDouble("Estimated cost per person (Rs.): ");
        System.out.print("Short description: "); String description = sc.nextLine();
        int id = groupService.createGroup(u,name,cuisine,location,date,time,max,budget,description);
        System.out.println("Group created successfully. Group ID: " + id);
        System.out.println("You have automatically been added as a member.");
    }

    private static void joinGroup(User u) throws SQLException {
        showGroups(groupService.availableGroups());
        int id = readInt("Enter group ID to join: ");
        if (groupService.join(id,u.getUserId())) System.out.println("You joined the group!");
        else System.out.println("Could not join. Check group ID, seats, status or whether you already joined.");
    }

    private static void showGroups(List<FoodGroup> groups) {
        if (groups.isEmpty()) { System.out.println("No groups found."); return; }
        // Stream API filter, map and sorted are also used in service methods.
        groups.stream().sorted().forEach(g -> {
            System.out.println("\\nID: " + g.getGroupId() + " | " + g.getGroupName());
            System.out.println("Cuisine: " + g.getCuisine() + " | Location: " + g.getLocation());
            System.out.println("Date/time: " + g.getDate() + " " + g.getTime());
            System.out.println("Members: " + g.getMemberCount() + "/" + g.getMaxMembers()
                    + " | Seats left: " + g.getAvailableSeats());
            System.out.println("Estimated per person: Rs. " + g.getEstimatedBudget()
                    + " | Status: " + g.getStatus());
            System.out.println("Description: " + g.getDescription());
        });
    }

    private static void showMembers() throws SQLException {
        int id = readInt("Group ID: ");
        List<String[]> members = groupService.members(id);
        if (members.isEmpty()) System.out.println("No members found.");
        else System.out.print(groupService.makeMemberSummary(members));
    }

    private static void manageBillsAndExpenses(User u) throws SQLException {
        System.out.println("\n1. Add Group Food Bill");
        System.out.println("2. View My Expenses");
        int choice = readInt("Choose: ");
        switch (choice) {
            case 1:
                addBill(u);
                System.out.println("\nMy Expenses:");
                showExpenses(u);
                break;
            case 2:
                showExpenses(u);
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private static void addBill(User u) throws SQLException {
        int id = readInt("Group ID: ");
        double bill = readDouble("Final total food bill (Rs.): ");
        expenseService.addBill(id,u.getUserId(),bill);
        System.out.println("Expenses saved. Group marked COMPLETED.");
        List<String[]> members = groupService.members(id);
        double share = expenseService.calculateShare(bill,members.size(),2);
        System.out.printf("Total bill Rs. %.2f / %d members = approximately Rs. %.2f each.%n",
                bill,members.size(),share);
    }

    private static void showExpenses(User u) throws SQLException {
        List<Expense> expenses = reportService.sortedExpenses(expenseService.myExpenses(u.getUserId()));
        if (expenses.isEmpty()) { System.out.println("No expenses recorded yet."); return; }
        expenses.forEach(e -> System.out.printf("%s | Total bill: Rs. %.2f | Your share: Rs. %.2f%n",
                e.getGroupName(),e.getTotalBill(),e.getIndividualShare()));
        System.out.printf("Total personal expenses: Rs. %.2f%n",expenseService.totalExpenses(u.getUserId()));
    }

    private static void dashboard(User u) throws SQLException {
        System.out.println("\\n========== My Dashboard ==========");
        viewProfile(u);
        List<FoodGroup> created = groupService.myGroups(u.getUserId(),true);
        List<FoodGroup> joined = groupService.myGroups(u.getUserId(),false);
        System.out.println("Groups created: " + created.size());
        System.out.println("Groups joined: " + joined.size());
        System.out.printf("Total expenses: Rs. %.2f%n",expenseService.totalExpenses(u.getUserId()));
        System.out.println("Joined group details:");
        showGroups(joined);
        showExpenses(u);
    }

    private static void exportReport(User u) throws SQLException, IOException {
        List<Expense> expenses = expenseService.myExpenses(u.getUserId());
        String file = "splitbite_expenses_" + u.getUserId() + ".csv";
        reportService.exportExpenses(expenses,file);
        System.out.println("Expense report exported to: " + file);
        System.out.println("CSV preview:");
        reportService.readCsv(file);
    }

    private static void closeGroup(User u) throws SQLException {
        int id = readInt("Group ID to close: ");
        if (groupService.closeGroup(id,u.getUserId())) System.out.println("Group closed. New members cannot join.");
        else System.out.println("Group could not be closed. Check ownership or current status.");
    }

    private static int readInt(String prompt) {
        while (true) {
            try { System.out.print(prompt); return Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException ex) { System.out.println("Please enter a whole number."); }
        }
    }
    private static double readDouble(String prompt) {
        while (true) {
            try { System.out.print(prompt); return Double.parseDouble(sc.nextLine().trim()); }
            catch (NumberFormatException ex) { System.out.println("Please enter a valid amount."); }
        }
    }
    private static String readLine(String prompt) {
        System.out.print(prompt); return sc.nextLine().trim();
    }
}
