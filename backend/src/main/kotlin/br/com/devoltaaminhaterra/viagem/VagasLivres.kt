package br.com.devoltaaminhaterra.viagem

/**
 * Único lugar que calcula as vagas livres (glossário: calculadas, nunca gravadas): as vagas totais
 * da viagem `v` menos as das reservas confirmadas. Cancelada e removida liberam a vaga (RN06).
 * Usa o índice `idx_reservas_viagem_id`.
 */
object VagasLivres {
    const val SQL =
        "(v.vagas_total - coalesce((select sum(r.vagas) from reservas r " +
            "where r.viagem_id = v.id and r.status = 'CONFIRMADA'), 0))"
}
