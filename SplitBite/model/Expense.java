package model;

public class Expense {
    private int groupId, userId;
    private String groupName, memberName;
    private double totalBill, individualShare;

    public Expense(int groupId, int userId, String groupName, String memberName,
                   double totalBill, double individualShare) {
        this.groupId = groupId; this.userId = userId; this.groupName = groupName;
        this.memberName = memberName; this.totalBill = totalBill;
        this.individualShare = individualShare;
    }

    public int getGroupId() { return groupId; }
    public int getUserId() { return userId; }
    public String getGroupName() { return groupName; }
    public String getMemberName() { return memberName; }
    public double getTotalBill() { return totalBill; }
    public double getIndividualShare() { return individualShare; }
}
// Expense Java