# Nexus FPS

![Logo do Nexus FPS](src/main/resources/nexusfps.png)

Mod para **Minecraft 1.12.2 com Forge 14.23.5.2860**, para cliente e servidor dedicado. Nenhum ganho específico de FPS ou TPS é garantido.

## No jogo

Na tela inicial, abra **Mods → Nexus FPS → Config**. Escolha **Equilibrado** (até 6 chunks), **Mais desempenho** (até 4 chunks) ou **Memória mínima** (até 2 chunks). Os perfis reduzem distância de renderização e efeitos gráficos; todos usam gráficos rápidos e desativam sombras de entidades. Eles não aumentam uma distância que já estava menor. A menor distância pode aliviar a memória e o trabalho com chunks no cliente, mas diminui bastante o horizonte visível; o resultado varia conforme o mundo, os outros mods e o aparelho. O mod não altera a quantidade de RAM reservada pelo launcher. O jogo pode travar brevemente ao reconstruir renderizações.

As opções originais ficam guardadas em `config/nexusfps-client-backup.properties`, inclusive após reiniciar. Para trocar de perfil, primeiro use **Restaurar opções**. Se você mudar uma opção manualmente depois de aplicar o perfil, ela não será substituída na restauração, desde que seu valor seja diferente do aplicado pelo perfil. As mudanças afetam as opções globais do Minecraft, inclusive outros mundos e servidores.

**Liberar FPS** é um controle opcional e independente dos perfis: ele desativa o VSync e remove o limite vanilla de quadros. Isso só ajuda se o VSync ou o limite forem o gargalo; pode causar tearing, aumentar o consumo e aquecer o aparelho. Use **Restaurar FPS** para recuperar as opções anteriores. O backup separado fica em `config/nexusfps-limit-backup.properties`. Valores alterados manualmente após a aplicação são preservados se forem diferentes dos que o mod aplicou. Como as opções do Minecraft são globais, isso afeta todos os mundos e servidores. Outros mods ou o launcher podem impor limites próprios.

## Opções extras do cliente

- **Mipmap de texturas:** opcionalmente desliga mipmaps e guarda o valor anterior em backup separado. Restaurar preserva mudanças manuais. A recarga de recursos pode causar uma pausa; as texturas podem ficar mais serrilhadas e o desempenho pode melhorar, piorar ou não mudar. Mods gráficos não foram testados.
- **Animais distantes:** opção desligada por padrão. Quando ativada, deixa de desenhar alguns animais passivos vanilla a mais de 48 blocos da câmera, exceto os montados ou com passageiros. Eles continuam existindo, mas não ficam visíveis; não afeta jogadores nem monstros. É possível reativar a visualização na mesma tela. O ganho depende da cena.

## No servidor dedicado

Ao iniciar, o mod limita a distância de chunks a **no máximo 8**; se a distância já for menor, mantém o valor original. Isso pode reduzir a carga de chunks, mas limita a área visível e pode alterar onde chunks e entidades permanecem ativos, incluindo fazendas. Não mexe em `server.properties` ou nos arquivos do mundo. Instalar só no cliente não otimiza o servidor remoto; o servidor precisa ter o mod instalado. O cliente não precisa tê-lo para entrar em um servidor com o mod.

No arquivo `config/nexusfps.cfg` do servidor, altere `server.enabled` para `false` para desativar o limite, ou `server.maxViewDistance` para outro valor de 2 a 32; reinicie o servidor. O jogo integrado de um jogador não recebe esse limite. Outros mods que controlem distância podem interferir.

## Compilar

É necessário Java 8 (JDK) e Gradle 4.9, conforme o MDK oficial do Forge 1.12.2. Na pasta do projeto, execute `gradle build`. O mod reobfuscado fica em `build/libs/`.

A primeira compilação precisa de internet para baixar as dependências do Forge e do Minecraft. O GitHub Actions também tenta compilar o projeto automaticamente e disponibiliza o JAR em seus artefatos quando a execução termina com sucesso.

A versão declarada em `build.gradle` e em `NexusFPS.java` deve ser mantida igual ao atualizar o mod.
