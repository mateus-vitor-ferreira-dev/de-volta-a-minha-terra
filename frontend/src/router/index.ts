import { createRouter, createWebHistory } from 'vue-router'

import { registrarSessaoDeTeste } from '@/features/reservas/taxa-de-teste'

import { aposNavegar } from './apos-navegar'
import { exigirLogin } from './exigir-login'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  // Tela nova abre no topo; voltar devolve a rolagem de onde a pessoa estava
  scrollBehavior: (_destino, _origem, posicaoSalva) => posicaoSalva ?? { top: 0 },
  routes: [
    {
      path: '/',
      name: 'inicio',
      component: () => import('@/features/minha-rota/paginas/PaginaInicial.vue'),
      meta: { navegacao: true },
    },
    {
      path: '/entrar',
      name: 'entrar',
      component: () => import('@/features/autenticacao/paginas/PaginaEntrar.vue'),
      meta: { titulo: 'Entrar' },
    },
    {
      path: '/cadastro',
      name: 'cadastro',
      component: () => import('@/features/autenticacao/paginas/PaginaCadastro.vue'),
      meta: { titulo: 'Criar conta' },
    },
    {
      path: '/perfil',
      name: 'perfil',
      component: () => import('@/features/perfil/paginas/PaginaPerfil.vue'),
      meta: { titulo: 'Meu perfil', exigeLogin: true, navegacao: true },
    },
    {
      path: '/verificacao-universitaria/confirmar',
      name: 'confirmar-verificacao-universitaria',
      component: () =>
        import('@/features/verificacao/paginas/PaginaConfirmarVerificacaoUniversitaria.vue'),
      meta: { titulo: 'Verificação universitária' },
    },
    {
      path: '/viagens/nova',
      name: 'anunciar-viagem',
      component: () => import('@/features/viagens/paginas/PaginaAnunciarViagem.vue'),
      meta: { titulo: 'Anunciar viagem', exigeLogin: true },
    },
    {
      path: '/viagens/minhas',
      name: 'minhas-viagens',
      component: () => import('@/features/viagens/paginas/PaginaMinhasViagens.vue'),
      meta: { titulo: 'Minhas viagens', exigeLogin: true, navegacao: true },
    },
    {
      path: '/buscar',
      name: 'buscar',
      component: () => import('@/features/viagens/paginas/PaginaBuscarViagens.vue'),
      meta: { titulo: 'Buscar carona', navegacao: true },
    },
    {
      path: '/buscar/resultados',
      name: 'resultados-da-busca',
      component: () => import('@/features/viagens/paginas/PaginaResultadosDaBusca.vue'),
      meta: { titulo: 'Viagens encontradas', navegacao: true },
    },
    {
      // Pública: é o link que o motorista manda no grupo de WhatsApp (RF18)
      path: '/viagens/:id(\\d+)',
      name: 'viagem',
      component: () => import('@/features/viagens/paginas/PaginaDetalhesDaViagem.vue'),
      props: true,
      meta: { titulo: 'Detalhes da viagem' },
    },
    {
      path: '/viagens/:id(\\d+)/publicada',
      name: 'viagem-publicada',
      component: () => import('@/features/viagens/paginas/PaginaViagemPublicada.vue'),
      props: true,
      meta: { titulo: 'Viagem publicada', exigeLogin: true },
    },
    {
      path: '/viagens/:id(\\d+)/chat',
      name: 'chat-viagem',
      component: () => import('@/features/chat/paginas/PaginaChatDaViagem.vue'),
      props: true,
      meta: { titulo: 'Chat da viagem', exigeLogin: true },
    },
    {
      path: '/reservas',
      name: 'minhas-reservas',
      component: () => import('@/features/reservas/paginas/PaginaMinhasReservas.vue'),
      meta: { titulo: 'Minhas reservas', exigeLogin: true, navegacao: true },
    },
    {
      path: '/reservas/:id(\\d+)',
      name: 'reserva',
      component: () => import('@/features/reservas/paginas/PaginaReservaConfirmada.vue'),
      props: true,
      meta: { titulo: 'Sua reserva', exigeLogin: true },
    },
    {
      path: '/termos',
      name: 'termos',
      component: () => import('@/features/legal/paginas/PaginaTermos.vue'),
      meta: { titulo: 'Termos de uso' },
    },
    {
      path: '/privacidade',
      name: 'privacidade',
      component: () => import('@/features/legal/paginas/PaginaPrivacidade.vue'),
      meta: { titulo: 'Privacidade' },
    },
    {
      path: '/conta-excluida',
      name: 'conta-excluida',
      component: () => import('@/features/perfil/paginas/PaginaContaExcluida.vue'),
      meta: { titulo: 'Conta excluída' },
    },
  ],
})

// O link do facilitador pode abrir em qualquer tela, inclusive no link da viagem
router.beforeEach((destino) => registrarSessaoDeTeste(destino.query))
router.beforeEach(exigirLogin)
router.afterEach(aposNavegar)

export default router
