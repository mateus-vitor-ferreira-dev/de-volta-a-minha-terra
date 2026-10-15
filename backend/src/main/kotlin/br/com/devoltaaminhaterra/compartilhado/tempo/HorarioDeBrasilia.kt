package br.com.devoltaaminhaterra.compartilhado.tempo

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Único ponto que conhece o fuso da aplicação. Quem usa digita data e hora no horário de Brasília;
 * o banco guarda o instante em UTC (padrões do projeto, 11.3).
 */
object HorarioDeBrasilia {
    val FUSO: ZoneId = ZoneId.of("America/Sao_Paulo")

    /** Data e hora digitadas por quem usa, convertidas no instante (UTC) que vai para o banco. */
    fun paraInstante(
        data: LocalDate,
        hora: LocalTime,
    ): Instant = ZonedDateTime.of(data, hora, FUSO).toInstant()

    /** A data de hoje em Brasília, que pode ser diferente da data em UTC à noite. */
    fun hoje(agora: Instant): LocalDate = agora.atZone(FUSO).toLocalDate()
}
