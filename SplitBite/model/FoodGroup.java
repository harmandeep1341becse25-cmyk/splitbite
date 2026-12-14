package model;

import java.time.LocalDate;
import java.time.LocalTime;

public class FoodGroup implements Comparable<FoodGroup> {
    private int groupId, maxMembers, creatorId, memberCount;
    private String groupName, cuisine, location, status, description;
    private LocalDate date;
    private LocalTime time;
    private double estimatedBudget;

    public FoodGroup(int groupId, String groupName, String cuisine, String location,
                     LocalDate date, LocalTime time, int maxMembers, double estimatedBudget,
                     int creatorId, String status, String description, int memberCount) {
        this.groupId = groupId; this.groupName = groupName; this.cuisine = cuisine;
        this.location = location; this.date = date; this.time = time;
        this.maxMembers = maxMembers; this.estimatedBudget = estimatedBudget;
        this.creatorId = creatorId; this.status = status; this.description = description;
        this.memberCount = memberCount;
    }

    // Overloaded constructors.
    public FoodGroup(String groupName, String cuisine, String location, LocalDate date,
                     LocalTime time, int maxMembers, double estimatedBudget,
                     int creatorId, String description) {
        this(0, groupName, cuisine, location, date, time, maxMembers, estimatedBudget,
             creatorId, "OPEN", description, 0);
    }

    @Override
    public int compareTo(FoodGroup other) {
        return this.date.compareTo(other.date);
    }

    public int getAvailableSeats() { return maxMembers - memberCount; }
    public int getGroupId() { return groupId; }
    public int getMaxMembers() { return maxMembers; }
    public int getCreatorId() { return creatorId; }
    public int getMemberCount() { return memberCount; }
    public String getGroupName() { return groupName; }
    public String getCuisine() { return cuisine; }
    public String getLocation() { return location; }
    public String getStatus() { return status; }
    public String getDescription() { return description; }
    public LocalDate getDate() { return date; }
    public LocalTime getTime() { return time; }
    public double getEstimatedBudget() { return estimatedBudget; }
}
