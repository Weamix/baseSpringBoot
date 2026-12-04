package com.basespringboot.entity;

/*
Import the jakarta.persistence package 
=> useful for : 
*/
import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter; 

@Entity 
@RequiredArgsConstructor // Using this, we avoid having to code the class's constructors
/*
Using pre-made getter and setter functions:
- @Getter
- @Setter 
=> Annotations
*/
@Getter 
@Setter 
public class Utilisateur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

}
