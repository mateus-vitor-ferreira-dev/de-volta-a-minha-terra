package br.com.devoltaaminhaterra

import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

/** Relógio que o teste avança à mão, para testar prazos (bloqueio de 15 minutos) sem esperar. */
class RelogioAjustavel(
    private var agora: Instant,
) : Clock() {
    fun avancar(duracao: Duration) {
        agora = agora.plus(duracao)
    }

    fun ajustar(instante: Instant) {
        agora = instante
    }

    override fun instant(): Instant = agora

    override fun getZone(): ZoneId = ZoneOffset.UTC

    override fun withZone(zone: ZoneId): Clock = this
}
