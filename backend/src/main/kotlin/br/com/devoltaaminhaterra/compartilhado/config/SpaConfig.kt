package br.com.devoltaaminhaterra.compartilhado.config

import org.springframework.context.annotation.Configuration
import org.springframework.core.io.ClassPathResource
import org.springframework.core.io.Resource
import org.springframework.http.CacheControl
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import org.springframework.web.servlet.resource.PathResourceResolver
import java.time.Duration

/**
 * Serve a SPA (ADR 0005): o build do Vue entra no jar em `static/` e a API e o front ficam na mesma
 * origem sem proxy de terceiros.
 *
 * - `/assets/` tem nome com hash do Vite, então pode ficar em cache por um ano.
 * - Qualquer outro caminho que não seja arquivo existe só no roteador do Vue (`/entrar`, `/cadastro`),
 *   então devolve o `index.html`, sempre revalidado para o navegador pegar a versão nova após o deploy.
 * - `/api/` e `/actuator/` nunca caem no `index.html`: rota inexistente da API continua 404/401 em JSON.
 */
@Configuration
class SpaConfig : WebMvcConfigurer {
    override fun addResourceHandlers(registry: ResourceHandlerRegistry) {
        registry
            .addResourceHandler("/assets/**")
            .addResourceLocations("classpath:/static/assets/")
            .setCacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable())

        registry
            .addResourceHandler("/**")
            .addResourceLocations("classpath:/static/")
            .setCacheControl(CacheControl.noCache())
            .resourceChain(true)
            .addResolver(ArquivoOuIndex())
    }

    private class ArquivoOuIndex : PathResourceResolver() {
        override fun getResource(
            caminho: String,
            local: Resource,
        ): Resource? {
            if (caminho.isNotBlank() && !caminho.endsWith("/")) {
                val arquivo = local.createRelative(caminho)
                if (arquivo.exists() && arquivo.isReadable) return arquivo
            }
            if (caminho.startsWith("api/") || caminho.startsWith("actuator/")) return null
            return ClassPathResource("static/index.html").takeIf { it.exists() }
        }
    }
}
