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
    private final CustomAuthenticationSuccessHandler customAuthenticationSuccessHandler;
    private final CustomLogoutSuccessHandler customLogoutSuccessHandler;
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
                        .loginProcessingUrl("/login")
                        .failureHandler(customLoginFailureHandler)
                        .successHandler(customAuthenticationSuccessHandler)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessHandler(customLogoutSuccessHandler)
                        .permitAll()
                );
        return http.build();
    }
}