package com.example.lms.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "users")
@Setter
@Getter
public class Users {
    @Id
    @Column(name="user_id")
    private UUID user_id;
    private String email;
    private String password_hash;

    public UUID getId() {return user_id;}

    public void setId(UUID user_id) {
        this.user_id = user_id;
    }

    public String getEmail() {return email;}

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword_hash() {return password_hash;}

    public void setPassword_hash(String password_hash) {
        this.password_hash = password_hash;
    }

    public  Users(UUID user_id, String email, String password_hash) {
        this.user_id = user_id;
        this.email = email;
        this.password_hash = password_hash;
    }

    public Users(){

    }

    @Override
    public String toString() {
        return "Users{" +
                "user_id=" + user_id +
                ", email='" + email + '\'' +
                ", password_hash='" + password_hash + '\'' +
                '}';
    }

}
