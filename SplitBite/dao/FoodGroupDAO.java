package dao;

import model.FoodGroup;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FoodGroupDAO {
    private FoodGroup readGroup(ResultSet rs) throws SQLException {
        return new FoodGroup(rs.getInt("group_id"), rs.getString("group_name"),
                rs.getString("cuisine"), rs.getString("location"),
                rs.getDate("date").toLocalDate(), rs.getTime("time").toLocalTime(),
                rs.getInt("max_members"), rs.getDouble("estimated_budget"),
                rs.getInt("creator_id"), rs.getString("status"),
                rs.getString("description"), rs.getInt("member_count"));
    }

    public int createGroup(FoodGroup g) throws SQLException {
        String sql = "INSERT INTO FoodGroups(group_name,cuisine,location,`date`,`time`,max_members," +
                "estimated_budget,creator_id,status,description) VALUES(?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int id;
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1,g.getGroupName()); ps.setString(2,g.getCuisine());
                    ps.setString(3,g.getLocation()); ps.setDate(4,Date.valueOf(g.getDate()));
                    ps.setTime(5,Time.valueOf(g.getTime())); ps.setInt(6,g.getMaxMembers());
                    ps.setDouble(7,g.getEstimatedBudget()); ps.setInt(8,g.getCreatorId());
                    ps.setString(9,"OPEN"); ps.setString(10,g.getDescription());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("Could not get new group ID.");
                        id = keys.getInt(1);
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO GroupMembers(group_id,user_id) VALUES(?,?)")) {
                    ps.setInt(1,id); ps.setInt(2,g.getCreatorId()); ps.executeUpdate();
                }
                con.commit();
                return id;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public List<FoodGroup> getAvailableGroups() throws SQLException {
        String sql = "SELECT g.*,COUNT(m.member_id) member_count FROM FoodGroups g " +
                "LEFT JOIN GroupMembers m ON g.group_id=m.group_id WHERE g.status='OPEN' " +
                "GROUP BY g.group_id HAVING member_count < g.max_members ORDER BY g.date,g.time";
        List<FoodGroup> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(readGroup(rs));
        }
        return list;
    }

    public List<FoodGroup> getGroupsForUser(int userId, boolean created) throws SQLException {
        String sql;
        if (created) {
            sql = "SELECT g.*,COUNT(m.member_id) member_count FROM FoodGroups g " +
                  "LEFT JOIN GroupMembers m ON g.group_id=m.group_id WHERE g.creator_id=? " +
                  "GROUP BY g.group_id ORDER BY g.date";
        } else {
            sql = "SELECT g.*,COUNT(allm.member_id) member_count FROM FoodGroups g " +
                  "JOIN GroupMembers mine ON g.group_id=mine.group_id " +
                  "LEFT JOIN GroupMembers allm ON g.group_id=allm.group_id WHERE mine.user_id=? " +
                  "GROUP BY g.group_id ORDER BY g.date";
        }
        List<FoodGroup> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1,userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(readGroup(rs));
            }
        }
        return list;
    }

    public FoodGroup getGroup(int groupId) throws SQLException {
        String sql = "SELECT g.*,COUNT(m.member_id) member_count FROM FoodGroups g " +
                "LEFT JOIN GroupMembers m ON g.group_id=m.group_id WHERE g.group_id=? GROUP BY g.group_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1,groupId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return readGroup(rs); }
        }
        return null;
    }

    public boolean joinGroup(int groupId, int userId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int max, count;
                String lockSql = "SELECT max_members,status,(SELECT COUNT(*) FROM GroupMembers " +
                        "WHERE group_id=FoodGroups.group_id) member_count FROM FoodGroups " +
                        "WHERE group_id=? FOR UPDATE";
                try (PreparedStatement ps = con.prepareStatement(lockSql)) {
                    ps.setInt(1,groupId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next() || !"OPEN".equals(rs.getString("status"))) {
                            con.rollback(); return false;
                        }
                        max = rs.getInt("max_members"); count = rs.getInt("member_count");
                    }
                }
                if (count >= max) { con.rollback(); return false; }
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO GroupMembers(group_id,user_id) VALUES(?,?)")) {
                    ps.setInt(1,groupId); ps.setInt(2,userId); ps.executeUpdate();
                }
                con.commit(); return true;
            } catch (SQLException ex) {
                con.rollback();
                if (ex.getErrorCode() == 1062) return false; // Already joined.
                throw ex;
            } finally { con.setAutoCommit(true); }
        }
    }

    public boolean closeGroup(int groupId, int creatorId) throws SQLException {
        String sql = "UPDATE FoodGroups SET status='CLOSED' WHERE group_id=? AND creator_id=? AND status='OPEN'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1,groupId); ps.setInt(2,creatorId);
            return ps.executeUpdate() == 1;
        }
    }

    public List<String[]> getMembers(int groupId) throws SQLException {
        List<String[]> members = new ArrayList<>();
        String sql = "SELECT u.user_id,u.name,u.email FROM GroupMembers m JOIN Users u " +
                "ON m.user_id=u.user_id WHERE m.group_id=? ORDER BY u.name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1,groupId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) members.add(new String[]{String.valueOf(rs.getInt(1)),
                        rs.getString(2),rs.getString(3)});
            }
        }
        return members;
    }

    public int countMembers(int groupId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT COUNT(*) FROM GroupMembers WHERE group_id=?")) {
            ps.setInt(1,groupId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }

    public boolean isCreator(int groupId, int userId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT 1 FROM FoodGroups WHERE group_id=? AND creator_id=?")) {
            ps.setInt(1,groupId); ps.setInt(2,userId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public void markCompleted(int groupId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE FoodGroups SET status='COMPLETED' WHERE group_id=?")) {
            ps.setInt(1,groupId); ps.executeUpdate();
        }
    }
}
