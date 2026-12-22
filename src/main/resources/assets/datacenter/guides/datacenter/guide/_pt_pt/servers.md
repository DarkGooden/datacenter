---
navigation:
  title: "Servidores"
  icon: server_1u
  parent: index.md
  position: 30
item_ids:
  - datacenter:server_rack
  - datacenter:server_1u
  - datacenter:server_2u
  - datacenter:server_4u
  - datacenter:motherboard_single
  - datacenter:motherboard_dual
  - datacenter:cpu_basic
  - datacenter:cpu_pro
  - datacenter:cpu_extreme
  - datacenter:ram_16gb
  - datacenter:ram_64gb
  - datacenter:ram_16gb_ecc
  - datacenter:ram_64gb_ecc
  - datacenter:gpu_basic
  - datacenter:gpu_pro
  - datacenter:os_compute
  - datacenter:os_storage
  - datacenter:os_hypervisor
---

# Servidores

Um **Rack** tem 8 lugares. Um **servidor** é um chassis com peças dentro: abre o rack e clica no servidor para o encher.

**O que um servidor precisa, pela ordem em que ele verifica**

1. **Placa-mãe**: single (1 CPU, 4 RAM) ou dual (2 CPUs, 8 RAM). Entra primeiro, o resto encaixa nela.
2. **CPU**: Basic 8, Pro 16 ou Extreme 64 núcleos.
3. **RAM**: pelo menos um módulo.
4. **Disco de arranque**: um HDD, SSD ou NVMe vazio.
5. **Sistema operativo**: de uma pen de instalação, que recuperas. Leva 20 s, com o rack ligado e abaixo de crítico.

Depois diz **A correr**, e o LED do servidor fica verde.

**O que faz cada SO**

| SO | Dá à rede |
|---|---|
| Armazenamento | espaço dos seus discos, sem núcleos |
| Computação | todos os núcleos do CPU (contratos, autocrafting, terminal) |
| Hipervisor | as duas coisas, a 75 % |

Uma rede sem nenhum servidor de computação não consegue abrir o terminal. A maior parte dos teus servidores deve correr o
**SO de computação**.

**LEDs do rack**

- **verde**: bem · **laranja**: mais de 70 °C, não aceita itens novos · **vermelho a piscar**: 100 °C, crítico e desligado
- **vermelho escuro**: sem controlador ou sem energia

<RecipeFor id="server_rack" />

<RecipeFor id="os_compute" />
