<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { RouterLink, useRoute } from 'vue-router'

import CabecalhoDaTela from '@/components/ui/CabecalhoDaTela.vue'
import SeloUniversitarioBadge from '../componentes/SeloUniversitario.vue'
import { confirmarVerificacao, type SeloUniversitario } from '../api'

const route = useRoute()
const selo = ref<SeloUniversitario | null>(null)
const erro = ref('')
const carregando = ref(true)

onMounted(async () => {
  const token = typeof route.query.token === 'string' ? route.query.token : ''
  if (!token) {
    erro.value = 'O link de confirmação está incompleto.'
    carregando.value = false
    return
  }
  try {
    selo.value = await confirmarVerificacao(token)
  } catch {
    erro.value = 'Não foi possível confirmar. O link pode ter expirado ou já ter sido utilizado.'
  } finally {
    carregando.value = false
  }
})
</script>

<template>
  <div class="min-h-dvh bg-neblina">
    <CabecalhoDaTela titulo="Verificação universitária" />
    <main class="mx-auto grid w-full max-w-md gap-5 px-4 pt-8 text-center">
      <p v-if="carregando" role="status" class="text-apoio">Confirmando seu e-mail…</p>
      <template v-else-if="selo">
        <h2 class="text-2xl font-extrabold">E-mail confirmado!</h2>
        <SeloUniversitarioBadge :selo="selo" class="mx-auto" />
        <p class="text-apoio">Seu perfil agora exibe o selo universitário.</p>
        <RouterLink :to="{ name: 'perfil' }" class="botao-principal">Voltar ao perfil</RouterLink>
      </template>
      <template v-else>
        <p role="alert" class="text-apoio">{{ erro }}</p>
        <RouterLink :to="{ name: 'perfil' }" class="botao-secundario">
          Solicitar outro link
        </RouterLink>
      </template>
    </main>
  </div>
</template>
