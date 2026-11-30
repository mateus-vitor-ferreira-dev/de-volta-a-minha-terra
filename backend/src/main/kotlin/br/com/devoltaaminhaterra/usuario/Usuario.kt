package br.com.devoltaaminhaterra.usuario

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Duration
import java.time.Instant

/** Conta de quem usa a plataforma. Motorista e passageiro são papéis do mesmo usuário. */
@Entity
@Table(name = "usuarios")
class Usuario(
    var nome: String,
    var email: String,
    var senhaHash: String,
    var termosAceitosEm: Instant,
    var criadoEm: Instant,
    var atualizadoEm: Instant,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    // Perfil (RF02). WhatsApp e Pix só aparecem para terceiros depois da reserva (RN07)
    var fotoUrl: String? = null

    var whatsapp: String? = null

    var curso: String? = null

    /** Código do IBGE da cidade natal (`cidades.id`). */
    var cidadeNatalId: Long? = null

    /** Código do IBGE da cidade onde a pessoa estuda; com a natal, forma a rota do início. */
    var cidadeEstudoId: Long? = null

    var chavePix: String? = null

    @Enumerated(EnumType.STRING)
    var tipoChavePix: TipoChavePix? = null

    /** Quantos km o carro faz por litro, para a calculadora sugerir o valor justo por passageiro. */
    var consumoKmPorLitro: BigDecimal? = null

    /** Veículo padrão do motorista, preenchido automaticamente ao anunciar uma carona. */
    var veiculoModelo: String? = null

    var veiculoCor: String? = null

    var veiculoPlaca: String? = null

    var tentativasLoginFalhas: Short = 0

    var bloqueadoAte: Instant? = null

    var removidoEm: Instant? = null

    fun estaBloqueado(agora: Instant): Boolean = bloqueadoAte?.isAfter(agora) == true

    /** RNF02: a 5ª senha errada seguida bloqueia a conta por 15 minutos e zera a contagem. */
    fun registrarFalhaDeLogin(agora: Instant) {
        tentativasLoginFalhas++
        if (tentativasLoginFalhas >= MAXIMO_TENTATIVAS_LOGIN) {
            bloqueadoAte = agora.plus(DURACAO_BLOQUEIO)
            tentativasLoginFalhas = 0
        }
        atualizadoEm = agora
    }

    fun registrarLoginComSucesso(agora: Instant) {
        if (tentativasLoginFalhas.toInt() == 0 && bloqueadoAte == null) return
        tentativasLoginFalhas = 0
        bloqueadoAte = null
        atualizadoEm = agora
    }

    companion object {
        const val MAXIMO_TENTATIVAS_LOGIN = 5
        val DURACAO_BLOQUEIO: Duration = Duration.ofMinutes(15)
    }
}
