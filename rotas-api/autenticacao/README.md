# Autenticação

Cadastro, login, logout, perfil e o token CSRF. A sessão fica num cookie `SESSION` guardado no banco ([ADR 0002](../../docs/adr/0002-sessao-em-vez-de-jwt.md)); veja como os cookies funcionam no [guia da pasta](../README.md#-como-a-autenticação-funciona).

Coleção para importar: [`autenticacao.postman_collection.json`](autenticacao.postman_collection.json).

| Rota | O que faz | Acesso | Detalhes |
|---|---|---|---|
| `GET /api/csrf` | Entrega o token CSRF que toda escrita precisa | público | [`csrf.md`](csrf.md) |
| `POST /api/usuarios` | Cadastra a conta e já abre a sessão | público | [`usuarios.md`](usuarios.md) |
| `GET /api/usuarios/eu` | Perfil do usuário logado, com WhatsApp e Pix | autenticado | [`usuarios.md`](usuarios.md) |
| `PATCH /api/usuarios/eu` | Edita nome, foto, WhatsApp, curso, cidade natal e Pix | autenticado | [`usuarios.md`](usuarios.md) |
| `POST /api/sessoes` | Login, com bloqueio após 5 senhas erradas | público | [`sessoes.md`](sessoes.md) |
| `DELETE /api/sessoes/atual` | Logout | autenticado | [`sessoes.md`](sessoes.md) |
