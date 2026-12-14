package dao;

import model.Expense;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExpenseDAO {
    public void saveGroupExpenses(int groupId, double totalBill, List<String[]> members) throws SQLException {
        String sql = "INSERT INTO Expenses(group_id,user_id,total_bill,individual_share) VALUES(?,?,?,?)";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                double share = Math.round((totalBill / members.size()) * 100.0) / 100.0;
                double assigned = 0;
                for (int i=0; i<members.size(); i++) {
                    double thisShare = (i == members.size()-1)
                            ? Math.round((totalBill-assigned)*100.0)/100.0 : share;
                    assigned += thisShare;
                    ps.setInt(1,groupId); ps.setInt(2,Integer.parseInt(members.get(i)[0]));
                    ps.setDouble(3,totalBill); ps.setDouble(4,thisShare); ps.addBatch();
                }
                ps.executeBatch();
                con.commit();
            } catch (SQLException ex) { con.rollback(); throw ex; }
            finally { con.setAutoCommit(true); }
        }
    }

    public List<Expense> getExpensesForUser(int userId) throws SQLException {
        List<Expense> list = new ArrayList<>();
        String sql = "SELECT e.group_id,e.user_id,g.group_name,u.name,e.total_bill,e.individual_share " +
                "FROM Expenses e JOIN FoodGroups g ON e.group_id=g.group_id " +
                "JOIN Users u ON e.user_id=u.user_id WHERE e.user_id=? ORDER BY g.group_name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1,userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(new Expense(rs.getInt(1),rs.getInt(2),rs.getString(3),
                        rs.getString(4),rs.getDouble(5),rs.getDouble(6)));
            }
        }
        return list;
    }

    public boolean groupHasExpenses(int groupId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT 1 FROM Expenses WHERE group_id=? LIMIT 1")) {
            ps.setInt(1,groupId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public double getTotalForUser(int userId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT COALESCE(SUM(individual_share),0) FROM Expenses WHERE user_id=?")) {
            ps.setInt(1,userId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getDouble(1); }
        }
    }
}
