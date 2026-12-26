package mk.ukim.finki.wp.lab.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class WebSecurityConfig {

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
                user(encoder, "admin", "admin", "ADMIN"),
                user(encoder, "petar.petrovski", "instructor", "INSTRUCTOR"),
                user(encoder, "ana.angelevska", "instructor", "INSTRUCTOR"),
                user(encoder, "marko.markovski", "instructor", "INSTRUCTOR"),
                user(encoder, "user1", "user1", "USER"),
                user(encoder, "user2", "user2", "USER"));
    }

    private UserDetails user(PasswordEncoder encoder, String username, String password, String role) {
        return User.withUsername(username)
                .password(encoder.encode(password))
                .roles(role)
                .build();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/workshops").permitAll()
                        .requestMatchers("/", "/login", "/error", "/access-denied", "/css/**").permitAll()
                        .requestMatchers("/workshops/workshop-form", "/workshops/add",
                                "/workshops/workshop-form/*", "/workshops/edit/*")
                        .hasAnyRole("ADMIN", "INSTRUCTOR")
                        .requestMatchers("/workshops/delete/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/registration").hasRole("USER")
                        .requestMatchers("/my-registrations/**").hasRole("USER")
                        .requestMatchers("/my-workshops/**").hasRole("INSTRUCTOR")
                        .requestMatchers("/h2/**", "/servlet/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .csrf(csrf -> csrf.ignoringRequestMatchers("/h2/**", "/servlet/**"))
                .headers(headers -> headers.frameOptions(
                        HeadersConfigurer.FrameOptionsConfig::sameOrigin))
                .formLogin(form -> form
                        .loginPage("/login")
                        .failureUrl("/login?error")
                        .successHandler((request, response, authentication) -> {
                            boolean isInstructor = authentication.getAuthorities().stream()
                                    .anyMatch(a -> a.getAuthority().equals("ROLE_INSTRUCTOR"));
                            response.sendRedirect(isInstructor ? "/my-workshops" : "/workshops");
                        })
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll())
                .exceptionHandling(ex -> ex.accessDeniedPage("/access-denied"));

        return http.build();
    }
}