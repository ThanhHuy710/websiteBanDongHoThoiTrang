package com.stu.edu.vn.Backend.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.http.HttpMethod;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
//file cấu hình security cho phép các enpoint đi qua
public class SecurityConfig {

    private static final String[] SWAGGER_WHITELIST = {
            "/swagger-ui/**",       // Swagger UI static resources
            "/v3/api-docs/**",      // OpenAPI JSON / YAML descriptor
            "/swagger-ui.html"      // Swagger UI entry-point redirect
    };

    private static final String[] PUBLIC_GET_ENDPOINTS = {
            "/v1/products/**",
            "/v1/blogs/**",
            "/v1/brands/**",
            "/v1/watch-types/**",
            "/v1/styles/**",
            "/v1/strap-materials/**",
            "/v1/glass-materials/**",
            "/v1/movement-types/**",
            "/v1/dial-shapes/**",
            "/v1/origins/**",
            "/v1/categories/**",
            "/v1/customer-ranks/**",
            "/v1/reviews/**",
            "/v1/payment/vnpay/**"
    };

    private static final String[] PUBLIC_POST_ENDPOINTS = {
            "/v1/auth/login",
            "/v1/auth/register",
            "/v1/auth/refresh",
            "/v1/auth/logout",
            "/v1/auth/forgot-password",
            "/v1/chat"
    };

    private static final String[] ADMIN_WRITE_ENDPOINTS = {
            "/v1/products/**",
            "/v1/blogs/**",
            "/v1/brands/**",
            "/v1/watch-types/**",
            "/v1/styles/**",
            "/v1/strap-materials/**",
            "/v1/glass-materials/**",
            "/v1/movement-types/**",
            "/v1/dial-shapes/**",
            "/v1/origins/**",
            "/v1/categories/**",
            "/v1/customer-ranks/**",
            "/v1/discounts/**",
            "/v1/suppliers/**"
    };

    private static final String[] INVENTORY_OPERATIONS_ENDPOINTS = {
            "/v1/import-tickets/**",
            "/v1/transfers/**",
            "/v1/warehouses/**"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        httpSecurity
                //cho phép cấu hình CORS
                .cors(org.springframework.security.config.Customizer.withDefaults())
                //token do form trả về disable vì đang dùng token keycloak
                .csrf(AbstractHttpConfigurer::disable)
                //Backend không giữ session đăng nhập của user(STATELESS)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                //quyền truy cập endpoint.
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(SWAGGER_WHITELIST).permitAll()
                        .requestMatchers(HttpMethod.POST, ADMIN_WRITE_ENDPOINTS).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, ADMIN_WRITE_ENDPOINTS).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, ADMIN_WRITE_ENDPOINTS).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, ADMIN_WRITE_ENDPOINTS).hasRole("ADMIN")
                        .requestMatchers(INVENTORY_OPERATIONS_ENDPOINTS).hasAnyRole("ADMIN", "STAFF")
                        .requestMatchers("/v1/statistics/**").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.GET, PUBLIC_GET_ENDPOINTS).permitAll()
                        .requestMatchers(PUBLIC_POST_ENDPOINTS).permitAll()
                        .anyRequest().authenticated()
                )
                //Backend này là một Resource Server và authentication sử dụng JWT.
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(
                jwtConfigurer -> jwtConfigurer.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                .authenticationEntryPoint(new JwtAuthenticationEntryPoint()));

        return httpSecurity.build();
    }
    //keycloak realms->roles mà spring cần ROLE_NAME nên cần convert
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter(){
        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(new CustomAuthoritiesConverter());

        return jwtAuthenticationConverter;
    }
}
