<script setup lang="ts">
import paisagem from '@/assets/marca/paisagem.svg'
import placa from '@/assets/marca/placa.svg'

withDefaults(
  defineProps<{
    /** "indo": o carro de costas, rumo à casa (entrar). "voltando": de frente, na outra pista (cadastro). */
    sentido?: 'indo' | 'voltando'
  }>(),
  { sentido: 'indo' },
)

// Estrelas em posições fixas (mesma sequência sempre), mais densas no alto do céu
const estrelas = Array.from({ length: 46 }, (_, i) => {
  const aleatorio = (n: number) => {
    const x = Math.sin(i * 12.9898 + n * 78.233) * 43758.5453
    return x - Math.floor(x)
  }
  return {
    x: -300 + aleatorio(1) * 1000,
    y: -420 + Math.pow(aleatorio(2), 1.6) * 470,
    r: 0.35 + aleatorio(3) * 0.55,
    brilho: 0.35 + aleatorio(4) * 0.55,
  }
})

/**
 * Abertura das telas de conta: a rodovia ao anoitecer, vista de quem dirige, que termina na casa
 * amarela; a placa da marca fica no acostamento da direita. O carro muda de tela para tela.
 *
 * Tudo mora no mesmo sistema de coordenadas (400 x 260), então placa e paisagem
 * continuam alinhadas em qualquer tamanho de tela. A arte fica inteira, presa embaixo:
 * em tela alta sobra céu em cima; em tela larga a serra continua além das bordas.
 */
</script>

<template>
  <!-- Região própria: a frase do desktop é conteúdo, e o leitor de tela a encontra pela região -->
  <aside class="cena relative isolate h-full overflow-hidden" aria-label="De volta à minha terra">
    <svg
      class="absolute inset-0 size-full overflow-visible"
      viewBox="0 0 400 260"
      preserveAspectRatio="xMidYMax meet"
      role="img"
      aria-label="De volta à minha terra: uma rodovia ao anoitecer que termina numa casa"
    >
      <defs>
        <!-- Hora azul: azul profundo no alto, lilás perto da serra e um resto de pôr do sol -->
        <linearGradient id="ceu" x1="0" y1="-420" x2="0" y2="140" gradientUnits="userSpaceOnUse">
          <stop offset="0" stop-color="#070d24" />
          <stop offset="0.45" stop-color="#15245a" />
          <stop offset="0.78" stop-color="#3d4f8f" />
          <stop offset="0.92" stop-color="#8a7fb0" />
          <stop offset="1" stop-color="#e3a47e" />
        </linearGradient>
        <radialGradient id="lanterna">
          <stop offset="0" stop-color="#ff5a4a" stop-opacity="0.55" />
          <stop offset="1" stop-color="#ff5a4a" stop-opacity="0" />
        </radialGradient>
        <radialGradient id="farol">
          <stop offset="0" stop-color="#fff3cf" stop-opacity="0.8" />
          <stop offset="1" stop-color="#fff3cf" stop-opacity="0" />
        </radialGradient>
        <linearGradient id="facho" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0" stop-color="#fff3cf" stop-opacity="0.32" />
          <stop offset="1" stop-color="#fff3cf" stop-opacity="0" />
        </linearGradient>
        <linearGradient id="poste" x1="0" x2="1">
          <stop offset="0" stop-color="#5d6862" />
          <stop offset="0.45" stop-color="#9aa59f" />
          <stop offset="1" stop-color="#56605b" />
        </linearGradient>
      </defs>

      <rect x="-600" y="-2000" width="1600" height="2160" fill="url(#ceu)" />
      <circle
        v-for="(estrela, indice) in estrelas"
        :key="indice"
        :cx="estrela.x"
        :cy="estrela.y"
        :r="estrela.r"
        fill="#fff"
        :opacity="estrela.brilho"
      />

      <!-- Serra: passa das bordas do desenho para cobrir telas mais largas que ele -->
      <path
        d="M-600 108 C-500 90 -420 104 -320 100 S-80 112 0 104 S100 100 140 108 S230 94 280 100 S370 112 400 104 S560 96 660 100 S900 96 1000 108 V600 H-600Z"
        fill="#1b3a45"
      />
      <path
        d="M-600 150 C-450 136 -250 150 0 142 S130 136 200 139 S330 132 400 142 S760 150 1000 140 V600 H-600Z"
        fill="#0f2621"
      />
      <image :href="paisagem" width="400" height="260" />

      <!-- Indo para casa: de costas, na pista da direita, com as lanternas acesas -->
      <g v-if="sentido === 'indo'" transform="translate(217 212.2) scale(1.21)">
        <ellipse cx="0" cy="0.5" rx="17" ry="2.2" fill="#000" opacity="0.45" />
        <path
          d="M-11 -17.5 C-10 -22 -7 -23 0 -23 C7 -23 10 -22 11 -17.5 L14.5 -11 H-14.5Z"
          fill="#26302b"
        />
        <path
          d="M-9 -17 C-8.3 -20.4 -6 -21.2 0 -21.2 C6 -21.2 8.3 -20.4 9 -17 L10.5 -12.5 H-10.5Z"
          fill="#3a4a44"
        />
        <rect x="-16" y="-12" width="32" height="11" rx="2.6" fill="#1f2824" />
        <rect x="-14" y="-1.5" width="5" height="2.2" rx="0.8" fill="#111" />
        <rect x="9" y="-1.5" width="5" height="2.2" rx="0.8" fill="#111" />
        <rect x="-5.5" y="-6.4" width="11" height="3.4" rx="0.6" fill="#e9ece6" />
        <circle cx="-11.5" cy="-8.8" r="6" fill="url(#lanterna)" />
        <circle cx="11.5" cy="-8.8" r="6" fill="url(#lanterna)" />
        <rect x="-15" y="-10.2" width="6.5" height="2.8" rx="1" fill="#ff3b30" />
        <rect x="8.5" y="-10.2" width="6.5" height="2.8" rx="1" fill="#ff3b30" />
      </g>

      <!-- Voltando: de frente, na pista da esquerda, com os faróis iluminando o asfalto -->
      <g v-else transform="translate(166.9 212.2) scale(1.21)">
        <path d="M-15 -3 L-30 36 H30 L15 -3Z" fill="url(#facho)" />
        <ellipse cx="0" cy="0.5" rx="17" ry="2.2" fill="#000" opacity="0.45" />
        <path
          d="M-11 -17.5 C-10 -22 -7 -23 0 -23 C7 -23 10 -22 11 -17.5 L14.5 -11 H-14.5Z"
          fill="#26302b"
        />
        <path
          d="M-9.4 -17 C-8.6 -20.6 -6 -21.4 0 -21.4 C6 -21.4 8.6 -20.6 9.4 -17 L11 -12.3 H-11Z"
          fill="#5b6f7a"
        />
        <path d="M-6 -20.6 L-8.8 -12.6 H-6.4 L-3.2 -20.8Z" fill="#8397a1" opacity="0.6" />
        <rect x="-16" y="-12" width="32" height="11" rx="2.6" fill="#1f2824" />
        <rect x="-14" y="-1.5" width="5" height="2.2" rx="0.8" fill="#111" />
        <rect x="9" y="-1.5" width="5" height="2.2" rx="0.8" fill="#111" />
        <rect x="-6.5" y="-8" width="13" height="2.6" rx="0.8" fill="#121815" />
        <rect x="-4" y="-4.6" width="8" height="2.4" rx="0.5" fill="#e9ece6" />
        <circle cx="-11.3" cy="-8.4" r="7" fill="url(#farol)" />
        <circle cx="11.3" cy="-8.4" r="7" fill="url(#farol)" />
        <rect x="-15" y="-9.8" width="7" height="3" rx="1.2" fill="#fff6dc" />
        <rect x="8" y="-9.8" width="7" height="3" rx="1.2" fill="#fff6dc" />
      </g>

      <!-- A placa no acostamento da direita -->
      <rect x="308" y="190" width="4" height="44" fill="url(#poste)" />
      <image :href="placa" x="252" y="150" width="112" height="41.7" class="placa" />
    </svg>

    <p
      class="absolute top-[12%] left-[9%] hidden max-w-[17ch] text-[clamp(2rem,3vw,2.75rem)] leading-[1.12] font-extrabold tracking-[-0.015em] text-balance text-white lg:block"
    >
      Caronas entre a cidade onde você estuda e a cidade onde você nasceu.
    </p>
  </aside>
</template>

<style scoped>
/* A cena é sempre de noite, igual nos temas claro e escuro: por isso as cores fixas aqui */
.cena {
  background: #070d24;
}

.placa {
  filter: drop-shadow(0 3px 5px rgb(0 0 0 / 0.4));
}
</style>
