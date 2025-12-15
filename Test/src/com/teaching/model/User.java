package com.teaching.model;

public class User {
    private String id;
    private String username;
    private String password;
    private String name;
    private String type;
    
    // 构造方法
    public User() {}
    
    public User(String id, String username, String password, String name, String type) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.name = name;
        this.type = type;
    }
    
    // Getter和Setter
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    @Override
    public String toString() {
        return name + " (" + username + ")";
    }
}
