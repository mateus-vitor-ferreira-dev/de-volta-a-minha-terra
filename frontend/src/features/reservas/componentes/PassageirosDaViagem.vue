<script setup lang="ts">
import { onMounted, ref, useTemplateRef } from 'vue'

import AvatarDaPessoa from '@/components/ui/AvatarDaPessoa.vue'
import ConfirmarAcao from '@/components/ui/ConfirmarAcao.vue'
import AvisoDoFormulario from '@/features/autenticacao/componentes/AvisoDoFormulario.vue'
import type { Viagem } from '@/features/viagens/api'
import { descreverVagas } from '@/features/viagens/formatacao'
import { ErroDaApi } from '@/lib/api'

import { listarPassageiros, removerPassageiro, type PassageiroDaViagem } from '../api'
import { mensagemParaOPassageiro } from '../mensagens'
import ChamarNoWhatsApp from './ChamarNoWhatsApp.vue'
import SeloUniversitarioBadge from '@/features/verificacao/componentes/SeloUniversitario.vue'

/**
 * Passageiros confirmados que o motorista vê na própria viagem: nome, foto, vagas e o WhatsApp de
 * cada um para combinar o ponto de encontro. Só o motorista recebe esta lista.
 */
const props = defineProps<{
  viagem: Viagem
  /** Viagem cancelada ou que já partiu: a lista fica, mas ninguém mais é removido */
  somenteLeitura?: boolean
}>()

const emit = defineEmits<{
  /** Uma vaga voltou a ficar livre */
  'passageiro-removido': []
}>()

const passageiros = ref<PassageiroDaViagem[] | null>(null)
const falhou = ref(false)

const confirmacao = useTemplateRef<InstanceType<typeof ConfirmarAcao>>('confirmacao')
const aRemover = ref<PassageiroDaViagem | null>(null)
const removendo = ref(false)
const erroAoRemover = ref('')

function pedirParaRemover(item: PassageiroDaViagem) {
  aRemover.value = item
  erroAoRemover.value = ''
  confirmacao.value?.abrir()
}

async function remover() {
  const item = aRemover.value
  if (!item || !passageiros.value) return
  removendo.value = true
  try {
    await removerPassageiro(props.viagem.id, item.reservaId)
    passageiros.value = passageiros.value.filter((p) => p.reservaId !== item.reservaId)
    aRemover.value = null
    emit('passageiro-removido')
  } catch (falha) {
    erroAoRemover.value =
      falha instanceof ErroDaApi
        ? falha.message
        : 'Não foi possível remover agora. Confira sua conexão e tente de novo.'
  } finally {
    removendo.value = false
    confirmacao.value?.fechar()
  }
}

onMounted(async () => {
  try {
    passageiros.value = await listarPassageiros(props.viagem.id)
  } catch {
    falhou.value = true
  }
})
</script>

<template>
  <section class="grid gap-3" aria-labelledby="titulo-passageiros">
    <h3 id="titulo-passageiros" class="text-[1.125rem] font-extrabold">Passageiros confirmados</h3>

    <p v-if="falhou" class="text-apoio" role="status">
      Não foi possível carregar os passageiros agora. Confira sua conexão e tente de novo.
    </p>
    <p v-else-if="passageiros === null" class="text-apoio" role="status">
      Carregando os passageiros…
    </p>
    <p v-else-if="passageiros.length === 0" class="text-apoio">
      {{
        somenteLeitura
          ? 'Nenhum passageiro confirmado.'
          : 'Ninguém reservou ainda. Mande o link no grupo para encher o carro.'
      }}
    </p>

    <ul v-else class="grid gap-3">
      <li
        v-for="item in passageiros"
        :key="item.reservaId"
        class="grid gap-3 rounded-cartao border border-linha bg-superficie p-4"
      >
        <div class="flex items-center gap-3">
          <AvatarDaPessoa
            :nome="item.passageiro.nome"
            :foto-url="item.passageiro.fotoUrl"
            class="size-12"
          />
          <div class="grid min-w-0">
            <p class="font-extrabold break-words">{{ item.passageiro.nome }}</p>
            <SeloUniversitarioBadge :selo="item.passageiro.verificacaoUniversitaria" />
            <p class="text-apoio">{{ descreverVagas(item.vagas) }}</p>
          </div>
        </div>
        <ChamarNoWhatsApp
          v-if="item.passageiro.whatsapp"
          :numero="item.passageiro.whatsapp"
          :mensagem="mensagemParaOPassageiro(item.passageiro.nome, viagem)"
        />
        <p v-else class="text-[0.9375rem] text-apoio">
          Este passageiro tirou o WhatsApp do perfil.
        </p>
        <button
          v-if="!somenteLeitura"
          type="button"
          class="link-de-perigo"
          @click="pedirParaRemover(item)"
        >
          Remover da viagem
        </button>
      </li>
    </ul>

    <AvisoDoFormulario v-if="erroAoRemover" :mensagem="erroAoRemover" />

    <ConfirmarAcao
      ref="confirmacao"
      :titulo="`Remover ${aRemover?.passageiro.nome ?? 'o passageiro'} da viagem?`"
      texto="A vaga volta a ficar livre e essa pessoa não poderá reservar esta viagem de novo. Avise pelo WhatsApp."
      rotulo-confirmar="Remover da viagem"
      :executando="removendo"
      @confirmar="remover"
    />
  </section>
</template>
