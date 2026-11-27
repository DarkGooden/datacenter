# Changelog

## 0.2.0 — por lançar
Racks com aspeto de datacenter real.

- Server Rack passa a ser um armário de **2 blocos de altura** com **8 slots** (era 1 bloco, 4 baias)
- Cada disco aparece como um servidor 2U (HDD 3.5", SSD 2.5", NVMe U.2) com LED por baia; slots vazios mostram painéis cegos
- Texturas do rack a 32 px/bloco: estrutura preta, calhas furadas, switch no topo, vidro fumado, porta traseira perfurada
- Novas texturas dos discos (HDD 3.5", SSD 2.5", M.2 NVMe) e ícone do rack no inventário
- Ventoinhas contam em qualquer metade (até 10); `passiveCooling` por defeito 0.03 → 0.06
- GUI do rack reorganizado para 8 slots

## 0.1.0 — 2026-11-27
Primeira versão jogável.

- Server Rack (4 baias, porta de vidro, LEDs de atividade)
- Discos HDD, SSD, NVMe
- Network Controller (FE, descoberta de rede, deteção de conflito)
- Storage Terminal (pesquisa, scroll, inserir/extrair)
- Fiber Optic Cable (brilha)
- Cooling Fan, Creative Power Supply, Circuit Board
- Sistema de calor com estados Online / Limitado / Crítico
- Dificuldade CASUAL / HARDCORE configurável no jogo
- Traduções en_us, pt_br, pt_pt
- Ferramentas: gerador de assets, renders de ícones, datapacks de teste, screenshots automáticas
