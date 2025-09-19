package com.mpt.journal.security;

import com.mpt.journal.entity.jpa.security.RoleJpa;
import com.mpt.journal.entity.jpa.security.UserJpa;
import com.mpt.journal.repository.jpa.security.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SecurityUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public SecurityUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserJpa u = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        Set<GrantedAuthority> authorities = u.getRoles().stream()
                .map(RoleJpa::getName)
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());
        return new User(u.getUsername(), u.getPasswordHash(), authorities);
    }
}



