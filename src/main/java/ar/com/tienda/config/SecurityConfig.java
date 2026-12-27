package ar.com.tienda.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomLoginFailureHandler customLoginFailureHandler;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/catalogo", "/producto/**",
                                "/registro", "/registro-vendedor",
                                "/olvide-password", "/reset-password",
                                "/uploads/**", "/planes",
                                "/terminos", "/privacidad", "/403",
                                "/css/**", "/js/**", "/img/**", "/webjars/**",
                                "/error", "/error/**").permitAll()
                        .requestMatchers("/t/*/carrito/**", "/t/*/checkout/**",
                                "/t/*/mis-pedidos", "/t/*/pedido/**").authenticated()
                        .requestMatchers("/t/**").permitAll()
                        .requestMatchers("/panel/**").hasRole("VENDEDOR")
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/carrito/**", "/checkout/**",
                                "/mis-pedidos", "/pedido/**").authenticated()
                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex.accessDeniedPage("/403"))
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")   // explícito
                        .failureHandler(customLoginFailureHandler)
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/")
                        .permitAll()
                );
        return http.build();
    }
}