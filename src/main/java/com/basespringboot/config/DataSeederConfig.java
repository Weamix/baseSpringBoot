package com.basespringboot.config;

import com.basespringboot.entity.Post;
import com.basespringboot.entity.User;
import com.basespringboot.repository.PostRepository;
import com.basespringboot.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeederConfig {

    @Bean
    public CommandLineRunner initDatabase(UserRepository userRepository, PostRepository postRepository) {
        return args -> {
            // Seed database only if no users exist yet
            if (userRepository.count() == 0) {
                User alice = new User();
                alice.setUsername("alice_dev");
                alice.setEmail("alice@company.com");
                alice.setDepartment("Engineering");
                userRepository.save(alice);

                User bob = new User();
                bob.setUsername("bob_design");
                bob.setEmail("bob@company.com");
                bob.setDepartment("Product");
                userRepository.save(bob);

                Post firstPost = new Post();
                firstPost.setContent("Welcome to our new internal social network!");
                firstPost.setAuthor(alice);
                postRepository.save(firstPost);

                Post secondPost = new Post();
                secondPost.setContent("Excited to collaborate with the whole team here.");
                secondPost.setAuthor(bob);
                postRepository.save(secondPost);

                System.out.println("Database seeded with initial users and posts.");
            }
        };
    }
}