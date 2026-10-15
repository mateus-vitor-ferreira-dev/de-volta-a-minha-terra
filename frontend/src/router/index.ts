import { createRouter, createWebHistory } from 'vue-router'

import { exigirLogin } from './exigir-login'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'inicio',
      component: () => import('@/features/minha-rota/paginas/PaginaInicial.vue'),
    },
    {
      path: '/entrar',
      name: 'entrar',
      component: () => import('@/features/autenticacao/paginas/PaginaEntrar.vue'),
    },
    {
      path: '/cadastro',
      name: 'cadastro',
      component: () => import('@/features/autenticacao/paginas/PaginaCadastro.vue'),
    },
    {
      path: '/perfil',
      name: 'perfil',
      component: () => import('@/features/perfil/paginas/PaginaPerfil.vue'),
      meta: { exigeLogin: true },
    },
    {
      path: '/viagens/nova',
      name: 'anunciar-viagem',
      component: () => import('@/features/viagens/paginas/PaginaAnunciarViagem.vue'),
      meta: { exigeLogin: true },
    },
    {
      path: '/viagens/minhas',
      name: 'minhas-viagens',
      component: () => import('@/features/viagens/paginas/PaginaMinhasViagens.vue'),
      meta: { exigeLogin: true },
    },
    {
      path: '/viagens/:id(\\d+)/publicada',
      name: 'viagem-publicada',
      component: () => import('@/features/viagens/paginas/PaginaViagemPublicada.vue'),
      props: true,
      meta: { exigeLogin: true },
    },
  ],
})

router.beforeEach(exigirLogin)

export default router
