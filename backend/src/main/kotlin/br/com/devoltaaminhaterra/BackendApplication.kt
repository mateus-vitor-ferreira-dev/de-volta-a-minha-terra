package br.com.devoltaaminhaterra

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration

// Sem o usuário "user" com senha gerada no log: o login é o SessaoController, contra a tabela usuarios
@SpringBootApplication(exclude = [UserDetailsServiceAutoConfiguration::class])
class BackendApplication

fun main(args: Array<String>) {
    runApplication<BackendApplication>(*args)
}
