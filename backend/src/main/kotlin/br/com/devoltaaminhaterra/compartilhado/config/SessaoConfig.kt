package br.com.devoltaaminhaterra.compartilhado.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.session.web.http.CookieSerializer
import org.springframework.session.web.http.DefaultCookieSerializer

/**
 * Cookie `SESSION` (ADR 0002): `HttpOnly` e `SameSite=Lax`. O `Secure` fica automático: ligado quando a
 * requisição chega por HTTPS (produção, atrás do proxy), desligado em http://localhost.
 *
 * Declarado aqui, e não no `application.yml`, para valer igual no servidor e nos testes com MockMvc.
 */
@Configuration
class SessaoConfig {
    @Bean
    fun formatoDoCookieDeSessao(): CookieSerializer =
        DefaultCookieSerializer().apply {
            setCookieName("SESSION")
            setUseHttpOnlyCookie(true)
            setSameSite("Lax")
        }
}
