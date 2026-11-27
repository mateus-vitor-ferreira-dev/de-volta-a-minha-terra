package br.com.devoltaaminhaterra.chat

import org.springframework.data.jpa.repository.JpaRepository

interface MensagemViagemRepository : JpaRepository<MensagemViagem, Long>
