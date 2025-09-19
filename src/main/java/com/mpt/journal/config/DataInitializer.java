package com.mpt.journal.config;

import com.mpt.journal.entity.jpa.security.RoleJpa;
import com.mpt.journal.entity.jpa.security.UserJpa;
import com.mpt.journal.repository.jpa.security.RoleRepository;
import com.mpt.journal.repository.jpa.security.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        RoleJpa admin = roleRepository.findByName("ROLE_ADMIN").orElseGet(() -> {
            RoleJpa r = new RoleJpa(); r.setName("ROLE_ADMIN"); return roleRepository.save(r);
        });
        RoleJpa manager = roleRepository.findByName("ROLE_MANAGER").orElseGet(() -> {
            RoleJpa r = new RoleJpa(); r.setName("ROLE_MANAGER"); return roleRepository.save(r);
        });
        RoleJpa user = roleRepository.findByName("ROLE_USER").orElseGet(() -> {
            RoleJpa r = new RoleJpa(); r.setName("ROLE_USER"); return roleRepository.save(r);
        });

        if (!userRepository.existsByUsername("admin")) {
            UserJpa u = new UserJpa();
            u.setUsername("admin");
            u.setPasswordHash(passwordEncoder.encode("admin123"));
            u.setRoles(Set.of(admin));
            userRepository.save(u);
        }

        if (!userRepository.existsByUsername("admen")) {
            UserJpa u = new UserJpa();
            u.setUsername("admen");
            u.setPasswordHash(passwordEncoder.encode("88888888"));
            u.setRoles(Set.of(admin));
            userRepository.save(u);
        }
    }
}


