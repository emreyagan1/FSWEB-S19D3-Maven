package com.workintech.s19d2.config;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.GrantedAuthority;
import java.util.HashSet;
import java.util.Set;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;

@Configuration
public class SecurityConfig {
    @Bean
    public GrantedAuthoritiesMapper userAuthoritiesMapper() {
        return authorities -> {
            Set<GrantedAuthority> mapped = new HashSet<>(authorities);
            mapped.add(new SimpleGrantedAuthority("USER"));
            return mapped;
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder,
            ObjectProvider<ClientRegistrationRepository> clientRegistrations,
            GrantedAuthoritiesMapper userAuthoritiesMapper) throws Exception {

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);

        http
            .csrf(csrf -> csrf.disable())
            .authenticationProvider(provider)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth/register").permitAll()
                .requestMatchers(HttpMethod.GET, "/account", "/account/**", "/accounts", "/accounts/**")
                    .hasAnyAuthority("USER", "ADMIN", "OAUTH2_USER")
                .requestMatchers(HttpMethod.POST, "/account", "/account/**", "/accounts", "/accounts/**")
                    .hasAuthority("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/account", "/account/**", "/accounts", "/accounts/**")
                    .hasAuthority("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/account", "/account/**", "/accounts", "/accounts/**")
                    .hasAuthority("ADMIN")
                .anyRequest().authenticated())
            .httpBasic(Customizer.withDefaults());

        if (clientRegistrations.getIfAvailable() != null) {
            http.oauth2Login(oauth -> oauth.userInfoEndpoint(userInfo ->
                    userInfo.userAuthoritiesMapper(userAuthoritiesMapper)));
        }
        return http.build();
    }
}