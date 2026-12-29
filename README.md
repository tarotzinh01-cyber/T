# Elemental Mastery (Forge 1.20.1, Java 17)

## Compilar
O ZIP não traz o Gradle Wrapper (é binário). Escolhe uma opção:
- Copia `gradlew`, `gradlew.bat` e a pasta `gradle/` do Forge MDK 1.20.1 para esta pasta; ou
- Com Gradle 8.x instalado: `gradle wrapper --gradle-version 8.8`

Depois: `./gradlew build` (o JAR fica em `build/libs/`) ou `./gradlew runClient` para testar.

## Testar
1. Num mundo com cheats: `/elemento set @s fogo`
2. `K` abre o menu; clica no nó dourado para desbloquear.
3. `V` conjura, `R` alterna (segurar `R` abre o seletor).

Níveis por abates totais: 5, 15, 30, 50, 75... Tier 2 exige 10 abates e Tier 3 exige 30.
As magias ofensivas só afetam monstros, mobs que te estejam a atacar e jogadores (com PvP ativo).
`/elemento set` reinicia todo o progresso do jogador.
