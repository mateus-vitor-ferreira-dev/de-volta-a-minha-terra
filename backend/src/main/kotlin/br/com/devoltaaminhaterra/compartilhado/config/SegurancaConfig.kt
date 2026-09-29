package br.com.devoltaaminhaterra.compartilhado.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.web.SecurityFilterChain

/**
 * Configuração inicial de segurança: só o health check é público.
 * Cadastro, login e CSRF (RF01, RNF02) entram na feature/rf01-cadastro-e-login-de-usuarios.
 */
@Configuration
class SegurancaConfig {
    @Bean
    fun filtroDeSeguranca(http: HttpSecurity): SecurityFilterChain =
        http
            .authorizeHttpRequests {
                it.requestMatchers("/actuator/health").permitAll()
                it.anyRequest().authenticated()
            }.build()
}
