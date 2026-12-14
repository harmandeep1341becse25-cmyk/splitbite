package model;

// Abstract parent class: demonstrates abstraction and inheritance.
public abstract class Person {
    protected int userId;
    protected String name;
    protected String email;

    public Person(int userId, String name, String email) {
        this.userId = userId;
        this.name = name;
        this.email = email;
    }

    public abstract String getRole();

    public int getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
}
