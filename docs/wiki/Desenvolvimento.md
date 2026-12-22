# Desenvolvimento

## Requisitos

- **JDK 21** (ex.: `C:/Program Files/Android/openjdk/jdk-21.0.8`)
- Python 3 + Pillow + numpy (só para gerar assets/imagens)
- Stack: NeoForge **21.1.268**, ModDevGradle **2.0.149**, Gradle 8.14.3

## Comandos

```bash
export JAVA_HOME="C:/Program Files/Android/openjdk/jdk-21.0.8"
./gradlew build                                # jar em build/libs/
./gradlew runClient                            # cliente de dev
./gradlew runClient -PquickPlay=MeuMundo       # abre logo um mundo de run/saves/
./gradlew runServer                            # servidor de dev (run/)
```

## Assets

Texturas, modelos, blockstates, receitas, loot tables, tags e traduções são **gerados**:

```bash
python tools/generate_assets.py   # escreve em src/main/resources
python tools/render_icons.py      # imagens da wiki: docs/wiki/images/items + gallery.png
```

O guia do jogo (GuideME) também é gerado: o `generate_assets.py` corre o `tools/gen_guide.py`, que escreve as páginas em inglês e português (`assets/datacenter/guides/`), as cenas 3D e a lista de itens da tecla G.

Para mudar uma receita, tradução ou textura, edita o script e volta a correr. Podes também substituir PNGs por arte feita à mão (Blockbench, Aseprite) — nesse caso remove a função correspondente do script.

## Testes

### Testes unitários
`./gradlew build` corre os testes JUnit de `src/test/java` (lógica pura, sem Minecraft: níveis de RAID, máscaras de LUN). O workflow `.github/workflows/build.yml` faz o mesmo em cada push e guarda o jar.

### Smoke test no servidor
**JEI:** o mod compila contra a API do JEI (`compileOnly`); o plugin está em `compat/jei`. Para testar com o JEI no cliente de desenvolvimento: `./gradlew runClient -Pjei`.

**Jade:** o plugin está em `compat/jade` e compila contra o jar do Jade (Modrinth Maven, `compileOnly`). Testa com `./gradlew runClient -Pjade`; o showcase já o liga.

O datapack `tools/datapacks/dctest` monta uma rede e verifica dezenas de comportamentos (rede, RAID, fitas, arrays, autocrafting, máquinas, multiblocos, litografia, instalação de SO, isolamento de LUNs). Corre tudo com `JAVA_HOME=<jdk21> tools/dctest.sh`: cria um mundo novo, espera por `DCTEST_DONE` e lista as linhas `DCTEST_*`. Ver [tools/datapacks/README.md](../../tools/datapacks/README.md).

### Teste multijogador
`JAVA_HOME=<jdk21> tools/mptest.sh` arranca o servidor de desenvolvimento (porta 25600, sem operadores) com o datapack `dcmp` e liga-lhe um cliente como **Rui** (`./gradlew runClient -PquickPlayServer=localhost:25600 -Pusername=Rui -Pshowcase`, pasta `run/client-Rui`). A rede é do jogador "Dev"; o Rui clica no terminal três vezes: sem ser membro (recusado), depois de `/datacenter members ... add Rui` (abre) e depois de o retirar (recusado). O script verifica no log do cliente que ecrã abriu em cada clique e escreve `MPTEST PASS` ou `MPTEST FAIL`.

### Desempenho

`JAVA_HOME=<jdk21> tools/perftest.sh` usa o datapack `dcperf`. Mede o tempo por tick (`/tick sprint 1200`) primeiro com o mundo vazio e depois com uma rede de 128 racks: 1024 servidores e 2048 discos cheios, itens a circular e uma encomenda de 4096 paus no autocrafting. Na v0.8: 0,18 ms/tick sem a rede e 0,68 ms/tick com ela.

Para arrancar o servidor de desenvolvimento noutra pasta, por exemplo com os mods de um modpack, usa `./gradlew runServer -PserverDir=<pasta>`.

### Bot de teste (`/dcbot`)

Com `[dev] botCommands = true`, `/dcbot` (nível de permissão 2) controla o **ClaudeBot**, um jogador falso em sobrevivência, para jogar um modpack sem cliente. O Claude joga-o pelo MCP `mcplay` dos [modpacks Uptime](https://github.com/DarkGooden/uptime). Cada ação responde com uma linha de JSON, e as mensagens que os blocos mostrariam ao jogador vêm em `msgs`.

O bot só faz o que um jogador pode fazer:
- parte blocos com a melhor ferramenta que leva e apanha os drops; com a ferramenta errada, nada cai;
- só chega a blocos a ~4,5 blocos e à vista (o centro ou uma das faces);
- coloca blocos contra um vizinho;
- faz crafts com o próprio inventário, e as receitas 3x3 só junto de uma bancada;
- mete e tira itens dos blocos e clica em slots dos menus (`menu` mostra em `bag` o slot de cada item do bot);
- usa itens como um jogador: um balde na água, isqueiro num portal, e com `useitem` segura o clique até acabar (comer, a lixa do Create com o item na outra mão);
- atravessa portais (`portal`, de pé dentro dele) e fica guardado na dimensão onde está.

Quando o inventário está cheio, o que não cabe cai no chão e a resposta avisa (`warning`); `pickup` apanha o que está aos pés. Uma ferramenta que se parte aparece em `toolBroke`, e uma quase gasta em `toolDurability`.

Há duas simplificações. Andar é um teleporte para um sítio onde caiba, e a distância fica contada em `travelled`. Partir é instantâneo, e os ticks que um jogador gastaria ficam em `workTicks`.

O inventário, a posição e a dimensão ficam guardados em `world/dcbot.dat`. Os chunks à volta do bot ficam carregados.

Ações: `spawn [pos]`, `reset`, `status`, `inv`, `pickup`, `portal`, `goto <pos>`, `surface <x> <z>` (a margem mais próxima, se cair em água), `scan [raio] [filtro]`, `block <pos>`, `break <pos>`, `place <pos> <item> [north|south|east|west|up|down]`, `use <pos> [item]`, `useitem <item> [offhand <item>]`, `menu`, `click <slot> [botão] [tipo]`, `button <id>`, `close`, `craft <item> [n]`, `recipes <item>`, `insert <pos> <item> [n] [lado]`, `extract <pos> [item] [n] [lado]`, `contents <pos> [lado]`, `drop <item> <n>`, `mobs [raio] [filtro]`, `attack <filtro>`, `useon <filtro> [item]` (tesoura numa ovelha), `take <item> [n]` e `store <item>` (num terminal aberto), `san <ação> <pos> <slot> <valor> [texto]` (o ecrã SAN, que só funciona com pacotes).

O bot não faz nascer mobs (não é um jogador real). Num playtest, um mob que um jogador encontraria pode ser criado com `/summon` perto do bot, e cada um fica no relatório.

O ⚙ de cada servidor do rack é o `button 0`–`7` do menu do rack. Os botões dos ecrãs que usam pacotes próprios (terminal, SAN, consola cripto) não passam por menus: para esses há os comandos `/datacenter`.

### Screenshots da wiki (automático)
```bash
tools/showcase.sh
```
1. Cria o mundo `run/saves/Datacenter` com o datapack `dcshow` (cena de demonstração).
2. Abre o cliente com `-PquickPlay=Datacenter -Pshowcase`.
3. O `ShowcaseCapture` (só ativo com `-Ddatacenter.showcase=true`) ouve os marcadores `SHOT_*`/`GUI_*`/`HUD_*` no chat (`HUD_*`: com o HUD e a sobreposição do Jade visíveis), esconde o HUD, abre GUIs e tira screenshots do framebuffer.
4. Copia tudo para `docs/wiki/images/screenshots/`.

Funciona sem acesso ao ambiente de trabalho (não simula teclado/rato).

## Wiki

A wiki vive em `docs/wiki/` (fonte de verdade, versionada com o código) e está publicada em [github.com/DarkGooden/datacenter/wiki](https://github.com/DarkGooden/datacenter/wiki). Para a atualizar:

```bash
bash tools/publish_wiki.sh
```

O script copia `docs/wiki/` para o repositório da wiki, põe as páginas inglesas como `EN-<Página>` e tira o `.md` dos links.

Regra: **cada funcionalidade nova atualiza a página correspondente da wiki no mesmo commit.**

## Lançar uma versão

1. Subir `mod_version` em `gradle.properties`, escrever a secção no `CHANGELOG.md` e as novidades no `README.md`/`Home.md`.
2. `./gradlew build` e `tools/dctest.sh`; gerar os catálogos (`python tools/make_catalog.py`).
3. Commit, tag `vX.Y.Z` e release no GitHub com o jar e os dois PDFs.
4. **CurseForge** ([advanced-datacenter](https://www.curseforge.com/minecraft/mc-mods/advanced-datacenter), projeto 1888220): ficheiro novo com o jar, NeoForge, Minecraft 1.21.1, cliente e servidor, e o changelog em inglês. Os textos e as imagens da página estão em `docs/listing/`.
5. `bash tools/publish_wiki.sh`.
6. Modpacks ([uptime](https://github.com/DarkGooden/uptime)): pôr o id do ficheiro novo da CurseForge no `pack.json` de cada pack (`datacenter.file`).


## Convenções

- Lógica de servidor nos BlockEntities; o cliente só recebe estado empacotado.
- Tudo o que é ajustável vai para `Config`.
- Strings visíveis sempre por chave de tradução (`en_us` + `pt_br`/`pt_pt`).

## Catálogo em PDF

`python tools/make_catalog.py [versão] [--lang en|pt|all]` gera `docs/Advanced-Datacenter-Catalog.pdf` (inglês) e `docs/Advanced-Datacenter-Catalogo.pdf` (português); por omissão faz os dois (precisa das fontes Segoe UI do Windows). A versão impressa vem de `mod_version` (ou do argumento, por exemplo `0.7` antes de subir a versão). Os PDFs não estão no git: anexa os dois à release no GitHub. O catálogo tem:
- um índice com o número de cada página (clicável) e marcadores no PDF;
- um capítulo "Getting started" com os passos da primeira rede;
- 13 capítulos, um por parte do mod (rede, servidores, armazenamento, SAN, logística, cloud, energia, refrigeração, máquinas, multiblocos, chips, componentes, minérios). Cada um abre com como funciona, uma caixa de factos principais e uma screenshot, e divide-se em subsecções;
- em cada bloco e item: ícone, nome, id, descrição, onde é usado ("Used in", das receitas e das tags) e todas as receitas desenhadas (mesa de crafting, fornalha e máquinas, com tempo, FE e probabilidades de binning);
- as plantas dos multiblocos no capítulo dos multiblocos;
- um apêndice de referência rápida (discos, RAID, servidores, calor, máquinas, opções).

Os capítulos e as descrições em inglês estão em `CHAPTERS` e `D`, no próprio script; os textos em português estão em `tools/catalog_pt.py` (os capítulos alinham pela ordem, e as listas de itens vêm do inglês). Os nomes vêm dos ficheiros de língua do mod e, para o vanilla em português, do índice de assets descarregado pelo Gradle. Um item novo que não esteja em nenhum capítulo, ou sem descrição em português, dá um aviso.

Usa as texturas do mod e as do Minecraft vanilla, que vêm do jar `build/moddev/artifacts/*client-extra*.jar` (corre `./gradlew build` antes). Precisa do `reportlab` (`pip install reportlab`). Corre o script depois de `generate_assets.py` e `render_icons.py`.
