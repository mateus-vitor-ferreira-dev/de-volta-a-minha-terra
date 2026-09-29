<script setup lang="ts">
import placa from '@/assets/marca/placa.svg'

/**
 * Abertura das telas de conta: a placa da marca na beira da estrada, ao anoitecer,
 * com a luz da casa acendendo. É o único lugar onde a casa brilha; no logo ela é chapada.
 */
</script>

<template>
  <div class="cena relative isolate flex h-full items-end justify-center overflow-hidden">
    <p
      class="absolute top-[12%] left-[9%] hidden max-w-[17ch] text-[clamp(2rem,3vw,2.75rem)] leading-[1.12] font-extrabold tracking-[-0.015em] text-balance text-white lg:block"
    >
      Caronas entre a cidade onde você estuda e a cidade onde você nasceu.
    </p>

    <!-- Serra e a estrada de terra que some atrás do morro -->
    <svg
      class="absolute inset-x-0 bottom-0 -z-10 h-[62%] w-full"
      viewBox="0 0 400 200"
      preserveAspectRatio="none"
      aria-hidden="true"
    >
      <path d="M0 92 C60 58 110 70 160 84 S260 52 320 66 S380 88 400 80 V200 H0Z" fill="#0f4430" />
      <path d="M0 132 C70 104 140 122 200 118 S320 96 400 116 V200 H0Z" fill="#0a3222" />
      <path
        d="M222 200 C240 172 272 152 260 134 C254 124 260 118 263 115 L268 115 C267 119 265 125 271 135 C286 157 306 178 338 200Z"
        fill="#5a3321"
      />
    </svg>

    <div
      class="relative mb-[12%] flex w-[min(64%,20rem)] flex-col items-center lg:mb-[15%] lg:w-[min(62%,30rem)]"
    >
      <div class="relative w-full">
        <img
          :src="placa"
          alt="De volta à minha terra"
          class="block w-full drop-shadow-[0_10px_18px_rgb(0_0_0/0.35)]"
        />
        <span class="luz-de-casa" aria-hidden="true"></span>
      </div>
      <span class="poste" aria-hidden="true"></span>
    </div>
  </div>
</template>

<style scoped>
/* A cena é sempre de noite, igual nos temas claro e escuro: por isso as cores fixas aqui */
.cena {
  background: linear-gradient(to bottom, var(--noite) 0%, #0c3525 55%, #155a3d 100%);
}

/* A luz sai da casa amarela da placa (a 14,5% da largura e 70% da altura dela) */
.luz-de-casa {
  position: absolute;
  left: 14.5%;
  top: 70%;
  width: 70%;
  aspect-ratio: 1;
  translate: -50% -50%;
  border-radius: 50%;
  mix-blend-mode: screen; /* clareia a placa em volta da casa e o céu em volta da placa */
  background: radial-gradient(
    circle,
    rgb(255 214 102 / 0.6) 0%,
    rgb(242 181 28 / 0.28) 28%,
    rgb(242 181 28 / 0.08) 52%,
    transparent 70%
  );
  pointer-events: none;
}

.poste {
  width: 0.75rem;
  height: clamp(3.5rem, 9vh, 7rem);
  margin-top: -2px;
  background: linear-gradient(90deg, #5d6862, #9aa59f 45%, #56605b);
  border-radius: 0 0 2px 2px;
}

@media (prefers-reduced-motion: no-preference) {
  .luz-de-casa {
    animation: acender 1.4s cubic-bezier(0.3, 0, 0.2, 1) 0.5s both;
  }

  @keyframes acender {
    0% {
      opacity: 0;
      scale: 0.6;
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
