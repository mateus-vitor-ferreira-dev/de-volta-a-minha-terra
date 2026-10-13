import { createRouter, createWebHistory } from 'vue-router'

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
  ],
})

export default router
