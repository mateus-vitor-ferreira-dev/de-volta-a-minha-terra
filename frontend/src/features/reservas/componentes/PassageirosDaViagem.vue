<script setup lang="ts">
import { onMounted, ref } from 'vue'

import AvatarDaPessoa from '@/components/ui/AvatarDaPessoa.vue'
import type { Viagem } from '@/features/viagens/api'
import { descreverVagas } from '@/features/viagens/formatacao'

import { listarPassageiros, type PassageiroDaViagem } from '../api'
import { mensagemParaOPassageiro } from '../mensagens'
import ChamarNoWhatsApp from './ChamarNoWhatsApp.vue'

/**
 * Passageiros confirmados que o motorista vê na própria viagem (RF08): nome, foto, vagas e o
 * WhatsApp de cada um para combinar o ponto de encontro. Só o motorista recebe esta lista (RN07).
 */
const props = defineProps<{
  viagem: Viagem
}>()

const passageiros = ref<PassageiroDaViagem[] | null>(null)
const falhou = ref(false)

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
      Ninguém reservou ainda. Mande o link no grupo para encher o carro.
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
      </li>
    </ul>
  </section>
</template>
