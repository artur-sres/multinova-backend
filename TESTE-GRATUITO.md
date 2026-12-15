# Ambiente temporário para testes

Este roteiro prepara um teste com dados fictícios e descartáveis. Ele não é uma instalação para uso comercial nem garante disponibilidade, recuperação de dados ou persistência de imagens.

## Limitações

- O PostgreSQL gratuito do Render expira após 30 dias. O backend gratuito pode ficar inativo e demorar para responder na primeira visita.
- Os arquivos enviados ficam no sistema de arquivos temporário do backend. Fotos podem desaparecer em reinicializações e deploys; seus cadastros no banco podem continuar apontando para elas.
- O limite de requisições é local à instância e identifica o endereço recebido pelo backend. Atrás de um proxy, verifique como o endereço é encaminhado antes de confiar no limite; participantes podem compartilhar um mesmo limite.
- Use somente nomes, contatos e valores fictícios. Não use senhas reutilizadas nem dados de clientes reais.
- Os serviços podem ter limites de uso e de disponibilidade. Não cadastre um meio de pagamento para este experimento e confira os limites atuais antes da criação.
- A revisão do isolamento entre contas e os testes integrados de estoque, autenticação, e-mail e migrações ainda precisam passar antes de convidar participantes.

## Recursos

1. Um banco PostgreSQL gratuito no Render, separado do banco local.
2. Um Web Service gratuito para o backend, criado a partir do Dockerfile deste repositório e na mesma região do banco.
3. Um Static Site gratuito para o frontend a partir do repositório `multinova-frontend`, com comando `npm ci && npm run build` e diretório publicado `dist`. O `render.yaml` configura o fallback de rotas quando usado como Blueprint. Se criar o site manualmente, adicione no painel Redirects/Rewrites a regra Rewrite com origem `/*` e destino `/index.html`.
4. Uma conta Brevo gratuita com envio transacional habilitado, chave de API e remetente verificado. A aprovação e a entrega dependem da Brevo. Confirme que o remetente pode enviar aos participantes; não use credenciais SMTP de teste para envio real.

## Configuração do backend

No painel do serviço, configure valores como variáveis de ambiente, sem incluí-los no Git:

| Variável | Valor |
| --- | --- |
| `DB_URL` | URL JDBC do banco de teste, por exemplo `jdbc:postgresql://HOST:5432/NOME`. Use o endereço interno do provedor quando disponível e seus requisitos de TLS. |
| `DB_USERNAME` / `DB_PASSWORD` | Usuário e senha do banco de teste. |
| `JWT_SECRET` | Chave aleatória exclusiva deste ambiente, com pelo menos 32 bytes; não reutilize a chave local. |
| `CORS_ALLOWED_ORIGINS` | URL HTTPS exata do frontend, sem barra final. Para mais de uma origem, separe-as por vírgulas. |
| `EMAIL_PROVIDER` | `brevo` |
| `BREVO_API_KEY` | Chave de API da Brevo, mantida em segredo. |
| `EMAIL_FROM` | Endereço de remetente aprovado na Brevo. |

O Render fornece `PORT` automaticamente. As migrações Flyway são executadas no banco configurado durante a inicialização; verifique cuidadosamente que a URL aponta para o banco descartável. Nunca aponte este ambiente para o banco local ou para dados reais.

## Configuração do frontend

Defina `VITE_API_URL` como a URL HTTPS do backend, sem barra final, antes do build. Como o Vite incorpora esse valor ao compilar, refaça o deploy ao alterá-lo. Ele não é secreto. O frontend e o backend estão em repositórios separados; ambos precisam ter estas alterações enviadas ao Git remoto antes de o Render conseguir construí-los.

## Antes de compartilhar

- Verifique se o cadastro recebe um código no e-mail do participante e se ele consegue entrar e recuperar a senha.
- Crie duas contas de teste e confirme, inclusive acessando IDs diretamente, que nenhuma vê ou altera dados da outra.
- Teste cadastro de cliente e produto, venda, pagamento, estoque e despesa em um celular e em um computador.
- Verifique as migrações em banco isolado, os testes de concorrência e os testes automatizados que usam Mockito.
- Informe que é um teste temporário, que dados e fotos podem ser perdidos e que devem ser usados apenas dados fictícios.
- Confira os logs sem compartilhar senhas, códigos, tokens ou chaves. Não inclua credenciais em capturas de tela.

O plano gratuito do Render pode suspender serviços ao atingir limites. Não configure cobrança para o experimento sem decisão explícita do responsável.
