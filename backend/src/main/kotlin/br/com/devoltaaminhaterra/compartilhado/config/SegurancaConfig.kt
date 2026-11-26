package br.com.devoltaaminhaterra.compartilhado.config

import br.com.devoltaaminhaterra.compartilhado.erro.ErroResposta
import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.context.HttpSessionSecurityContextRepository
import org.springframework.security.web.context.SecurityContextRepository
import org.springframework.security.web.csrf.CookieCsrfTokenRepository
import org.springframework.security.web.csrf.CsrfException
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler
import tools.jackson.databind.ObjectMapper

/**
 * Segurança da API (ADR 0002): sessão em cookie guardada no banco e CSRF por cookie + cabeçalho.
 *
 * - Login e logout são rotas comuns (`SessaoController`), não o formulário do Spring Security.
 * - Toda requisição que altera algo (POST, PATCH, DELETE) precisa do cabeçalho `X-XSRF-TOKEN` com
 *   o valor do cookie `XSRF-TOKEN`, que `GET /api/csrf` entrega. Vale também para cadastro e login.
 * - Erros de segurança saem no formato único da API, sem redirecionar para página de login.
 */
@Configuration
class SegurancaConfig(
    private val objectMapper: ObjectMapper,
) {
    @Bean
    fun filtroDeSeguranca(
        http: HttpSecurity,
        repositorioDoContexto: SecurityContextRepository,
    ): SecurityFilterChain =
        http
            .authorizeHttpRequests {
                it.requestMatchers("/actuator/health", "/actuator/info").permitAll()
                it
                    .requestMatchers(
                        HttpMethod.GET,
                        "/api/csrf",
                        "/api/cidades",
                        "/api/faculdades",
                        "/api/verificacoes-universitarias/faculdades",
                    ).permitAll()
                it
                    .requestMatchers(
                        HttpMethod.POST,
                        "/api/usuarios",
                        "/api/sessoes",
                        "/api/verificacoes-universitarias/confirmacao",
                    ).permitAll()
                // Busca e resumo da viagem são públicos (link compartilhado no grupo); "minhas" vem
                // antes porque exige login
                it
                    .requestMatchers(
                        HttpMethod.GET,
                        "/api/viagens/minhas",
                        "/api/viagens-recorrentes/minhas",
                        "/api/vagas-cativas/minhas",
                    ).authenticated()
                it
                    .requestMatchers(
                        HttpMethod.GET,
                        "/api/viagens",
                        "/api/viagens/{id}",
                        "/api/viagens-recorrentes/{id}",
                    ).permitAll()
                it.requestMatchers("/error").permitAll()
                it.requestMatchers("/api/**", "/actuator/**").authenticated()
                // Fora da API, só a SPA (SpaConfig): páginas e arquivos estáticos são públicos
                it.requestMatchers(HttpMethod.GET, "/**").permitAll()
                it.requestMatchers(HttpMethod.HEAD, "/**").permitAll()
                it.anyRequest().denyAll()
            }.csrf {
                it.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                // Token puro, sem a máscara contra BREACH: o front lê o cookie e devolve o mesmo valor no cabeçalho
                it.csrfTokenRequestHandler(CsrfTokenRequestAttributeHandler())
            }.securityContext { it.securityContextRepository(repositorioDoContexto) }
            .exceptionHandling {
                it.authenticationEntryPoint { _, resposta, _ ->
                    escreverErro(resposta, HttpStatus.UNAUTHORIZED, "NAO_AUTENTICADO", "Faça login para continuar")
                }
                it.accessDeniedHandler { _, resposta, erro ->
                    if (erro is CsrfException) {
                        escreverErro(
                            resposta,
                            HttpStatus.FORBIDDEN,
                            "CSRF_INVALIDO",
                            "Token CSRF ausente ou inválido. Chame GET /api/csrf e envie o cabeçalho X-XSRF-TOKEN",
                        )
                    } else {
                        escreverErro(
                            resposta,
                            HttpStatus.FORBIDDEN,
                            "ACESSO_NEGADO",
                            "Você não tem acesso a este recurso",
                        )
                    }
                }
            }.build()

    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder(12)

    @Bean
    fun repositorioDoContexto(): SecurityContextRepository = HttpSessionSecurityContextRepository()

    private fun escreverErro(
        resposta: HttpServletResponse,
        status: HttpStatus,
        codigo: String,
        mensagem: String,
    ) {
        resposta.status = status.value()
        resposta.contentType = MediaType.APPLICATION_JSON_VALUE
        resposta.characterEncoding = "UTF-8"
        objectMapper.writeValue(resposta.writer, ErroResposta(codigo, mensagem))
    }
}
