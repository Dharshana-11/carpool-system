package com.carpool.carpool.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            // Rules are checked top to bottom; the first match wins.
            .authorizeHttpRequests(auth -> auth
                // Internal server-side dispatches (controller -> JSP forward, <jsp:include>,
                // error pages). The browser's original request was already authorized, and
                // browsers cannot request /WEB-INF/** directly. Without this rule, the
                // forward to /WEB-INF/views/*.jsp is treated as a new anonymous request
                // and redirected to /login, causing ERR_TOO_MANY_REDIRECTS.
                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.INCLUDE,
                                        DispatcherType.ERROR).permitAll()

                // Public pages and static files
                .requestMatchers("/", "/login", "/register", "/error", "/favicon.ico").permitAll()
                .requestMatchers("/assets/**").permitAll()

                // Ride browsing (Member 2) is public, but only for GET requests
                .requestMatchers(HttpMethod.GET, "/rides", "/rides/**").permitAll()

                // Private areas
                .requestMatchers("/driver/**", "/profile/**").authenticated()
                .requestMatchers("/bookings/**", "/payments/**", "/reviews/**").authenticated()

                // Safety net: anything not listed above also needs login
                .anyRequest().authenticated()
            )

            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .defaultSuccessUrl("/driver/dashboard", false)
                .failureUrl("/login?error")
                .permitAll()
            )

            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )

            .csrf(Customizer.withDefaults());

        return http.build();
    }
}