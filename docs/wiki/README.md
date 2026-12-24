<!-- Índice da pasta: cópia de Home.md (gerada). Editar Home.md e copiar. -->
# Advanced Datacenter — Wiki

[English](en/Home.md)

Bem-vindo à wiki do **Advanced Datacenter** (por ZetrixPT), um mod de armazenamento digital para Minecraft **1.21.1 / NeoForge** onde constróis e geres um datacenter: racks, discos, fibra ótica, energia e refrigeração.

![Datacenter](images/screenshots/shot_front_day.png)

## Para jogadores

| Página | Conteúdo |
|---|---|
| [Primeiros passos](Primeiros-Passos.md) | Montar a primeira rede, passo a passo |
| [Blocos e itens](Blocos-e-Itens.md) | Tudo o que o mod adiciona |
| [Calor e refrigeração](Calor-e-Refrigeracao.md) | Temperatura, corredor quente/frio, contenção, chillers, imersão, PUE |
| [Clientes e faturação](Contratos-e-Faturacao.md) | Contratos com SLA, uptime e pagamentos |
| [DataCoin](DataCoin.md) | Desligado na 0.9.0 (volta numa versão futura) |
| [Energia](Energia.md) | Consumo de FE e como alimentar a rede |
| [Servidores e computação](Servidores-e-Computacao.md) | Chassis, placas-mãe, instalação do SO, CPU, RAM, GPU |
| [Storage Array](Storage-Array.md) | Prateleiras de 12 discos com RAID 0/1/5/6/10 |
| [SAN](SAN.md) | Volumes (LUNs) e mapeamento de terminais, módulos e autocrafting |
| [Cloud](Cloud.md) | Terminais em qualquer dimensão, com latência |
| [Produção](Producao.md) | Minérios, ligas, máquinas e o modo simples/realista |
| [Multiblocos](Multiblocos.md) | Forno de arco, puxador de cristais e sala limpa |
| [Fabrico de chips](Fabrico-de-Chips.md) | Do quartzo ao CPU: litografia e binning |
| [Autocrafting](Autocrafting.md) | Fabricar itens a partir da rede |
| [Importação, exportação e máquinas](Importacao-e-Exportacao.md) | Módulos em baús, fornalhas no autocrafting |
| [Receitas](Receitas.md) | Como fabricar cada bloco e item |
| [Configuração](Configuracao.md) | Todas as opções e o que fazem |

📘 **Catálogo em PDF** (português e inglês), com um capítulo por parte do mod e todos os blocos, itens, receitas e plantas: anexado a cada [release](https://github.com/DarkGooden/datacenter/releases/latest)

⬇️ **Descarregar:** [CurseForge](https://www.curseforge.com/minecraft/mc-mods/advanced-datacenter) ou [lançamentos no GitHub](https://github.com/DarkGooden/datacenter/releases/latest). Modpacks na CurseForge: [Uptime](https://www.curseforge.com/minecraft/modpacks/uptime) e [Uptime Advanced](https://www.curseforge.com/minecraft/modpacks/uptime-advanced) ([código](https://github.com/DarkGooden/uptime)).

## Para quem desenvolve

| Página | Conteúdo |
|---|---|
| [Arquitetura](Arquitetura.md) | Como o código está organizado e como a rede funciona |
| [Desenvolvimento](Desenvolvimento.md) | Compilar, testar, gerar assets e screenshots |
| [Roadmap](Roadmap.md) | O que vem a seguir |

## Estado atual

**Versão 0.11.0** — *Operações*: tickets de incidente (onda de calor, disparo dos geradores, fonte avariada, fibra cortada), fases da empresa (Garagem, Colocation, Hyperscaler), Fornecedor de Hardware, classificação `/sla top` e temperatura ambiente por dimensão. **0.10.1** — guia no jogo (GuideME) com cenas 3D, avanços de incidente, os cabos aceitam FE de outros mods e a carga do datacenter tem prioridade. **0.10.0** — o Mainframe Exascale, objetivo final. **0.9.0** — a crypto (Consola Cripto, DataCoin e Carteira) fica desligada por agora. **0.8.3** — energia repartida por igual até aos 10 %; o chiller guarda a margem sem energia. **0.8.2** — o banco de baterias carrega antes de o controlador encher; chiller com margem. **0.8.1** — correções dos playtests: calor com equilíbrio, falhas de SLA perdoadas, receitas de início sem materiais distantes, bot de teste. **0.8.0** — *Economia*: DataCoin minerado com as GPUs, carteiras, mercado, loja e aluguer de cloud; clientes com picos de carga e aluguer de armazenamento; padrões com fluidos de saída; wiki em inglês. **0.7.0** — *Automação*: Terminal sem Fios, redstone (Emissor de Nível, Gestor de Stock), fluidos na rede, padrões de processamento com fluidos, contenção de corredores, clientes com SLA e faturação, sons, avanços e o Manual no jogo. **0.6.0** — *Advanced Datacenter*: corredor quente/frio, PUE, cloud entre dimensões e máquinas (do mod e de outros mods) no autocrafting. **0.5.0** — datacenter real à GregTech: minérios e ligas, máquinas e multiblocos, fabrico de chips com litografia e binning, servidores bare metal com instalação de SO, SAN com volumes e mapeamento, energia própria. Antes disso: RAID, fitas, autocrafting, NOC.
