package com.seatradar;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Penanganan hardcoded untuk Super Admin agar aman
        // Ubah bagian ini di CustomUserDetailsService.java
    if ("super".equals(username)) {
        return User.withUsername("super")
                .password("{noop}superpass") // Gunakan {noop} agar tidak perlu enkripsi BCrypt
                .roles("SUPER_ADMIN")
                .build();
    }

        System.out.println("DEBUG: Mencari user di database: " + username);
        
        // Mencari user dari database
        com.seatradar.User user = userRepository.findByUsername(username);
        
        if (user == null) {
            System.out.println("DEBUG: User tidak ditemukan di database: " + username);
            throw new UsernameNotFoundException("User tidak ditemukan: " + username);
        }

        System.out.println("DEBUG: User ditemukan: " + user.getUsername());
        System.out.println("DEBUG: Role dari DB: " + user.getRole());
        
        // Membangun UserDetails dari database
        return User.withUsername(user.getUsername())
                .password(user.getPassword()) // Diasumsikan sudah di-encode BCrypt di DB
                .authorities(getAuthorities(user.getRole()))
                .build();
    }

    private List<GrantedAuthority> getAuthorities(String role) {
        if (role == null || role.isBlank()) {
            return List.of();
        }

        String normalizedRole = role.trim().toUpperCase();

        if (!normalizedRole.startsWith("ROLE_")) {
            normalizedRole = "ROLE_" + normalizedRole;
        }

        System.out.println("DEBUG: Memberikan Authority: " + normalizedRole);
        return List.of(new SimpleGrantedAuthority(normalizedRole));
    }
}