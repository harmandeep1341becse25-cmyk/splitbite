package service;

import dao.FoodGroupDAO;
import dao.ExpenseDAO;
import model.FoodGroup;
import model.User;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

public class GroupService {
    private FoodGroupDAO groupDAO = new FoodGroupDAO();
    private ExpenseDAO expenseDAO = new ExpenseDAO();

    public int createGroup(User user, String name, String cuisine, String location,
            LocalDate date, LocalTime time, int max, double budget, String description)\n            throws SQLException, SplitBiteValidationException {
        if (name.trim().isEmpty() || cuisine.trim().isEmpty() || location.trim().isEmpty())
            throw new IllegalArgumentException("Group name, cuisine and location are required.");
        if (date.isBefore(LocalDate.now()) || max < 2 || budget < 0)
            throw new IllegalArgumentException("Date must not be in the past, max members must be at least 2, and budget cannot be negative.");
        return groupDAO.createGroup(new FoodGroup(name.trim(),cuisine.trim(),location.trim(),
                date,time,max,budget,user.getUserId(),description));
    }

    public List<FoodGroup> availableGroups() throws SQLException {
        List<FoodGroup> groups = groupDAO.getAvailableGroups();
        // ArrayList + stream filter/sorted + method reference.
        return groups.stream().filter(g -> g.getAvailableSeats() > 0)
                .sorted().collect(Collectors.toList());
    }

    public boolean join(int groupId, int userId) throws SQLException {
        FoodGroup g = groupDAO.getGroup(groupId);
        if (g == null || g.getCreatorId() == userId || !"OPEN".equals(g.getStatus())
                || g.getAvailableSeats() <= 0 || expenseDAO.groupHasExpenses(groupId)) return false;
        return groupDAO.joinGroup(groupId,userId);
    }

    public List<FoodGroup> myGroups(int userId, boolean created) throws SQLException {
        return groupDAO.getGroupsForUser(userId,created);
    }

    public FoodGroup getGroup(int id) throws SQLException { return groupDAO.getGroup(id); }
    public List<String[]> members(int id) throws SQLException { return groupDAO.getMembers(id); }

    public boolean closeGroup(int groupId, int userId) throws SQLException {
        return groupDAO.closeGroup(groupId,userId);
    }

    public boolean isCreator(int groupId, int userId) throws SQLException {
        return groupDAO.isCreator(groupId,userId);
    }

    public int countMembers(int groupId) throws SQLException { return groupDAO.countMembers(groupId); }

    // Demonstrates HashSet, TreeSet, LinkedList, Queue, PriorityQueue, Map and iterators.
    public void showCollectionExamples(List<FoodGroup> groups) {
        HashSet<Integer> uniqueIds = new HashSet<>();
        TreeSet<String> cuisines = new TreeSet<>();
        LinkedList<FoodGroup> linked = new LinkedList<>(groups);
        Queue<FoodGroup> queue = new LinkedList<>(groups);
        PriorityQueue<FoodGroup> priority = new PriorityQueue<>(groups);
        HashMap<Integer,String> byId = new HashMap<>();
        LinkedHashMap<Integer,String> inDisplayOrder = new LinkedHashMap<>();
        for (FoodGroup g : linked) {
            uniqueIds.add(g.getGroupId()); cuisines.add(g.getCuisine());
            byId.put(g.getGroupId(),g.getGroupName());
            inDisplayOrder.put(g.getGroupId(),g.getGroupName());
        }
        Iterator<FoodGroup> iterator = linked.iterator();
        while (iterator.hasNext()) iterator.next();
        ListIterator<FoodGroup> listIterator = linked.listIterator();
        while (listIterator.hasNext()) listIterator.next();
        if (!queue.isEmpty()) queue.peek();
        if (!priority.isEmpty()) priority.peek();
        // The collections above are small demonstrations; actual output uses the DAO result.
    }

    // Comparator and lambda sorting example.
    public List<FoodGroup> sortByBudget(List<FoodGroup> groups) {
        List<FoodGroup> copy = new ArrayList<>(groups);
        copy.sort(Comparator.comparingDouble(FoodGroup::getEstimatedBudget));
        return copy;
    }

    // One-dimensional and two-dimensional arrays, plus StringBuilder example.
    public String makeMemberSummary(List<String[]> members) {
        String[][] rows = new String[members.size()][2];
        String[] names = new String[members.size()];
        StringBuilder sb = new StringBuilder();
        for (int i=0;i<members.size();i++) {
            rows[i][0] = members.get(i)[0]; rows[i][1] = members.get(i)[1];
            names[i] = rows[i][1];
            sb.append(i+1).append(". ").append(names[i]).append("\n");
        }
        return sb.toString();
    }
}
