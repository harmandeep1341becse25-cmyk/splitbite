package service;

import dao.ExpenseDAO;
import dao.FoodGroupDAO;
import model.Expense;
import java.sql.SQLException;
import java.util.List;

public class ExpenseService {
    // Small interface example: abstraction through a functional contract.
    public interface BillCalculator { double calculateShare(double total, int people); }

    private ExpenseDAO expenseDAO = new ExpenseDAO();
    private FoodGroupDAO groupDAO = new FoodGroupDAO();

    private BillCalculator calculator = (total, people) -> total / people; // lambda

    public void addBill(int groupId, int creatorId, double totalBill) throws SQLException {
        if (totalBill <= 0) throw new IllegalArgumentException("Bill must be greater than zero.");
        if (!groupDAO.isCreator(groupId,creatorId))
            throw new IllegalArgumentException("Only the group creator can add the bill.");
        if (expenseDAO.groupHasExpenses(groupId))
            throw new IllegalArgumentException("Expenses have already been recorded for this group.");
        List<String[]> members = groupDAO.getMembers(groupId);
        if (members.isEmpty()) throw new IllegalArgumentException("This group has no members.");

        // A worker thread calculates the equal share; join() waits for completion.
        final double[] result = new double[1];
        Thread worker = new Thread(() -> {
            try {
                Thread.sleep(100); // Small demonstration of sleep() in a worker thread.
                result[0] = calculator.calculateShare(totalBill,members.size());
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        });
        worker.start();
        try { worker.join(); }
        catch (InterruptedException ex) {
            worker.interrupt();
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Expense calculation was interrupted.",ex);
        }
        expenseDAO.saveGroupExpenses(groupId,totalBill,members);
        groupDAO.markCompleted(groupId);
        System.out.printf("Calculated average share: Rs. %.2f%n",result[0]);
    }

    public List<Expense> myExpenses(int userId) throws SQLException {
        return expenseDAO.getExpensesForUser(userId);
    }

    public double totalExpenses(int userId) throws SQLException {
        return expenseDAO.getTotalForUser(userId);
    }

    // Method overload example.
    public double calculateShare(double bill, int people) {
        if (people <= 0) throw new IllegalArgumentException("People must be greater than zero.");
        return calculator.calculateShare(bill,people);
    }
    public double calculateShare(double bill, int people, int decimalPlaces) {
        double factor = Math.pow(10,decimalPlaces);
        return Math.round(calculateShare(bill,people)*factor)/factor;
    }
}
