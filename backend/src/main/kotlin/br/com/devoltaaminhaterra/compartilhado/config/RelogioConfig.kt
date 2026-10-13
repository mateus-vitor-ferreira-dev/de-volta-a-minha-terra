package br.com.devoltaaminhaterra.compartilhado.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Clock

/** Relógio único da aplicação, em UTC. Os testes trocam por um relógio que eles controlam. */
@Configuration
class RelogioConfig {
    @Bean
    fun relogio(): Clock = Clock.systemUTC()
}
