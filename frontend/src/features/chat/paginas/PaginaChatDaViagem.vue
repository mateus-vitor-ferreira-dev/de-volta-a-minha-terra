<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, ref, useTemplateRef } from 'vue'
import { RouterLink } from 'vue-router'

import AvatarDaPessoa from '@/components/ui/AvatarDaPessoa.vue'
import BotaoPrincipal from '@/components/ui/BotaoPrincipal.vue'
import CabecalhoDaTela from '@/components/ui/CabecalhoDaTela.vue'
import PlacaDaRota from '@/components/ui/PlacaDaRota.vue'
import AvisoDoFormulario from '@/features/autenticacao/componentes/AvisoDoFormulario.vue'
import { useSessao } from '@/features/autenticacao/composables/useSessao'
import { buscarViagem, type Viagem } from '@/features/viagens/api'
import { ErroDaApi } from '@/lib/api'
import { formatarHora, formatarPartida } from '@/lib/utils/data'

import {
  buscarMensagensDaViagem,
  enviarMensagemNaViagem,
  MENSAGEM_MAXIMO,
  type MensagemDoChat,
} from '../api'

/**
 * Chat interno da viagem (RF17): reúne o motorista e os passageiros com reserva confirmada para
 * combinar detalhes do embarque sem sair do app. Atualiza automaticamente a cada 5 segundos.
 */
const props = defineProps<{
  id: string
}>()

const INTERVALO_ATUALIZACAO_MS = 5000

const sessao = useSessao()
const viagem = ref<Viagem | null>(null)
const mensagens = ref<MensagemDoChat[]>([])
const podeEnviar = ref(true)
const carregando = ref(true)
const erroDeAcesso = ref<'sem-acesso' | 'falha' | null>(null)

const texto = ref('')
const enviando = ref(false)
const erroAoEnviar = ref('')
const fimDaLista = useTemplateRef<HTMLElement>('fimDaLista')

let temporizador: ReturnType<typeof setInterval> | undefined

const voltarPara = computed(() => {
  const anterior: unknown = window.history.state?.back
  return typeof anterior === 'string' ? anterior : { name: 'viagem', params: { id: props.id } }
})

const ultimoId = computed(() => mensagens.value.at(-1)?.id)

async function rolarParaOFim() {
  await nextTick()
  fimDaLista.value?.scrollIntoView?.({ block: 'end' })
}

async function carregarInicial() {
  carregando.value = true
  erroDeAcesso.value = null
  try {
    const [chat, dadosViagem] = await Promise.all([
      buscarMensagensDaViagem(props.id),
      buscarViagem(props.id).catch(() => null),
    ])
    mensagens.value = chat.mensagens
    podeEnviar.value = chat.podeEnviar
    viagem.value = dadosViagem
    await rolarParaOFim()
  } catch (falha) {
    erroDeAcesso.value =
      falha instanceof ErroDaApi && (falha.status === 404 || falha.status === 403)
        ? 'sem-acesso'
        : 'falha'
  } finally {
    carregando.value = false
  }
}

async function atualizarMensagens() {
  if (document.hidden || carregando.value || erroDeAcesso.value) return
  try {
    const chat = await buscarMensagensDaViagem(props.id, ultimoId.value)
    podeEnviar.value = chat.podeEnviar
    if (chat.mensagens.length > 0) {
      const idsExistentes = new Set(mensagens.value.map((m) => m.id))
      const novas = chat.mensagens.filter((m) => !idsExistentes.has(m.id))
      if (novas.length > 0) {
        mensagens.value = [...mensagens.value, ...novas]
        await rolarParaOFim()
      }
    }
  } catch {
    // Falha pontual de rede no polling: tenta novamente no próximo ciclo
  }
}

async function enviar() {
  const conteudo = texto.value.trim()
  if (!conteudo || !podeEnviar.value || enviando.value) return
  erroAoEnviar.value = ''
  enviando.value = true
  try {
    const nova = await enviarMensagemNaViagem(props.id, conteudo)
    texto.value = ''
    if (!mensagens.value.some((m) => m.id === nova.id)) {
      mensagens.value = [...mensagens.value, nova]
    }
    await rolarParaOFim()
  } catch (falha) {
    erroAoEnviar.value =
      falha instanceof ErroDaApi
        ? falha.message
        : 'Não foi possível enviar a mensagem agora. Confira sua conexão e tente de novo.'
  } finally {
    enviando.value = false
  }
}

onMounted(async () => {
  await carregarInicial()
  if (!erroDeAcesso.value) {
    temporizador = setInterval(() => {
      void atualizarMensagens()
    }, INTERVALO_ATUALIZACAO_MS)
  }
})

onBeforeUnmount(() => {
  if (temporizador) clearInterval(temporizador)
})
</script>

<template>
  <div class="flex min-h-dvh flex-col bg-neblina">
    <CabecalhoDaTela titulo="Chat da viagem" :voltar-para="voltarPara" />

    <main class="mx-auto flex w-full max-w-md flex-1 flex-col gap-4 px-4 pt-4 pb-6">
      <section v-if="viagem" aria-label="Viagem">
        <PlacaDaRota
          tamanho="compacta"
          :origem="viagem.origem.nome"
          :destino="viagem.destino.nome"
          :partida="formatarPartida(viagem.partidaEm)"
        />
      </section>

      <p v-if="carregando" class="py-10 text-center text-apoio" role="status">
        Carregando mensagens…
      </p>

      <div
        v-else-if="erroDeAcesso === 'sem-acesso'"
        class="grid gap-4 rounded-cartao border border-linha bg-superficie p-5 text-center"
      >
        <h2 class="text-[1.125rem] font-extrabold">Chat indisponível</h2>
        <p class="text-[0.9375rem] text-apoio">
          O chat da viagem fica disponível apenas para o motorista e passageiros com reserva
          confirmada.
        </p>
        <RouterLink :to="{ name: 'viagem', params: { id } }" class="botao-secundario">
          Voltar para a viagem
        </RouterLink>
      </div>

      <AvisoDoFormulario
        v-else-if="erroDeAcesso === 'falha'"
        mensagem="Não foi possível carregar o chat agora. Confira sua conexão e tente de novo."
      />

      <template v-else>
        <section
          class="flex min-h-72 flex-1 flex-col gap-3 rounded-cartao border border-linha bg-superficie p-4"
          aria-label="Mensagens da viagem"
          aria-live="polite"
        >
          <p v-if="mensagens.length === 0" class="my-auto text-center text-[0.9375rem] text-apoio">
            Nenhuma mensagem ainda. Combine o ponto de encontro e o horário com o grupo por aqui.
          </p>

          <ol v-else class="grid gap-3">
            <li
              v-for="mensagem in mensagens"
              :key="mensagem.id"
              class="flex items-end gap-2"
              :class="mensagem.autorId === sessao.usuario?.id ? 'justify-end' : 'justify-start'"
            >
              <AvatarDaPessoa
                v-if="mensagem.autorId !== sessao.usuario?.id"
                :nome="mensagem.autorNome"
                :foto-url="mensagem.autorFotoUrl"
                class="size-8 shrink-0"
              />
              <div
                class="grid max-w-[82%] min-w-0 gap-1 rounded-placa px-3.5 py-2.5"
                :class="
                  mensagem.autorId === sessao.usuario?.id
                    ? 'bg-placa text-white'
                    : 'border border-linha bg-neblina text-tinta'
                "
              >
                <div class="flex flex-wrap items-center gap-1.5 text-[0.75rem]">
                  <span
                    class="font-bold break-words"
                    :class="
                      mensagem.autorId === sessao.usuario?.id ? 'text-white/95' : 'text-tinta'
                    "
                  >
                    {{ mensagem.autorId === sessao.usuario?.id ? 'Você' : mensagem.autorNome }}
                  </span>
                  <span
                    v-if="mensagem.papelAutor === 'MOTORISTA'"
                    class="rounded-full px-2 py-0.5 text-[0.6875rem] font-bold"
                    :class="
                      mensagem.autorId === sessao.usuario?.id
                        ? 'bg-white/20 text-white'
                        : 'bg-placa/15 text-placa-texto'
                    "
                  >
                    Motorista
                  </span>
                </div>
                <p class="text-[0.9375rem] leading-snug break-words whitespace-pre-wrap">
                  {{ mensagem.conteudo }}
                </p>
                <time
                  :datetime="mensagem.criadoEm"
                  class="justify-self-end text-[0.6875rem]"
                  :class="mensagem.autorId === sessao.usuario?.id ? 'text-white/80' : 'text-apoio'"
                >
                  {{ formatarHora(mensagem.criadoEm) }}
                </time>
              </div>
            </li>
          </ol>
          <div ref="fimDaLista" />
        </section>

        <AvisoDoFormulario v-if="erroAoEnviar" :mensagem="erroAoEnviar" />

        <p
          v-if="!podeEnviar"
          role="status"
          class="rounded-placa border border-terra/40 bg-terra/8 px-4 py-3 text-center text-[0.9375rem] font-semibold text-terra"
        >
          Esta viagem foi cancelada e não aceita novas mensagens.
        </p>

        <form v-else class="flex min-w-0 items-end gap-2" @submit.prevent="enviar">
          <label for="mensagem-chat" class="sr-only">Mensagem</label>
          <input
            id="mensagem-chat"
            v-model="texto"
            type="text"
            name="conteudo"
            placeholder="Escreva uma mensagem…"
            autocomplete="off"
            :maxlength="MENSAGEM_MAXIMO"
            class="min-h-12 min-w-0 flex-1 rounded-placa border-2 border-linha bg-superficie px-3.5 text-tinta placeholder:text-apoio focus-visible:border-placa-texto"
          />
          <BotaoPrincipal
            type="submit"
            class="shrink-0 px-4"
            :disabled="!texto.trim() || enviando"
            :carregando="enviando"
            texto-carregando="Enviando…"
          >
            Enviar
          </BotaoPrincipal>
        </form>
      </template>
    </main>
  </div>
</template>
