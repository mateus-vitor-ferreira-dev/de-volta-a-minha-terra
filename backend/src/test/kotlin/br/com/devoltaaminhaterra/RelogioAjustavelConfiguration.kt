package br.com.devoltaaminhaterra

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary
import java.time.Instant

@TestConfiguration(proxyBeanMethods = false)
class RelogioAjustavelConfiguration {
    @Bean
    @Primary
    fun relogioAjustavel(): RelogioAjustavel = RelogioAjustavel(Instant.parse("2026-10-01T12:00:00Z"))
}
