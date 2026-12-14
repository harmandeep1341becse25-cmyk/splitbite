package model;

public class User extends Person {
    private String password;

    public User(int userId, String name, String email, String password) {
        super(userId, name, email);
        this.password = password;
    }

    @Override
    public String getRole() { return "SplitBite user"; }

    public String getPassword() { return password; }
}
//User java