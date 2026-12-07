package model;

public class Customer {
    private int id;
    private String name;
    private String username;
    private String pinHash;

    public Customer() {}

    public Customer(int id, String name, String username, String pinHash) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.pinHash = pinHash;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPinHash() { return pinHash; }
    public void setPinHash(String pinHash) { this.pinHash = pinHash; }
}