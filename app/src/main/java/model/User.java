package model;

public class User
{
    // User information
    private String id;
    private String username;
    private String email;
    private String role;

    // Empty constructor needed for Firebase
    public User()
    {
    }

    // Constructor for a regular user
    public User(String id, String username, String email)
    {
        this(id, username, email, "user");
    }

    // Constructor with all user information
    public User(String id, String username, String email, String role)
    {
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
    }

    // Getters and setters
    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getUsername()
    {
        return username;
    }

    public void setUsername(String username)
    {
        this.username = username;
    }

    public String getEmail()
    {
        return email;
    }

    public void setEmail(String email)
    {
        this.email = email;
    }

    public String getRole()
    {
        return role;
    }

    public void setRole(String role)
    {
        this.role = role;
    }

    @Override
    public String toString()
    {
        return username + " - " + email;
    }
}