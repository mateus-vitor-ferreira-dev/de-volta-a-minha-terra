<script setup lang="ts">
import paisagem from '@/assets/marca/paisagem.svg'
import placa from '@/assets/marca/placa.svg'

/**
 * Abertura das telas de conta: a placa da marca na beira da rodovia, ao anoitecer,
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

    <!-- Serra e a rodovia com o carro voltando para casa (arte em assets/marca/paisagem.svg) -->
    <img
      :src="paisagem"
      alt=""
      class="absolute inset-0 -z-10 size-full object-cover object-bottom"
    />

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
  width: 30%;
  aspect-ratio: 1;
  translate: -50% -50%;
  border-radius: 50%;
  mix-blend-mode: screen; /* clareia a placa em volta da casa e o céu em volta da placa */
  background: radial-gradient(
    circle,
    rgb(255 226 140 / 0.95) 0%,
    rgb(242 181 28 / 0.7) 22%,
    rgb(242 181 28 / 0.3) 45%,
    rgb(242 181 28 / 0.08) 62%,
    transparent 72%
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
