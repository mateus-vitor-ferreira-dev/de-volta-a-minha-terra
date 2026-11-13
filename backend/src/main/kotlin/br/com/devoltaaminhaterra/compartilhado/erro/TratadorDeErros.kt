package br.com.devoltaaminhaterra.compartilhado.erro

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.servlet.resource.NoResourceFoundException

/** Converte as exceções dos controllers no formato único de erro da API. */
@RestControllerAdvice
class TratadorDeErros {
    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(ErroDeNegocio::class)
    fun tratarErroDeNegocio(erro: ErroDeNegocio): ResponseEntity<ErroResposta> =
        ResponseEntity.status(erro.status).body(ErroResposta(erro.codigo, erro.message, erro.campos))

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun tratarDadosInvalidos(erro: MethodArgumentNotValidException): ResponseEntity<ErroResposta> {
        val campos =
            erro.bindingResult.fieldErrors
                .groupBy { it.field }
                .mapValues { (_, errosDoCampo) -> errosDoCampo.first().defaultMessage ?: "Valor inválido" }
        val resposta = ErroResposta("DADOS_INVALIDOS", "Confira os campos destacados", campos)
        return ResponseEntity.badRequest().body(resposta)
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun tratarCorpoIlegivel(): ResponseEntity<ErroResposta> =
        ResponseEntity.badRequest().body(ErroResposta("CORPO_INVALIDO", "O corpo da requisição não é um JSON válido"))

    /** Parâmetro de caminho ou de consulta com tipo errado, como `/api/viagens/abc`. */
    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun tratarParametroInvalido(erro: MethodArgumentTypeMismatchException): ResponseEntity<ErroResposta> =
        ResponseEntity
            .badRequest()
            .body(ErroResposta("DADOS_INVALIDOS", "Valor inválido no parâmetro ${erro.name}"))

    /** Parâmetro de consulta obrigatório que não veio, como `/api/cidades/distancia?origem=1`. */
    @ExceptionHandler(MissingServletRequestParameterException::class)
    fun tratarParametroAusente(erro: MissingServletRequestParameterException): ResponseEntity<ErroResposta> =
        ResponseEntity
            .badRequest()
            .body(ErroResposta("DADOS_INVALIDOS", "Informe o parâmetro ${erro.parameterName}"))

    @ExceptionHandler(NoResourceFoundException::class)
    fun tratarRotaInexistente(): ResponseEntity<ErroResposta> =
        ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErroResposta("NAO_ENCONTRADO", "Rota não encontrada"))

    @ExceptionHandler(HttpRequestMethodNotSupportedException::class)
    fun tratarMetodoNaoSuportado(): ResponseEntity<ErroResposta> =
        ResponseEntity
            .status(HttpStatus.METHOD_NOT_ALLOWED)
            .body(ErroResposta("METODO_NAO_PERMITIDO", "Método não permitido nesta rota"))

    @ExceptionHandler(Exception::class)
    fun tratarErroInesperado(erro: Exception): ResponseEntity<ErroResposta> {
        log.error("Erro inesperado", erro)
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ErroResposta("ERRO_INTERNO", "Algo deu errado. Tente novamente em instantes"))
    }
}
