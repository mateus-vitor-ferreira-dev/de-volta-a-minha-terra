package br.com.devoltaaminhaterra.usuario

import br.com.devoltaaminhaterra.cidade.CidadeResposta
import br.com.devoltaaminhaterra.verificacao.SeloUniversitario
import java.math.BigDecimal

/**
 * Perfil completo do próprio usuário (RF02). Traz WhatsApp e chave Pix porque quem lê é o dono;
 * para os outros, esses dados só aparecem depois da reserva (RN07).
 */
data class PerfilResposta(
    val id: Long,
    val nome: String,
    val email: String,
    val fotoUrl: String?,
    val whatsapp: String?,
    val curso: String?,
    val cidadeNatal: CidadeResposta?,
    /** Com a cidade natal, forma a rota que o início mostra */
    val cidadeEstudo: CidadeResposta?,
    val chavePix: String?,
    /** `null` em chave antiga, gravada antes de o perfil pedir o tipo */
    val tipoChavePix: TipoChavePix?,
    /** Km por litro do carro; preenche a calculadora de divisão de custos ao anunciar */
    val consumoKmPorLitro: BigDecimal?,
    val veiculoModelo: String?,
    val veiculoCor: String?,
    val veiculoPlaca: String?,
    val verificacaoUniversitaria: SeloUniversitario?,
) {
    companion object {
        fun de(
            usuario: Usuario,
            cidadeNatal: CidadeResposta?,
            cidadeEstudo: CidadeResposta?,
            verificacaoUniversitaria: SeloUniversitario?,
        ) = PerfilResposta(
            id = usuario.id!!,
            nome = usuario.nome,
            email = usuario.email,
            fotoUrl = usuario.fotoUrl,
            whatsapp = usuario.whatsapp,
            curso = usuario.curso,
            cidadeNatal = cidadeNatal,
            cidadeEstudo = cidadeEstudo,
            chavePix = usuario.chavePix,
            tipoChavePix = usuario.tipoChavePix,
            consumoKmPorLitro = usuario.consumoKmPorLitro,
            veiculoModelo = usuario.veiculoModelo,
            veiculoCor = usuario.veiculoCor,
            veiculoPlaca = usuario.veiculoPlaca,
            verificacaoUniversitaria = verificacaoUniversitaria,
        )
    }
}
