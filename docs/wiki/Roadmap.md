# Roadmap

## ✅ v0.1 — MVP
- Server Rack com 4 baias, porta de vidro, LEDs animados (BER)
- Discos HDD / SSD / NVMe (data components)
- Network Controller com FE, descoberta da rede, conflito de controladores
- Storage Terminal com pesquisa, scroll, ações de clique
- Fiber Optic Cable com brilho
- Calor, limitação, crítico, ventoinhas, modo CASUAL/HARDCORE
- Config em jogo, traduções EN/PT, receitas
- Testes automáticos de servidor e screenshots

## ✅ v0.2 — Aspeto de datacenter real
- Rack de 2 blocos (tipo 42U) com 8 slots, servidores 2U, LEDs por baia, painéis cegos
- Switch modular, consola KVM, unidade de refrigeração in-row, UPS, fibra OM4

## 🚧 v0.3 — Computação
- [x] Servidores 2U com CPU, RAM e discos; GUI própria
- [x] CPU = débito da rede e velocidade do crafting
- [x] RAM = cache, sessões de terminal, tamanho das tarefas
- [x] Autocrafting com planeamento recursivo
- [x] Overclock e RAM ECC
- [x] Ecrã NOC com gráficos ao vivo
- [x] GPUs no slot PCIe (crafting em paralelo)
- [x] Módulos de importação/exportação com filtro
- [x] Fornalhas no autocrafting (Interface de Máquinas)
- [x] Alto-forno e defumador no autocrafting
- [x] Máquinas de outros mods no autocrafting (e as máquinas deste mod)

## 🚧 v0.4 — Fiabilidade
- [x] RAID 1 por servidor (espelho, reconstrução automática, proteção no hardcore)
- [x] Tape Library (arquivo frio, cartuchos LTO)
- [x] Ordenação no terminal (quantidade, nome, mod) e pesquisa por `@mod`
- [x] Storage Array: prateleira de 12 discos com RAID 0/1/5/6/10, hot spares e reconstrução
- [x] JEI: categorias para as 11 máquinas, catalisadores e páginas de informação (multiblocos, SAN, SO)
- [x] JEI: botão + no terminal pede o autocrafting da receita

## 🚧 v0.5 — Datacenter real (à GregTech)
- [x] Minérios, ligas e formas de metal com tags `c:` (estanho, prata, bauxite, bronze, aço, electrum, solda)
- [x] Máquinas a FE e três multiblocos (forno de arco, puxador de cristais, sala limpa de litografia)
- [x] Fabrico de chips: wafers, fotomáscaras, gravação, dies, binning por qualidade (DUV/EUV)
- [x] Energia própria: gerador a combustão, cabos de cobre, banco de baterias (UPS)
- [x] Modo de receitas SIMPLE / REALISTIC
- [x] Servidores bare-metal: chassis 1U/2U/4U, placas-mãe single/dual socket
- [x] Sistema operativo: instalação a partir de media, papéis (computação, armazenamento, hipervisor)
- [x] SAN: volumes (LUNs) com nome, mapeamento obrigatório a terminais, módulos e autocrafting

## 🔭 Mais tarde
- [x] Chiller arrefecido a água
- [x] Gerador de backup e autonomia da UPS
- [x] Torre de arrefecimento (multibloco) e refrigeração por imersão

## ✅ v0.6 — Advanced Datacenter
- [x] Nome do mod: **Advanced Datacenter** (id interno `datacenter`), autor ZetrixPT
- [x] Corredor quente/frio: orientação das unidades in-row e recirculação de ar quente
- [x] Métrica PUE no Ecrã NOC e no controlador
- [x] Cloud: Gateway Cloud, Terminal Cloud (qualquer dimensão, com latência e custo em FE), Cartão de Ligação
- [x] Autocrafting com as máquinas do mod e de outros mods (`craftMachines`)

## ✅ v0.6.1 — Fiabilidade e integração
- [x] Sem armazenamento dentro de armazenamento; autocrafting não gasta itens especiais
- [x] Fila de autocrafting que não bloqueia; tarefas paradas retiradas
- [x] Cloud: chunks da rede inteira com tickets próprios
- [x] Performance: equipamentos por tick, terminal só com diferenças
- [x] **Porta de Acesso**: a rede como inventário para tubos e funis de outros mods
- [x] Fila de tarefas no terminal: cancelar uma tarefa só (e `/datacenter cancel`)
- [x] Filtros dos módulos: lista negra, por tag e "manter N em stock"
- [x] Permissões em multiplayer: dono da rede e membros (separador Acesso da Consola SAN)

## ✅ v0.7 — Automação
- [x] Licença MIT
- [x] Rede percorrida só quando muda; autocrafting numa classe própria
- [x] **Terminal sem Fios**: direto perto do gateway, pela cloud mais longe
- [x] **Redstone**: Emissor de Nível e módulos controlados por sinal
- [x] **Gestor de Stock**: autocrafting "manter em stock"
- [x] **Jade**: estado da rede ao olhar para os blocos
- [x] **Fluidos na rede**: guardados nos discos, arrays e fitas (1 balde = 1 item), baldes no terminal, módulos e Porta de Acesso
- [x] **Sons próprios** (rede liga/desliga, tarefa terminada, reconstrução terminada, alarme), **avanços** (12) e **Manual do Datacenter** no jogo
- [x] **Contenção de corredores**: Painéis de Contenção sobre o corredor frio e o quente, +25 % de arrefecimento a ar cada
- [x] **Clientes**: contratos de alojamento com SLA, Consola de Faturação e pagamento em esmeraldas
- [x] **Padrões de processamento**: receitas de máquinas definidas pelo jogador, com fluidos, num Fornecedor de Padrões

## ✅ v0.8 — Economia
- [x] **DataCoin**: mineração com as GPUs (halving, mais calor), saldo da rede e moeda em item
- [x] **Carteira** com dono; mercado com preço variável contra esmeraldas; loja de componentes
- [x] Padrões com **fluidos de saída**; o planeador faz os fluidos em falta
- [x] Clientes novos: **aluguer de armazenamento** e **alojamento com picos** de carga
- [x] Conquistas novas, Jade para as consolas, GPUs a minerar podem queimar em HARDCORE
- [x] Mais usos para o DataCoin: **aluguer de cloud** (núcleos temporários)

## ✅ v0.11 — Operações
- [x] **Tickets de incidente**: ondas de calor, disparo dos geradores, fontes avariadas e fibra cortada, com prazo
- [x] **Empresa**: fases Garagem, Colocation e Hyperscaler pela faturação; Enterprise só a partir de Colocation (opcional)
- [x] **Fornecedor de Hardware**: loja de peças em esmeraldas, com mais ofertas em cada fase
- [x] **Classificação** entre empresas (`/sla top`, scoreboard) e temporadas
- [x] **Temperatura ambiente** por dimensão: datacenters na Lua e em órbita arrefecem de graça

## ✅ Lançamento público (beta)
- [x] Repositório público, wiki no GitHub (português e inglês)
- [x] CurseForge: aprovado desde a 0.9.0 (2026-12-20); o projeto do Modrinth foi apagado a 2026-12-22
- [x] Modpacks [Uptime e Uptime Advanced](https://github.com/DarkGooden/uptime) à volta do mod

## 🔭 Ideias
- [ ] Opiniões dos jogadores da beta (Issues) e afinação do equilíbrio
