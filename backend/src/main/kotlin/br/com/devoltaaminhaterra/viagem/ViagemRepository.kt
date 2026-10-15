package br.com.devoltaaminhaterra.viagem

import org.springframework.data.jpa.repository.JpaRepository

interface ViagemRepository : JpaRepository<Viagem, Long>
