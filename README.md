# Nexus FPS

![Logo do Nexus FPS](src/main/resources/nexusfps.png)

Base inicial de um mod para **Minecraft 1.12.2 com Forge 14.23.5.2860**.
O projeto ainda não implementa otimizações nem promete aumento de FPS.

## Compilar

É necessário Java 8 (JDK) e Gradle 4.9, conforme o MDK oficial do Forge 1.12.2. Na pasta do projeto, execute `gradle build`. O mod reobfuscado fica em `build/libs/`.

A primeira compilação precisa de internet para baixar as dependências do Forge e do Minecraft. O GitHub Actions também tenta compilar o projeto automaticamente e disponibiliza o JAR em seus artefatos quando a execução termina com sucesso.

A versão declarada em `build.gradle` e em `NexusFPS.java` deve ser mantida igual ao atualizar o mod.
