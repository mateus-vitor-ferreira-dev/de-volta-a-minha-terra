package br.com.devoltaaminhaterra.compartilhado.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpStatus
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.HttpStatusEntryPoint

/**
 * Configuração inicial de segurança: só o health check é público.
 *
 * É uma API JSON: requisição sem sessão recebe 401, sem redirecionar para página de login
 * nem guardar a requisição na sessão. Cadastro, login e CSRF (RF01, RNF02) entram na
 * feature/rf01-cadastro-e-login-de-usuarios.
 */
@Configuration
class SegurancaConfig {
    @Bean
    fun filtroDeSeguranca(http: HttpSecurity): SecurityFilterChain =
        http
            .authorizeHttpRequests {
                it.requestMatchers("/actuator/health").permitAll()
                it.anyRequest().authenticated()
            }.exceptionHandling { it.authenticationEntryPoint(HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)) }
            .requestCache { it.disable() }
            .build()
}
