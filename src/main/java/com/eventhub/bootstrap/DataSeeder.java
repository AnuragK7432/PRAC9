package com.eventhub.bootstrap;

import com.eventhub.model.Event;
import com.eventhub.model.Role;
import com.eventhub.model.User;
import com.eventhub.repository.EventRepository;
import com.eventhub.repository.RoleRepository;
import com.eventhub.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Component
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(RoleRepository roleRepository, UserRepository userRepository, EventRepository eventRepository, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (roleRepository.count() == 0) {
            roleRepository.save(new Role("USER"));
            roleRepository.save(new Role("ADMIN"));
        }

        if (userRepository.findByUsername("admin").isEmpty()) {
            Role adminRole = roleRepository.findByName("ADMIN").orElseThrow();
            User admin = new User("admin", passwordEncoder.encode("admin123"), "admin@eventhub.com");
            admin.setRoles(Set.of(adminRole));
            userRepository.save(admin);
        }

        if (eventRepository.count() == 0) {
            eventRepository.save(new Event("Cloud Architecture Workshop", "Secure event design for enterprise systems.", LocalDateTime.now().plusDays(14), 120));
            eventRepository.save(new Event("Spring Security Deep Dive", "Hands-on session for role-based access control.", LocalDateTime.now().plusDays(21), 80));
        }
    }
}
