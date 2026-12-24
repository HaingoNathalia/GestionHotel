package com.gestionhotel;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public AuthenticationProvider authenticationProvider(
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationProvider authenticationProvider)
            throws Exception {

        http
            .authenticationProvider(authenticationProvider)

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                    "/",
                    "/inscription",
                    "/connexion",
                    "/css/**",
                    "/js/**",
                    "/images/**"
                ).permitAll()

                // Pages administrateur
                .requestMatchers("/admin/**").hasRole("ADMIN")

                // Pages client
                .requestMatchers(
                    "/accueil",
                    "/hotels",
                    "/mes-reservations",
                    "/mon-profil",
                    "/mon-profil/**",
                    "/reservation/**"
                ).hasRole("CLIENT")

                // Autres pages : connexion obligatoire
                .anyRequest().authenticated()
            )

            .formLogin(form -> form
                .loginPage("/connexion")
                .loginProcessingUrl("/connexion")
                .usernameParameter("email")
                .passwordParameter("password")
                .defaultSuccessUrl("/apres-connexion", true)
                .failureUrl("/connexion?erreur=true")
                .permitAll()
            )

            .logout(logout -> logout
                .logoutUrl("/deconnexion")
                .logoutSuccessUrl("/")
                .permitAll()
            );

        return http.build();
    }
}