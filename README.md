# Respawn Marine

Projeto da disciplina de **Programação Orientada a Objetos**.
**Aluna:** Heloisa Vitória Menezes de Araújo (FR046273)

O Respawn Marine é um sistema de voluntariado ambiental que conecta pessoas interessadas em organizar e participar de **ações coletivas de limpeza de praias**. Quem participa ganha estrelas, sobe de nível e desbloqueia tags, e pode compartilhar fotos da ação em uma timeline.

Este repositório é a implementação do que descrevi no **Documento de Visão** (requisitos RF01 a RF10, diagrama de classes e protótipo de telas).

## Tecnologias
- **Back-end:** Java 17 · Spring Boot 3.3 · Spring Web · Spring Data JPA · Spring Security (HTTP Basic)
- **Banco de dados:** SQL Server 2022 (via Docker)
- **Documentação da API:** Swagger (OpenAPI)
- **Interface:** HTML, CSS e JavaScript puro, servida pelo próprio Spring Boot (sem Node e sem build)
- **Testes:** JUnit 5

**Arquitetura:** API REST em camadas (`controller → service → repository → banco`), em uma única aplicação.

### Por que SQL Server?
O Respawn Marine tem dados fortemente relacionados (usuários, ações, participações, confirmações, publicações e interações) e regras que dependem de consistência, como a transferência de responsabilidade, a votação de cancelamento e a validação de fotos. Um banco relacional garante a integridade desses dados com chaves estrangeiras e restrições, e as transações mantêm cada operação consistente mesmo em caso de falha.

O SQL Server também é o banco do ambiente Docker fornecido pela disciplina, o que deixa o projeto fácil de subir em qualquer máquina com um único comando. Ele se integra bem ao Spring Data JPA/Hibernate, que gera as tabelas e as consultas e reduz o código repetitivo. Por fim, é um SGBD robusto, muito usado no mercado e com boas ferramentas de administração e consulta.

## Como rodar
Você precisa de **JDK 17 ou 21** (evitar versões acima), **Docker Desktop** e do **IntelliJ IDEA** (o Maven já vem nele).

```bash
docker compose up -d      # SQL Server em localhost:1433 (banco respawn_marine criado automaticamente)
mvn spring-boot:run       # ou rode a classe RespawnMarineApplication no IntelliJ
mvn test                  # executa os testes unitários
```
Depois abra **http://localhost:8080**. A documentação da API (Swagger) fica em **http://localhost:8080/swagger-ui.html**.

Na primeira execução o sistema cria um moderador de testes e algumas tags de exemplo:
`admin@respawnmarine.local` / `admin12345` (apenas para desenvolvimento).

O passo a passo completo, com um roteiro para testar tudo pela interface, está em `docs/PASSO_A_PASSO_INTELLIJ.md`.

## Funcionalidades
| Requisito | O que o sistema faz |
|---|---|
| RF01 | Cadastro e login de usuários (e-mail único, senha com mínimo de 8 caracteres, guardada com BCrypt) |
| RF02 | Criar uma proposta de ação (local, data e horário); o criador entra como participante e responsável |
| RF03 | Demonstrar interesse em uma ação (sem inscrição duplicada) |
| RF04 | Grupo mínimo de 2 pessoas, contando o criador; a ação avança quando o mínimo é atingido |
| RF05 | Transferir a responsabilidade para um participante inscrito, com histórico |
| RF06 | Solicitar cancelamento: com até 3 participantes, oferece-se a transferência antes; com mais de 3, abre uma votação (voto único por participante) |
| RF07 | Confirmar participação com foto privada: até 3 tentativas, validação automática e análise manual |
| RF08 | Publicar uma foto ou um álbum de até 5 fotos na timeline, de forma opcional e independente da foto privada |
| RF09 | 5 estrelas por participação aprovada (uma vez por ação), níveis e tags |
| RF10 | Publicações salvas no perfil do autor (com opção de excluir); curtir e comentar publicações de outros |

## Estrutura de Dados
O pacote `estrutura` tem três estruturas feitas à mão, sem usar `java.util.Queue` nem `Collections.sort`, e cada uma é usada em uma funcionalidade real do sistema.

| Estrutura | Onde é usada |
|---|---|
| `FilaEncadeada<T>`: fila FIFO com lista encadeada (enfileirar, desenfileirar, espiar, remover) | Fila de análise manual das fotos de confirmação (RF07): a que chegou primeiro é analisada primeiro |
| `Ordenacao.mergeSort`: Merge Sort, O(n log n), estável | `GET /api/acoes/ordenadas?por=data\|local\|participantes` |
| `BuscaBinaria`: primeiro índice e todos os itens repetidos, O(log n) | `GET /api/acoes/busca?local=...`, em lista ordenada por local |

**Fila de análise:** `GET /api/confirmacoes/fila/proxima` olha a primeira da fila, e `POST /api/confirmacoes/fila/revisar-proxima` tira a primeira da fila e aprova ou rejeita. A fila é montada a partir do banco, por data de envio, a cada chamada, e por isso continua correta mesmo se a aplicação reiniciar.

## Estrutura de pastas
```
respawn-marine/
├── pom.xml                         dependências Maven
├── docker-compose.yml              SQL Server de desenvolvimento (compose da sala de aula)
├── docs/
│   ├── diagrama-classes.puml       diagrama de classes (PlantUML)
│   └── PASSO_A_PASSO_INTELLIJ.md   configuração e testes no IntelliJ
├── http/
│   ├── requests.http               roteiro de testes da API (IntelliJ Ultimate)
│   └── *.png                       imagens de exemplo para os uploads
└── src/
    ├── main/
    │   ├── resources/
    │   │   ├── application.properties
    │   │   └── static/                       INTERFACE
    │   │       ├── index.html                telas e estrutura
    │   │       ├── css/style.css             visual
    │   │       └── js/
    │   │           ├── api.js                acesso à API (login e uploads)
    │   │           └── app.js                telas e regras da interface
    │   └── java/br/com/respawnmarine/
    │       ├── RespawnMarineApplication.java
    │       ├── config/          segurança, usuários do Spring Security, dados iniciais
    │       ├── controller/      endpoints REST
    │       ├── dto/request/     o que a API recebe (com validações)
    │       ├── dto/response/    o que a API devolve
    │       ├── model/           entidades JPA (tabelas) e classes abstratas
    │       ├── model/enums/     status, perfis e níveis
    │       ├── interfaces/      contratos (ex.: Excluivel)
    │       ├── estrutura/       fila encadeada, Merge Sort e busca binária
    │       ├── exception/       ApiException e tratamento global de erros
    │       ├── repository/      acesso ao banco (Spring Data)
    │       └── service/         regras de negócio
    └── test/java/br/com/respawnmarine/
        ├── NivelTest.java            níveis e estrelas
        ├── InteracaoTest.java        curtida e comentário (polimorfismo)
        └── EstruturaDadosTest.java   fila, ordenação e busca binária
```
Fluxo de uma chamada: `interface → controller → service → repository → banco`.

## Telas da interface (correspondem ao protótipo do documento)
| Tela do documento | Na interface |
|---|---|
| 1. Cadastro e login | Tela inicial, abas *Entrar* e *Criar conta* |
| 2. Inicial / timeline | Aba *Timeline* (curtir e comentar) e lista em *Ações* |
| 3. Criação de ação | Botão *+ Nova ação* (local, data e horário) |
| 4. Detalhes da ação | Clique em uma ação: participantes, responsável, status, entrar e sair |
| 5. Transferência e cancelamento | Detalhes da ação e aba *Ofertas*: transferir, cancelar, votar |
| 6. Confirmação | Detalhes de ação concluída: foto privada e tentativas; aba *Análises* para a revisão manual |
| 7. Publicação | Detalhes da ação: foto única ou álbum de até 5 e legenda |
| 8. Perfil | Aba *Perfil*: estrelas, nível, progresso, tags e *Minhas publicações* (com exclusão) |

## Endpoints (HTTP Basic com e-mail e senha, exceto o cadastro)
| Método e rota | O que faz |
|---|---|
| `POST /api/usuarios` | Cadastro (público) |
| `GET /api/usuarios/me` | Perfil: estrelas, nível, tags |
| `POST /api/acoes` · `GET /api/acoes` · `GET /api/acoes/minhas` · `GET /api/acoes/{id}` | Criar, listar abertas, listar as minhas, detalhar |
| `PUT /api/acoes/{id}` | Responsável edita local, data e horário |
| `GET /api/acoes/ordenadas?por=data\|local\|participantes` | Ações ordenadas (Merge Sort) |
| `GET /api/acoes/busca?local=...` | Busca binária por local |
| `POST` e `DELETE /api/acoes/{id}/interesse` | Demonstrar interesse / sair |
| `POST /api/acoes/{id}/concluir` | Responsável conclui a ação |
| `POST /api/acoes/{id}/transferencias` | Oferecer a responsabilidade (`novoResponsavelId`) |
| `GET /api/transferencias/pendentes` | Ofertas recebidas |
| `POST /api/transferencias/{id}/aceitar` · `/recusar` | Responder à oferta |
| `POST` e `GET /api/acoes/{id}/cancelamento` | Solicitar cancelamento (`motivo`) / ver a solicitação e os votos |
| `POST /api/cancelamentos/{id}/votos` · `/apurar` | Votar (`MANTER` ou `CANCELAR`) / encerrar votação |
| `POST /api/acoes/{id}/confirmacoes` (multipart `foto`) | Foto privada de validação |
| `GET /api/acoes/{id}/confirmacoes/minhas` | Minhas tentativas na ação |
| `GET /api/confirmacoes/pendentes` · `POST /api/confirmacoes/{id}/revisao` | Análise manual (pendentes em ordem de fila) |
| `GET /api/confirmacoes/fila/proxima` | Primeira da fila de análise, sem tirar da fila |
| `POST /api/confirmacoes/fila/revisar-proxima` | Tira a primeira da fila e aprova ou rejeita |
| `GET /api/confirmacoes/{id}/foto` | Ver foto privada (dono, moderador ou responsável) |
| `POST /api/acoes/{id}/publicacoes` (multipart `fotos`, `legenda`) | Foto única ou álbum (até 5) |
| `GET /api/publicacoes?pagina=0&tamanho=20` · `GET /api/publicacoes/fotos/{id}` | Timeline e imagens |
| `GET /api/publicacoes/minhas` · `DELETE /api/publicacoes/{id}` | Publicações do perfil / excluir (só o autor) |
| `PATCH /api/publicacoes/{id}` | Autor edita a legenda |
| `PUT /api/comentarios/{id}` | Autor edita o comentário |
| `POST /api/publicacoes/{id}/curtida` | Curtir ou descurtir (alterna) |
| `POST /api/publicacoes/{id}/comentarios` · `DELETE /api/comentarios/{id}` | Comentar / excluir comentário (autor do comentário ou da publicação) |

## Decisões de modelagem
Pontos em que a implementação detalha ou ajusta o Documento de Visão:
1. **`tipo_ambiente`**: campo fora do escopo do projeto.
2. **RF05**: só o **responsável atual** transfere a responsabilidade.
3. **Enums**: todos os status viraram enum.
4. **Moderador**: `Usuario.perfil` e `Confirmacao.revisor`; ninguém valida a própria participação.
5. **Usuário–Tag**: relação muitos-para-muitos, com a classe associativa `UsuarioTag`.
6. **Álbum**: `Publicacao` 1 — 1..5 `FotoPublicacao`.
7. **Tentativas**: cada reenvio é um registro novo de `Confirmacao` (máximo de 3), preservando o histórico.
8. **Estrelas e nível**: calculados a partir de `RegistroEstrelas`, não armazenados no usuário.
9. **RF10**: curtida única por usuário em cada publicação (clicar de novo desfaz). O comentário pode ser excluído pelo seu autor ou pelo autor da publicação.
10. **Herança e polimorfismo**: `EntidadeBase` (abstrata, com o `id`) é a base de todas as entidades. `Interacao` (abstrata) é a base de `Curtida` e `Comentario`, e cada uma define a sua regra de `podeSerExcluidoPor`, contrato da interface `Excluivel`, também implementada por `Publicacao`. Os erros também têm hierarquia: `ApiException` (abstrata) e as subclasses `RegraNegocioException` (400), `AcessoNegadoException` (403), `NaoEncontradoException` (404) e `ConflitoException` (409).
11. **Erros HTTP**: 4xx tratados por tipo (400, 403, 404, 405, 409) e 500 genérico, com o detalhe só no log.
12. **Fila de análise**: reconstruída do banco a cada chamada, e não guardada na memória, para não se perder quando a aplicação reinicia.

## Premissas assumidas
Onde o documento não especificava, adotei:
- A ação tem um ciclo de vida com o estado `CONCLUIDA`, e só depois disso há confirmação por foto.
- O criador ganha automaticamente uma `Participacao`.
- A foto de confirmação pode ser enviada em até **7 dias** (configurável em `application.properties`).
- A votação de cancelamento não tem prazo: o responsável pode encerrá-la. Se `MANTER` vence, a ação continua; se empata, inicia-se a transferência.
- Os níveis e as tags são exemplos criados na primeira execução.
- A validação automática de foto é simples (formato, tamanho e foto repetida); o restante vai para análise manual.
- A busca binária por local compara o nome inteiro, sem diferenciar maiúsculas de minúsculas.

## Notas técnicas
- **Banco de dados:** SQL Server 2022 em Docker, porta **1433**, usuário `sa`. O serviço `database-init` do `docker-compose.yml` cria o banco `respawn_marine` na primeira execução; as tabelas são criadas pelo Hibernate (`ddl-auto=update`).
- **Erros da API:** a rota `/error` do Spring está liberada, para a API devolver o código real (400, 404...) em vez de 401.
- **Login na interface:** o 401 não envia o cabeçalho `WWW-Authenticate`, evitando o pop-up de senha do navegador.
- **Upload:** fotos em JPEG ou PNG, de até 5 MB cada.
- **Credenciais:** a senha do banco e o usuário administrador são só para desenvolvimento e não devem ser usados em produção.

## Ainda não coberto
- LGPD e moderação do conteúdo da timeline (fotos e comentários).
- Validação de foto por data e local (EXIF).
- JWT no lugar do HTTP Basic.
- Testes de integração (há apenas testes unitários: `NivelTest`, `InteracaoTest` e `EstruturaDadosTest`).
- A interface guarda o login na `sessionStorage` do navegador, o que serve apenas para desenvolvimento.

## Uso de Inteligência Artificial
O uso de ferramentas de IA no projeto está descrito na seção 6 do Documento de Visão.