<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'

import AvatarDaPessoa from '@/components/ui/AvatarDaPessoa.vue'
import BotaoPrincipal from '@/components/ui/BotaoPrincipal.vue'
import CabecalhoDaTela from '@/components/ui/CabecalhoDaTela.vue'
import AvisoDoFormulario from '@/features/autenticacao/componentes/AvisoDoFormulario.vue'
import { ErroDaApi } from '@/lib/api'
import { formatarDia, formatarPartida } from '@/lib/utils/data'

import {
  COMENTARIO_MAXIMO,
  criarAvaliacao,
  formatarMedia,
  listarAvaliacoesPendentes,
  listarMinhasAvaliacoesRecebidas,
  type AvaliacaoPendente,
  type AvaliacoesDoUsuario,
} from '../api'
import EstrelasAvaliacao from '../componentes/EstrelasAvaliacao.vue'

/**
 * Avaliações pós-viagem (RF16): lista motoristas e passageiros de viagens já realizadas que ainda
 * podem ser avaliados e exibe a média e os comentários recebidos pelo usuário logado.
 */
const pendentes = ref<AvaliacaoPendente[] | null>(null)
const recebidas = ref<AvaliacoesDoUsuario | null>(null)
const erro = ref('')
const avisoSucesso = ref('')
const enviandoChave = ref<string | null>(null)

const notas = reactive<Record<string, number>>({})
const comentarios = reactive<Record<string, string>>({})

function chaveDaPendencia(item: AvaliacaoPendente): string {
  return `${item.viagemId}-${item.avaliadoId}`
}

async function carregar() {
  erro.value = ''
  try {
    const [listaPendentes, minhasRecebidas] = await Promise.all([
      listarAvaliacoesPendentes(),
      listarMinhasAvaliacoesRecebidas(),
    ])
    pendentes.value = listaPendentes
    recebidas.value = minhasRecebidas
    for (const item of listaPendentes) {
      const chave = chaveDaPendencia(item)
      if (!notas[chave]) notas[chave] = 5
      if (comentarios[chave] === undefined) comentarios[chave] = ''
    }
  } catch {
    erro.value =
      'Não foi possível carregar suas avaliações agora. Confira sua conexão e tente de novo.'
  }
}

async function enviar(item: AvaliacaoPendente) {
  const chave = chaveDaPendencia(item)
  const nota = notas[chave] ?? 5
  enviandoChave.value = chave
  erro.value = ''
  avisoSucesso.value = ''
  try {
    await criarAvaliacao(item.viagemId, {
      avaliadoId: item.avaliadoId,
      nota,
      comentario: comentarios[chave]?.trim() || undefined,
    })
    pendentes.value = (pendentes.value ?? []).filter((p) => chaveDaPendencia(p) !== chave)
    avisoSucesso.value = `Avaliação de ${item.avaliadoNome} enviada com sucesso.`
  } catch (falha) {
    erro.value =
      falha instanceof ErroDaApi
        ? falha.message
        : 'Não foi possível enviar a avaliação agora. Tente novamente.'
  } finally {
    enviandoChave.value = null
  }
}

onMounted(carregar)
</script>

<template>
  <div class="min-h-dvh bg-neblina">
    <CabecalhoDaTela titulo="Avaliações" :voltar-para="{ name: 'inicio' }" />

    <main
      class="mx-auto grid w-full max-w-md gap-6 px-4 pt-6 pb-[max(3rem,env(safe-area-inset-bottom))]"
    >
      <AvisoDoFormulario v-if="erro" :mensagem="erro" />

      <p
        v-if="avisoSucesso"
        role="status"
        class="rounded-placa border-2 border-placa-texto/40 bg-placa-texto/8 px-4 py-3 text-[0.9375rem] font-semibold text-placa-texto"
      >
        {{ avisoSucesso }}
      </p>

      <p v-if="pendentes === null && !erro" class="text-center text-apoio" role="status">
        Carregando avaliações…
      </p>

      <template v-else-if="pendentes !== null">
        <section class="grid gap-3" aria-labelledby="titulo-pendentes">
          <h2 id="titulo-pendentes" class="text-[1.125rem] font-extrabold">Avaliações pendentes</h2>

          <p
            v-if="pendentes.length === 0"
            class="rounded-cartao border border-linha bg-superficie p-4 text-[0.9375rem] text-apoio"
          >
            Você não tem avaliações pendentes no momento. Após uma carona acontecer, você poderá
            avaliar quem viajou com você por aqui.
          </p>

          <ul v-else class="grid gap-4">
            <li
              v-for="item in pendentes"
              :key="chaveDaPendencia(item)"
              class="grid gap-3 rounded-cartao border border-linha bg-superficie p-4"
            >
              <div class="flex items-center gap-3">
                <AvatarDaPessoa
                  :nome="item.avaliadoNome"
                  :foto-url="item.avaliadoFotoUrl"
                  class="size-12 shrink-0"
                />
                <div class="grid min-w-0 gap-0.5">
                  <p class="font-extrabold break-words">{{ item.avaliadoNome }}</p>
                  <p class="text-[0.8125rem] font-semibold text-placa-texto">
                    {{ item.papelAvaliado === 'MOTORISTA' ? 'Motorista' : 'Passageiro' }}
                  </p>
                  <p class="text-[0.875rem] text-apoio">
                    {{ item.origem.nome }} → {{ item.destino.nome }} ·
                    {{ formatarPartida(item.partidaEm) }}
                  </p>
                </div>
              </div>

              <form class="grid gap-3" @submit.prevent="enviar(item)">
                <div class="grid gap-1">
                  <span class="text-[0.875rem] font-bold">Sua nota</span>
                  <EstrelasAvaliacao
                    :model-value="notas[chaveDaPendencia(item)] ?? 5"
                    :rotulo="`Nota para ${item.avaliadoNome}`"
                    @update:model-value="notas[chaveDaPendencia(item)] = $event"
                  />
                </div>

                <label class="grid gap-1 text-[0.875rem] font-bold">
                  Comentário (opcional)
                  <textarea
                    v-model="comentarios[chaveDaPendencia(item)]"
                    rows="2"
                    :maxlength="COMENTARIO_MAXIMO"
                    placeholder="Como foi a pontualidade e a viagem?"
                    class="w-full rounded-placa border-2 border-linha bg-neblina p-3 text-[0.9375rem] font-normal text-tinta placeholder:text-apoio focus-visible:border-placa-texto"
                  />
                </label>

                <BotaoPrincipal
                  type="submit"
                  class="w-full"
                  :carregando="enviandoChave === chaveDaPendencia(item)"
                  texto-carregando="Enviando…"
                >
                  Enviar avaliação
                </BotaoPrincipal>
              </form>
            </li>
          </ul>
        </section>

        <section v-if="recebidas" class="grid gap-3" aria-labelledby="titulo-recebidas">
          <div class="flex flex-wrap items-baseline justify-between gap-2">
            <h2 id="titulo-recebidas" class="text-[1.125rem] font-extrabold">
              Avaliações que você recebeu
            </h2>
            <p v-if="recebidas.media !== null" class="text-[0.9375rem] font-bold text-placa-texto">
              ★ {{ formatarMedia(recebidas.media) }} · {{ recebidas.total }}
              {{ recebidas.total === 1 ? 'avaliação' : 'avaliações' }}
            </p>
          </div>

          <p
            v-if="recebidas.avaliacoes.length === 0"
            class="rounded-cartao border border-linha bg-superficie p-4 text-[0.9375rem] text-apoio"
          >
            Você ainda não recebeu avaliações.
          </p>

          <ul v-else class="grid gap-3">
            <li
              v-for="avaliacao in recebidas.avaliacoes"
              :key="avaliacao.id"
              class="grid gap-2 rounded-cartao border border-linha bg-superficie p-4"
            >
              <div class="flex items-center justify-between gap-2">
                <div class="flex min-w-0 items-center gap-2.5">
                  <AvatarDaPessoa
                    :nome="avaliacao.avaliadorNome"
                    :foto-url="avaliacao.avaliadorFotoUrl"
                    class="size-9 shrink-0"
                  />
                  <p class="min-w-0 font-bold break-words">{{ avaliacao.avaliadorNome }}</p>
                </div>
                <EstrelasAvaliacao :model-value="avaliacao.nota" somente-leitura />
              </div>
              <p v-if="avaliacao.comentario" class="text-[0.9375rem] break-words text-tinta">
                {{ avaliacao.comentario }}
              </p>
              <p class="text-[0.8125rem] text-apoio">{{ formatarDia(avaliacao.criadoEm) }}</p>
            </li>
          </ul>
        </section>
      </template>
    </main>
  </div>
</template>
