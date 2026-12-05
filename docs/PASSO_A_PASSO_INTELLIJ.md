# Passo a passo: rodar e testar o Respawn Marine no IntelliJ

## Parte 1: preparar o ambiente (uma vez só)

1. **Instale:** Docker Desktop e IntelliJ IDEA (o Maven já vem dentro dele).
2. **Abra o projeto:** extraia o zip. No IntelliJ: `File > Open` e escolha a pasta que contém o `pom.xml`. Clique em *Trust Project* e espere o Maven terminar de importar.
3. **Java 17 ou 21:** `File > Project Structure > Project`. Em **SDK** escolha um JDK **17 ou 21** (se não houver nenhum, use *Add SDK > Download JDK*) e em **Language level** deixe 17. Evite versões acima de 21 (como 23 ou 27).
4. **Lombok:** `File > Settings > Build, Execution, Deployment > Compiler > Annotation Processors` e marque **Enable annotation processing**.
5. **Banco de dados:** abra o Docker Desktop, espere iniciar e, no terminal do IntelliJ (Alt+F12), dentro da pasta do projeto:
   ```
   docker compose up -d
   docker compose ps
   ```
   O serviço `sqlserver` deve aparecer como *healthy* (leva cerca de 30 segundos na primeira vez) e a porta deve ser `0.0.0.0:1433->1433/tcp`. O serviço `database-init` cria o banco `respawn_marine` e termina sozinho.

## Parte 2: rodar a aplicação

1. Abra `RespawnMarineApplication.java`.
2. Clique no ícone verde ao lado do `main` e em **Run**.
3. Espere `Started RespawnMarineApplication` no console.
4. Abra o navegador em **http://localhost:8080**.

Na primeira execução são criados 3 tags de exemplo e um moderador:
`admin@respawnmarine.local` / `admin12345`.

## Parte 3: testar pela interface

Roteiro rápido para ver tudo funcionando. Use **uma janela anônima** para cada usuário, porque o login fica guardado na aba.

1. **Janela 1:** crie a conta da **Ana** e crie uma ação com a data de **hoje**.
2. **Janela 2:** crie a conta do **Bruno** e, em *Ações*, abra a ação e clique em *Quero participar*. O status muda para *Grupo mínimo atingido*.
3. **Janela 1 (Ana):** abra a ação e clique em *Concluir ação*.
4. **Ana e Bruno:** na ação, envie uma foto em *Confirmar minha participação*. Os dois recebem 5 estrelas. Veja em *Perfil* o nível *Voluntário* e a tag *Primeira Onda*.
5. **Janela 3:** crie a **Carla**, entre na ação **antes** de a Ana concluir (passo 3) e envie, na confirmação, a **mesma foto** da Ana. Ela fica *Em análise*. Entre como moderador e aprove em *Análises*.
6. **Publicar:** em qualquer ação concluída, use *Publicar na timeline* com até 5 fotos e veja o resultado em *Timeline*.
   - **Curtir e comentar:** na *Timeline*, entre com outro usuário, clique em ♥ e escreva um comentário. O autor da publicação e o autor do comentário podem excluí-lo.
   - **Perfil:** em *Perfil > Minhas publicações* aparecem as fotos publicadas, com o botão *Excluir publicação*.
7. **Transferência:** com a ação aberta, o responsável escolhe um participante e clica em *Oferecer responsabilidade*. O outro usuário aceita ou recusa na aba *Ofertas*.
8. **Cancelamento:** o responsável escreve o motivo e clica em *Solicitar cancelamento*. Com 3 participantes ou menos, a transferência é oferecida primeiro. Com mais de 3, abre uma votação.

Fotos para testar estão em `http/foto-ana.png`, `http/foto-bruno.png` e `http/foto-extra.png`. Para a regra de "foto repetida", use o mesmo arquivo em duas contas.

## Parte 4: testar a API direto (opcional)

- **IntelliJ Ultimate:** abra `http/requests.http`, troque `@hoje` pela data de hoje e execute na ordem.
- **IntelliJ Community** (não tem HTTP Client): use o PowerShell.
  ```powershell
  $h = "http://localhost:8080"
  function Basic($u,$s){ @{Authorization="Basic " + [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("${u}:${s}"))} }
  $hAna = Basic "ana@teste.com" "senha12345"
  Invoke-RestMethod -Uri "$h/api/usuarios/me" -Headers $hAna
  ```
- **Teste unitário:** abra `NivelTest` e clique no ícone verde ao lado da classe.

## Retomar depois de fechar tudo
1. Abra o Docker Desktop. O banco guarda os dados.
2. No terminal da pasta do projeto: `docker compose up -d`.
3. Rode `RespawnMarineApplication` de novo e abra http://localhost:8080.

Para apagar todos os dados e recomeçar: pare a aplicação, rode `docker compose down -v`, `docker compose up -d` e apague a pasta `uploads/`.

## Problemas comuns

| Sintoma | Solução |
|---|---|
| Erro vermelho em `getId()` ou `setNome()` | Parte 1, passo 4 (annotation processing) |
| `release version 17 not supported` | Parte 1, passo 3 (SDK 17 ou 21) |
| `port is already allocated` | Outro programa usa a porta 1433. Feche o outro SQL Server ou mude o número da esquerda em `docker-compose.yml` (`"1433:1433"`) e o mesmo número em `spring.datasource.url` |
| `Connection refused` ou `password authentication failed` | Banco parado (`docker compose ps`) ou porta diferente nos dois arquivos acima |
| `Port 8080 was already in use` | Pare a execução anterior no botão vermelho da aba Run |
| Página abre mas o login falha | Confira e-mail e senha (mínimo de 8 caracteres) |
| A interface não atualiza depois de mudar o código | Pare e rode a aplicação de novo e force a atualização do navegador (Ctrl+F5) |
