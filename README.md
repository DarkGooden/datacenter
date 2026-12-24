# Advanced Datacenter

*por ZetrixPT*

Um mod de armazenamento digital para **Minecraft 1.21.1 (NeoForge)** com o tema de um datacenter a sério: racks de servidores com discos HDD/SSD/NVMe, cabos de fibra ótica que brilham, um controlador de rede alimentado a FE, terminais de armazenamento e um sistema de **calor e refrigeração**.

Inspirado no Applied Energistics 2, mas com identidade própria: em vez de canais, gere **energia, temperatura e fiabilidade**.

![Datacenter de dia](docs/wiki/images/screenshots/shot_front_day.png)

| Racks à noite | Terminal |
|---|---|
| ![Racks à noite](docs/wiki/images/screenshots/shot_close_night.png) | ![Terminal](docs/wiki/images/screenshots/gui_terminal.png) |

![Blocos e itens](docs/wiki/images/gallery.png)

## Descarregar

- **[CurseForge](https://www.curseforge.com/minecraft/mc-mods/advanced-datacenter)**: a versão mais recente, aprovada (a app da CurseForge e o Prism Launcher instalam-na)
- **[Lançamentos no GitHub](https://github.com/DarkGooden/datacenter/releases/latest)**: o jar e o catálogo em PDF
- **[Wiki](https://github.com/DarkGooden/datacenter/wiki)** em português e inglês
- **Modpacks** feitos à volta do mod, na CurseForge: [Uptime](https://www.curseforge.com/minecraft/modpacks/uptime) e [Uptime Advanced](https://www.curseforge.com/minecraft/modpacks/uptime-advanced) ([código](https://github.com/DarkGooden/uptime))

Problemas e sugestões: [Issues](https://github.com/DarkGooden/datacenter/issues).

## Novidades da v0.11.0 — Operações

- **Tickets de incidente**: ondas de calor, disparo dos geradores, fontes avariadas e fibra cortada, com prazo e coordenadas no chat
- **A tua empresa cresce**: Garagem → Colocation → Hyperscaler pela faturação; os clientes Enterprise querem um fornecedor de Colocation
- **Fornecedor de Hardware**: compra peças com as esmeraldas dos clientes, mais ofertas em cada fase
- **Classificação** entre empresas: `/sla`, `/sla top`, scoreboard e temporadas
- **Temperatura ambiente por dimensão**: na Lua e em órbita os racks arrefecem de graça, no Nether e em Vénus aquecem

## Novidades da v0.9.0

- A **crypto** (Consola Cripto, DataCoin e Carteiras) fica desligada por agora: volta numa versão futura

## Novidades da v0.8.3

- Com pouca geração, a energia reparte-se por igual: o chiller já não fica sem nada

## Novidades da v0.8.2

- **Banco de Baterias** carrega antes de o controlador encher, e mantém o controlador a 10 %
- **Chiller** com margem: já não liga e desliga a cada tick

## Novidades da v0.8.1

- **Calor com equilíbrio**: cada carga estabiliza numa temperatura; o Chiller descansa quando não há calor
- **Falhas de SLA perdoadas** a cada ciclo limpo: um apagão já não cancela um contrato
- **Receitas de início** sem materiais distantes; correções no Gestor de Stock e no Fornecedor de Padrões
- **Bot de teste** `/dcbot` para jogar os modpacks por comandos (desligado por defeito)

## Novidades da v0.8

- **DataCoin** (desligado na 0.9.0): as GPUs mineram uma moeda com halving; saldo da rede, moeda em item e **Carteiras** com dono
- **Consola Cripto**: mercado com preço variável contra esmeraldas, loja de componentes e **aluguer de cloud** (núcleos temporários)
- **Clientes novos**: alojamento com picos de carga e aluguer de armazenamento
- **Padrões com fluidos de saída**: o autocrafting faz os fluidos em falta
- **Wiki em inglês**, 3 avanços novos, Jade nas consolas

## Novidades da v0.7

- **Terminal sem Fios**, **Emissor de Nível**, **Gestor de Stock** e módulos controlados por redstone
- **Fluidos na rede**: guardados nos discos, movidos pelos módulos e pela Porta de Acesso
- **Padrões de processamento**: receitas de máquina definidas pelo jogador, com fluidos, num Fornecedor de Padrões
- **Contenção de corredores**: Painéis de Contenção dão +25 % de arrefecimento por corredor
- **Clientes**: contratos de alojamento com SLA de uptime, pagos em esmeraldas numa Consola de Faturação
- Sons próprios, 12 avanços e o **Manual do Datacenter** no jogo; licença MIT

## Novidades da v0.6

- **Corredor quente/frio**: a orientação das unidades in-row conta e racks que aspiram o ar quente de outros aquecem mais
- **PUE** no Ecrã NOC: (TI + refrigeração) / TI
- **Cloud**: Gateway Cloud + Terminal Cloud em qualquer dimensão, com latência e custo em FE
- **Autocrafting com máquinas**: as máquinas do mod e de outros mods (`craftMachines`) numa Interface de Máquinas

## Funcionalidades (v0.1)

- **Server Rack**: armário de servidores realista com 2 blocos de altura e 8 slots; cada disco aparece como um servidor 2U com LEDs por baia; porta de vidro fumado que abre (agachar + usar).
- **Discos HDD / SSD / NVMe**: diferente capacidade, calor e consumo.
- **Network Controller**: buffer de FE, descobre a rede, mostra o estado ao clicar.
- **Storage Terminal**: grelha com pesquisa, scroll, contagens compactas (1.2K, 3M...).
- **Fiber Optic Cable**: liga tudo, brilha no escuro.
- **Servidores 2U** com **CPU** (velocidade), **RAM** (cache, sessões, tarefas; ECC contra corrupção) e **overclock**.
- **Autocrafting** de qualquer receita da mesa de crafting e de fundição (fornalhas numa Interface de Máquinas), com intermédios automáticos; **GPUs** aceleram.
- **Módulos de importação/exportação** com filtro para baús e máquinas.
- **Ecrã NOC** com estatísticas e gráficos ao vivo.
- **Cooling Unit**: arrefece racks encostados.
- **Calor**: acima de 70 °C o rack limita escrita; a 100 °C desliga (**CASUAL**) ou corrompe dados (**HARDCORE**). Configurável no ecrã de config do jogo.

## Documentação

A documentação completa está na **[wiki](docs/wiki/Home.md)**:

- [Primeiros passos](docs/wiki/Primeiros-Passos.md)
- [Blocos e itens](docs/wiki/Blocos-e-Itens.md)
- [Calor e refrigeração](docs/wiki/Calor-e-Refrigeracao.md)
- [Cloud](docs/wiki/Cloud.md)
- [Energia](docs/wiki/Energia.md)
- [Receitas](docs/wiki/Receitas.md)
- [Configuração](docs/wiki/Configuracao.md)
- [Arquitetura (dev)](docs/wiki/Arquitetura.md)
- [Desenvolvimento (dev)](docs/wiki/Desenvolvimento.md)
- [Roadmap](docs/wiki/Roadmap.md)

## Compilar

Requer **JDK 21**.

```bash
export JAVA_HOME="C:/Program Files/Android/openjdk/jdk-21.0.8"   # ou outro JDK 21
./gradlew build          # jar em build/libs/advanced-datacenter-<versão>.jar
./gradlew runClient      # abre o jogo com o mod
```

Ver [Desenvolvimento](docs/wiki/Desenvolvimento.md) para testes automáticos, geração de assets e screenshots.

## Licença

[MIT](LICENSE): podes usar, alterar e distribuir o mod (também em modpacks), desde que mantenhas o aviso de copyright.
