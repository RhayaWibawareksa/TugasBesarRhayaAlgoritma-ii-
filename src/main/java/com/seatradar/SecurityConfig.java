package com.seatradar;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;

    // Menambahkan @Lazy di sini sangat penting untuk memutus circular dependency
    public SecurityConfig(@Lazy CustomUserDetailsService customUserDetailsService) {
        this.customUserDetailsService = customUserDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authenticationProvider(authenticationProvider()) // CUKUP SATU INI SAJA
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/cafe/**", "/admin-login.html", "/css/**", "/js/**").permitAll()
                .requestMatchers("/admin/**").hasRole("SUPER_ADMIN")
                .requestMatchers("/mitra/**").hasAnyAuthority("ROLE_MITRA", "ROLE_MITRA_CAFE")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/admin-login.html")
                .loginProcessingUrl("/login")
                .successHandler(authenticationSuccessHandler())
                .failureUrl("/admin-login.html?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/")
                .permitAll()
            )
            .csrf(csrf -> csrf.disable());
        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(customUserDetailsService); // Memanggil CustomUserDetailsService
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
public AuthenticationSuccessHandler authenticationSuccessHandler() {
    return (request, response, authentication) -> {
        // Tambahkan ini untuk melihat apakah sistem mengenali role kamu
        System.out.println("DEBUG: Login berhasil untuk user: " + authentication.getName());
        System.out.println("DEBUG: Authorities: " + authentication.getAuthorities());

        boolean isSuperAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().contains("SUPER_ADMIN"));
        
        boolean isMitra = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().contains("MITRA"));

        System.out.println("DEBUG: isSuperAdmin=" + isSuperAdmin + ", isMitra=" + isMitra);

        if (isSuperAdmin) {
            System.out.println("DEBUG: Redirecting to /admin/dashboard");
            response.sendRedirect("/admin/dashboard");
        } else if (isMitra) {
            System.out.println("DEBUG: Redirecting to /mitra/dashboard");
            response.sendRedirect("/mitra/dashboard");
        } else {
            System.out.println("DEBUG: Redirecting to /");
            response.sendRedirect("/");
        }
    };
}
}