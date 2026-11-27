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
- [ ] Máquinas de outros mods no autocrafting

## 🚧 v0.4 — Fiabilidade
- [x] RAID 1 por servidor (espelho, reconstrução automática, proteção no hardcore)
- [x] Tape Library (arquivo frio, cartuchos LTO)
- [x] Ordenação no terminal (quantidade, nome, mod) e pesquisa por `@mod`
- [x] Storage Array: prateleira de 12 discos com RAID 0/1/5/6/10, hot spares e reconstrução
- [ ] JEI/EMI: transferir receitas para o terminal

## 🔭 Mais tarde
- [ ] Refrigeração a água: chiller, torre de arrefecimento, imersão
- [ ] Corredor quente/frio (direção das unidades de refrigeração importa)
- [ ] UPS e gerador de backup reais (não criativos)
- [ ] Acesso "cloud" entre dimensões com latência
- [ ] Métrica PUE do datacenter
