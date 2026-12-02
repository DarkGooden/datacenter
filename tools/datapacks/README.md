# Datapacks de teste

| Datapack | Para que serve |
|---|---|
| `dctest` | Teste rápido no servidor: monta uma rede (energia → controlador → cabo → rack com 4 NVMe → terminal) e, 15 s depois, escreve no log `DCTEST_CONTROLLER_ACTIVE`, `DCTEST_RACK_HEATING` e `DCTEST_DRIVES_LOADED` se tudo funcionar. |
| `dcshow` | Cena de demonstração usada para as screenshots da wiki: 4 racks com discos cheios, ventoinhas, cabos, terminal e controlador. Teletransporta o jogador por várias câmaras (dia/noite) e escreve marcadores `SHOT_*` / `GUI_*` no log. |
| `dcmp` | Teste multijogador (`tools/mptest.sh`): uma rede do jogador "Dev" num servidor dedicado; quando o cliente "Rui" entra, tenta abrir o terminal sem ser membro, como membro e depois de ser retirado. |

## Como usar

1. Copiar a pasta do datapack para `run/world/datapacks/` (servidor) ou `run/saves/<mundo>/datapacks/` (cliente) **antes** de criar o mundo, ou correr `/reload` depois.
2. Servidor: `./gradlew runServer` e procurar `DCTEST_` em `run/logs/latest.log`.
3. Cliente: `./gradlew runClient -PquickPlay=<mundo>` abre o mundo diretamente.
