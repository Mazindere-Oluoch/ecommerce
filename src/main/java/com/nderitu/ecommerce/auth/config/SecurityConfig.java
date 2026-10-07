package com.nderitu.ecommerce.auth.config;

import com.nderitu.ecommerce.auth.jwt.JwtRequestFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration // tells Spring to scan this class for factory methods
@EnableWebSecurity
@RequiredArgsConstructor

public class SecurityConfig { //defines how spring security behave

    private final JwtRequestFilter jwtRequestFilter;
    private final UserDetailsService userDetailsService;
    private static final String PRODUCTS_URL = "/api/v1/products/**";
    private static final String CATEGORIES_URL = "/api/v1/categories/**";
    private static final String ROLE_ADMIN = "ADMIN";

    @Value("${client.url}")
    private String clientAppUrl;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        /*security filter chain is a series of filters that intercept incoming HTTP requests and
         * outgoing responses to enforce security measures.Ensures that only authorized users can
         * access protected resources */
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(auth -> auth
                        // public endpoints
                        .requestMatchers("/api/v1/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET, PRODUCTS_URL,
                                CATEGORIES_URL,
                                "/api/v1/reviews/**",
                                "/api/v1/coupons/validate").permitAll() //todo check this coupon thing

//                        customer endpoints
                        .requestMatchers(
                                "/api/v1/cart/**",
                                "/api/v1/wishlist/**",
                                "/api/v1/orders/**").hasRole("CUSTOMER")
                                .requestMatchers(HttpMethod.POST, "/api/v1/reviews/**").hasRole("CUSTOMER")

//                        admin endpoints
                                .requestMatchers("/api/v1/admin/**").hasRole(ROLE_ADMIN)
                                .requestMatchers(HttpMethod.POST, PRODUCTS_URL,
                                        CATEGORIES_URL).hasRole(ROLE_ADMIN)
                                .requestMatchers(HttpMethod.PUT, PRODUCTS_URL,
                                        CATEGORIES_URL).hasRole(ROLE_ADMIN)
                                .requestMatchers(HttpMethod.DELETE, PRODUCTS_URL,
                                        CATEGORIES_URL).hasRole(ROLE_ADMIN)

                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS) //dont maintain server-side login session cz client sends JWT on each req
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class); /*Put JWT filter into Spring Security's filter
                                                                             chain before the username/password authentication filter*/

        return http.build();

    }

    @Bean /* tells Spring: "Run this method on startup, take the obj it returns
    (new BCryptPasswordEncoder()), and keep it in your managed container under the type PasswordEncoder."*/
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }


    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(clientAppUrl));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        configuration.setExposedHeaders(List.of("Authorization"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

}



