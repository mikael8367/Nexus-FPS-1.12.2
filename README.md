# Nexus FPS

![Logo do Nexus FPS](src/main/resources/nexusfps.png)

Mod para **Minecraft 1.12.2 com Forge 14.23.5.2860**, para cliente e servidor dedicado. Nenhum ganho específico de FPS ou TPS é garantido.

## No jogo

Na tela inicial, abra **Mods → Nexus FPS → Config**. Escolha **Equilibrado** ou **Mais desempenho**. Os perfis reduzem distância de renderização, partículas, nuvens, iluminação suave e sombras; o mais forte também usa gráficos rápidos. Eles não aumentam uma distância que já estava menor. O jogo pode travar brevemente ao reconstruir renderizações.

As opções originais ficam guardadas em `config/nexusfps-client-backup.properties`, inclusive após reiniciar. Para trocar de perfil, primeiro use **Restaurar opções**. Se você mudar uma opção manualmente depois de aplicar o perfil, ela não será substituída na restauração, desde que seu valor seja diferente do aplicado pelo perfil. As mudanças afetam as opções globais do Minecraft, inclusive outros mundos e servidores.

## No servidor dedicado

Ao iniciar, o mod limita a distância de chunks a **no máximo 8**; se a distância já for menor, mantém o valor original. Isso pode reduzir a carga de chunks, mas limita a área visível e pode alterar onde chunks e entidades permanecem ativos, incluindo fazendas. Não mexe em `server.properties` ou nos arquivos do mundo. Instalar só no cliente não otimiza o servidor remoto; o servidor precisa ter o mod instalado. O cliente não precisa tê-lo para entrar em um servidor com o mod.

No arquivo `config/nexusfps.cfg` do servidor, altere `server.enabled` para `false` para desativar o limite, ou `server.maxViewDistance` para outro valor de 2 a 32; reinicie o servidor. O jogo integrado de um jogador não recebe esse limite. Outros mods que controlem distância podem interferir.

## Compilar

É necessário Java 8 (JDK) e Gradle 4.9, conforme o MDK oficial do Forge 1.12.2. Na pasta do projeto, execute `gradle build`. O mod reobfuscado fica em `build/libs/`.

A primeira compilação precisa de internet para baixar as dependências do Forge e do Minecraft. O GitHub Actions também tenta compilar o projeto automaticamente e disponibiliza o JAR em seus artefatos quando a execução termina com sucesso.

A versão declarada em `build.gradle` e em `NexusFPS.java` deve ser mantida igual ao atualizar o mod.
