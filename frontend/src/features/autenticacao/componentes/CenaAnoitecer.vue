<script setup lang="ts">
import paisagem from '@/assets/marca/paisagem.svg'
import placa from '@/assets/marca/placa.svg'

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
 * Abertura das telas de conta: a rodovia ao anoitecer, vista de quem dirige. O carro segue
 * para a casa amarela no fim da estrada; a placa da marca fica no acostamento, com a luz da
 * casa acendendo. É o único lugar onde a casa do logo brilha; no logo em si ela é chapada.
 *
 * Tudo mora no mesmo sistema de coordenadas (400 x 260), então placa, luz e paisagem
 * continuam alinhadas em qualquer tamanho de tela. A arte fica inteira, presa embaixo:
 * em tela alta sobra céu em cima; em tela larga a serra continua além das bordas.
 */
</script>

<template>
  <div class="cena relative isolate h-full overflow-hidden">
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
        <radialGradient id="luz-de-casa">
          <stop offset="0" stop-color="#ffe28c" stop-opacity="0.95" />
          <stop offset="0.31" stop-color="#f2b51c" stop-opacity="0.7" />
          <stop offset="0.62" stop-color="#f2b51c" stop-opacity="0.3" />
          <stop offset="0.86" stop-color="#f2b51c" stop-opacity="0.08" />
          <stop offset="1" stop-color="#f2b51c" stop-opacity="0" />
        </radialGradient>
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

      <!-- A placa no acostamento da direita -->
      <rect x="283" y="192" width="4" height="42" fill="url(#poste)" />
      <image :href="placa" x="226" y="150" width="118" height="44" class="placa" />
      <!-- A luz acende na casa da placa -->
      <circle class="luz-de-casa" cx="243.1" cy="180.8" r="18" fill="url(#luz-de-casa)" />
    </svg>

    <p
      class="absolute top-[12%] left-[9%] hidden max-w-[17ch] text-[clamp(2rem,3vw,2.75rem)] leading-[1.12] font-extrabold tracking-[-0.015em] text-balance text-white lg:block"
    >
      Caronas entre a cidade onde você estuda e a cidade onde você nasceu.
    </p>
  </div>
</template>

<style scoped>
/* A cena é sempre de noite, igual nos temas claro e escuro: por isso as cores fixas aqui */
.cena {
  background: #070d24;
}

.placa {
  filter: drop-shadow(0 3px 5px rgb(0 0 0 / 0.4));
}

.luz-de-casa {
  mix-blend-mode: screen;
  transform-box: fill-box;
  transform-origin: center;
}

@media (prefers-reduced-motion: no-preference) {
  .luz-de-casa {
    animation: acender 1.4s cubic-bezier(0.3, 0, 0.2, 1) 0.5s both;
  }

  @keyframes acender {
    0% {
      opacity: 0;
      scale: 0.5;
    }
    18% {
      opacity: 0.55;
    }
    26% {
      opacity: 0.2;
    }
    100% {
      opacity: 1;
      scale: 1;
    }
  }
}
</style>
