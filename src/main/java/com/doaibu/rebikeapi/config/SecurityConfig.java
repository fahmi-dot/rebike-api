package com.doaibu.rebikeapi.config;

import com.doaibu.rebikeapi.constant.Endpoint;
import com.doaibu.rebikeapi.security.CustomOAuth2AuthenticationSuccessHandler;
import com.doaibu.rebikeapi.security.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    private final UserDetailsService userDetailsService;
    private final JwtAuthFilter jwtAuthFilter;
    private final CustomOAuth2AuthenticationSuccessHandler oauth2SuccessHandler;
    private final PasswordEncoder passwordEncoder;

    @Value("#{'${cors.allowed-origins}'.split(',')}")
    private List<String> allowedOrigins;

    private static final String[] SWAGGER_WHITELIST = {
            "/swagger-ui.html",
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/swagger-resources/**",
            "/webjars/**"
    };

    @Bean
    public SecurityFilterChain config(HttpSecurity http) throws Exception {
        return http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(authorizeRequests -> {
                    authorizeRequests
                            .requestMatchers(SWAGGER_WHITELIST).permitAll()
                            .requestMatchers(Endpoint.AUTH + "/**", "/login/oauth2/**", "/oauth2/**").permitAll()
                            .requestMatchers(Endpoint.API + "/callback/**").permitAll()
                            .requestMatchers(HttpMethod.GET, Endpoint.PUBLIC + "/**").permitAll()
                            .requestMatchers(HttpMethod.POST, Endpoint.PUBLIC + "/**").permitAll()

                            .requestMatchers(Endpoint.USER + "/**").hasAnyRole("PARTNER", "ADMIN", "CUSTOMER")
                            .requestMatchers(Endpoint.PARTNER + "/**").hasRole("PARTNER")
                            .requestMatchers(Endpoint.ADMIN + "/settings/**").hasRole("ADMIN")
                            .requestMatchers(Endpoint.ADMIN + "/**").hasRole("ADMIN")
                            .requestMatchers(Endpoint.CUSTOMER + "/**").hasRole("CUSTOMER")

                            .anyRequest().authenticated();
                })
                .oauth2Login(oauth -> {
                    oauth.successHandler(oauth2SuccessHandler);
                })
                .authenticationProvider(authenticationProvider())
                .addFilterAfter(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(allowedOrigins);
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "x-auth-token"));
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder);
        return authProvider;
    }
}
