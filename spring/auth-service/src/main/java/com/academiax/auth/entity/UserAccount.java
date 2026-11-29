package com.academiax.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "user_accounts")
public class UserAccount {
    @Id
    private String id;
    private String name;
    @Column(nullable = false, unique = true)
    private String email;
    @Column(nullable = false)
    private String role;
    @Column(nullable = false)
    private String passwordHash;

    protected UserAccount() {}

    public UserAccount(String id, String name, String email, String role, String passwordHash) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.passwordHash = passwordHash;
    }

    public String id() { return id; }
    public String name() { return name; }
    public String email() { return email; }
    public String role() { return role; }
    public String passwordHash() { return passwordHash; }
}
