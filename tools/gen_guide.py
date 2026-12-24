"""Writes the in-game guide (GuideME, data-driven: no code and no hard dependency) into the mod's assets.

    assets/datacenter/guideme_guides/guide.json              the guide's definition (id datacenter:guide)
    assets/datacenter/guides/datacenter/guide/<page>.md      English, the fallback for every language
    assets/datacenter/guides/datacenter/guide/_pt_pt|_pt_br/  Portuguese

Pages are written below, both languages side by side; @scene:<name>@ puts a 3D scene in. Multiblock scenes come from the
same layer drawings as the wiki (docs/wiki/en/Multiblocks.md), so they cannot drift apart from the text by hand.
Item ids listed in a page open it with G (GuideME's key) from the inventory. generate_assets.py runs this too.
"""
import json
import os

HERE = os.path.dirname(os.path.abspath(__file__))
ASSETS = os.path.join(HERE, "..", "src", "main", "resources", "assets", "datacenter")
OUT = os.path.join(ASSETS, "guides", "datacenter", "guide")

# ---- 3D scenes ---------------------------------------------------------------------------------------------------

def block(id, x, y, z, **props):
    p = "".join(f' p:{k}="{v}"' for k, v in props.items())
    ns = id if ":" in id else "datacenter:" + id
    return f'  <Block id="{ns}" x="{x}" y="{y}" z="{z}"{p} />'

def rack(x, y, z, facing):
    return [block("server_rack", x, y, z, facing=facing, half="lower", open="false"),
            block("server_rack", x, y + 1, z, facing=facing, half="upper", open="false")]

def box(a, b, color, text):
    return f'  <BoxAnnotation min="{a}" max="{b}" color="{color}" thickness="0.05">{text}</BoxAnnotation>'

def scene(parts, zoom=3):
    return "\n".join([f'<GameScene zoom="{zoom}" interactive={{true}}>', *parts, "</GameScene>"])

LEGEND = {"H": ("heatproof_casing", {}), "E": ("graphite_electrode", {}), "K": ("heating_coil", {}),
          "Q": ("quartz_crucible", {}), "G": ("cleanroom_glass", {}), "R": ("cleanroom_casing", {}),
          "W": ("cleanroom_casing", {}), "F": ("hepa_filter", {}), "L": ("duv_lens", {}), "T": ("tower_casing", {}),
          "V": ("tower_fan", {}), "~": ("minecraft:water", {})}

def structure(layers, controller, zoom, cut=False):
    """layers bottom to top, each a list of rows (row 0 = front, z 0), as in the wiki. C is the controller.
    cut: without the side wall next to the camera (above the floor), to see inside."""
    parts = []
    for y, rows in enumerate(layers):
        for z, row in enumerate(rows):
            for x, c in enumerate(row):
                if cut and y > 0 and x == len(row) - 1:
                    continue
                if c == "C":
                    parts.append(block(controller, x, y, z, facing="north", active="false"))
                elif c in LEGEND:
                    parts.append(block(LEGEND[c][0], x, y, z, **LEGEND[c][1]))
    return scene(parts, zoom)

ARC = [["HHH", "HHH", "HHH"], ["HCH", "H.H", "HHH"], ["HHH", "EEE", "HHH"]]
PULLER = [["HHH", "HHH", "HHH"], ["KCK", "KQK", "KKK"], ["HGH", "G.G", "HGH"], ["HHH", "HHH", "HHH"]]
LITHO = [["RRRRR"] * 5, ["WWCWW", "W...W", "W.L.W", "W...W", "WWWWW"], ["WWWWW", "W...W", "W...W", "W...W", "WWWWW"],
         ["RRRRR", "RFFFR", "RFFFR", "RFFFR", "RRRRR"]]
TOWER = [["TTT", "TTT", "TTT"], ["TCT", "T~T", "TTT"], ["TTT", "T.T", "TTT"], ["TTT", "T.T", "TTT"], ["TTT", "TVT", "TTT"]]

def first_datacenter():
    # the camera looks from the north-east: x grows to the LEFT on screen
    p = [block("combustion_generator", 5, 0, 0, facing="north", active="true"),
         block("power_cable", 4, 0, 0, east="true", west="true"),
         block("controller", 3, 0, 0, facing="north", active="true"),
         block("fiber_cable", 2, 0, 0, east="true", west="true"),
         *rack(1, 0, 0, "north"),
         block("terminal", 0, 0, 0, facing="north")]
    return scene(p, 3.5)

def aisles(lang):
    cold, hot = ("Cold aisle", "Hot aisle") if lang == "en" else ("Corredor frio", "Corredor quente")
    p = []
    for x in range(3):
        p += rack(x, 0, 0, "south")       # front to the cold aisle at z 1-2
        p += rack(x, 0, 3, "north")
        p += [block("containment_panel", x, 2, z) for z in (1, 2)]
    p += [block("cooling_fan", 3, 0, 0, facing="south"), block("cooling_fan", 3, 0, 3, facing="north")]
    # carpets mark the aisles on the floor (the boxes only add a tooltip where the shaders of a pack hide them)
    for x in range(3):
        p += [block("minecraft:light_blue_carpet", x, 0, z) for z in (1, 2)]
        p += [block("minecraft:red_carpet", x, 0, z) for z in (-1, 4)]
    p += [box("0 0 1", "3 2 3", "#4080ff", cold), box("0 0 -1", "3 2 0", "#ff5030", hot),
          box("0 0 4", "3 2 5", "#ff5030", hot)]
    return scene(p, 2.5)

def chiller():
    p = [*rack(0, 0, 0, "north"), *rack(1, 0, 0, "north"), block("immersion_tank", 0, 0, 1, facing="north", active="true"),
         block("chiller", 3, 0, 0, facing="north", active="true"), block("minecraft:water", 4, 0, 0)]
    return scene(p, 3)

def storage():
    return scene([block("storage_array", 0, 0, 0, facing="north"), block("storage_array", 0, 1, 0, facing="north"),
                  block("fiber_cable", 1, 0, 0, east="true", west="true"), *rack(2, 0, 0, "north"),
                  block("tape_library", 3, 0, 0, facing="north"), block("san_console", 4, 0, 0, facing="north")], 3)

def mainframe():
    return scene([*rack(0, 0, 0, "north"), *rack(1, 0, 0, "north"), block("fiber_cable", 2, 0, 0, east="true", west="true"),
                  block("exascale_mainframe", 3, 0, 0, facing="north", online="true")], 3)

SCENES = {"first": lambda l: first_datacenter(), "aisles": aisles, "chiller": lambda l: chiller(),
          "storage": lambda l: storage(), "mainframe": lambda l: mainframe(),
          "arc": lambda l: structure(ARC, "arc_furnace_controller", 3),
          "puller": lambda l: structure(PULLER, "crystal_puller_controller", 2.5),
          "litho": lambda l: structure(LITHO, "lithography_controller", 2),
          "tower": lambda l: structure(TOWER, "cooling_tower_controller", 2),
          "puller_cut": lambda l: structure(PULLER, "crystal_puller_controller", 2.5, True),
          "litho_cut": lambda l: structure(LITHO, "lithography_controller", 2, True),
          "tower_cut": lambda l: structure(TOWER, "cooling_tower_controller", 2, True)}

# ---- pages -------------------------------------------------------------------------------------------------------
# (id, icon, parent, item ids, (title en, body en), (title pt, body pt)); order = position

PAGES = [
 ("index", "manual", None, ["manual"],
  ("Advanced Datacenter", """Build a **real datacenter**: racks, servers, power, heat and paying customers.

Everything hangs off one network. A **Controller** runs it, **fiber** joins it up, **servers** give it cores and space,
**power** keeps it up and **cooling** keeps it from cooking itself. Then customers pay you, as long as you stay online.

@scene:first@

**In order:**

1. [Getting started](getting-started.md): the first rack and terminal
2. [Power](power.md): generators, cables, batteries and power budgets
3. [Servers](servers.md): what goes in a server and what each OS does
4. [Heat and cooling](heat.md): why racks shut down and how to stop it
5. [Storage](storage.md): arrays, RAID, spares and tape
6. [Contracts](contracts.md): customers, SLA and counting cores
7. [Automation](autocrafting.md): buses, patterns and autocrafting
8. [Chip fab](fab.md) and [Multiblocks](multiblocks.md): your own CPUs
9. [Cloud](cloud.md): your network from other dimensions
10. [Endgame](endgame.md): the Exascale Mainframe

Something went wrong? See [Incidents](incidents.md).
"""),
  ("Advanced Datacenter", """Constrói um **datacenter a sério**: racks, servidores, energia, calor e clientes que pagam.

Tudo está preso a uma só rede. Um **Controlador** manda nela, a **fibra** liga-a, os **servidores** dão-lhe núcleos e
espaço, a **energia** mantém-na de pé e o **arrefecimento** não a deixa cozer. Depois os clientes pagam, enquanto
estiveres online.

@scene:first@

**Por ordem:**

1. [Primeiros passos](getting-started.md): o primeiro rack e o terminal
2. [Energia](power.md): geradores, cabos, baterias e contas de energia
3. [Servidores](servers.md): o que leva um servidor e o que faz cada SO
4. [Calor e arrefecimento](heat.md): porque é que os racks se desligam e como evitar
5. [Armazenamento](storage.md): arrays, RAID, discos de reserva e fitas
6. [Contratos](contracts.md): clientes, SLA e contas de núcleos
7. [Automação](autocrafting.md): buses, padrões e autocrafting
8. [Fábrica de chips](fab.md) e [Multiblocos](multiblocks.md): os teus próprios CPUs
9. [Nuvem](cloud.md): a tua rede a partir de outras dimensões
10. [Fim de jogo](endgame.md): o Mainframe Exascale

Correu alguma coisa mal? Vê os [Incidentes](incidents.md).
""")),

 ("getting-started", "controller", "index", ["controller", "fiber_cable", "terminal"],
  ("Getting Started", """@scene:first@

From left to right: a **Combustion Generator** makes power, a **Power Cable** takes it to the **Controller**, and
**Fiber** joins the Controller to a **Rack** with a **Terminal** next to it.

- One **Controller** per network. Two on the same network conflict and shut it down.
- **Fiber** carries the network, **power cable** carries FE. Racks, terminals and the controller also pass the network on
  when they touch.
- The **Terminal** opens only while the network is online and has compute cores (a server with the
  [compute OS](servers.md)).

<RecipeFor id="controller" />

<RecipeFor id="fiber_cable" />
"""),
  ("Primeiros Passos", """@scene:first@

Da esquerda para a direita: um **Gerador a Combustão** faz energia, um **Cabo de Energia** leva-a ao **Controlador**, e a
**Fibra** liga o Controlador a um **Rack** com um **Terminal** ao lado.

- Um **Controlador** por rede. Dois na mesma rede entram em conflito e desligam-na.
- A **fibra** leva a rede, o **cabo de energia** leva FE. Racks, terminais e o controlador também passam a rede quando se
  tocam.
- O **Terminal** só abre com a rede online e com núcleos de computação (um servidor com o
  [SO de computação](servers.md)).

<RecipeFor id="controller" />

<RecipeFor id="fiber_cable" />
""")),

 ("power", "combustion_generator", "index", ["combustion_generator", "power_cable", "battery_bank"],
  ("Power", """Every rack, server, machine and cooler uses **FE**. When the network runs out, everything stops at once and every
contract logs an outage.

**The generator that comes with the mod**

A **Combustion Generator** gives 60 FE/t and burns 1 coal every 80 s. It is enough for the garage, not for a datacenter.

<RecipeFor id="combustion_generator" />

**Do the sums before you grow**

| What | FE/t |
|---|---|
| Controller | 10 |
| Rack | 5 |
| CPU: Basic / Pro / Extreme | 4 / 8 / 16 each |
| Water-Cooled Chiller | 80 |
| Immersion tank | 10 |
| Arc Furnace | 120 |

Three Enterprise contracts and the Mainframe want about 640 cores: over 400 FE/t of servers alone.

**Bring your own power**

**Power Cable** takes FE from other mods too: a Powah reactor or Magmator, Mekanism, Create: New Age, solar panels. Put
their generator against the cable. Fuel you do not have to mine beats a bigger coal pile.

**Priorities**

The datacenter's own load (controller, racks, cooling) is served before the factory's machines, so a hungry arc furnace
no longer takes your customers down.

**Battery Bank**

It holds 2,000,000 FE and feeds the network when generators fall short. It only charges with what is left over, so build
one more generator than you need. Connect it to the **controller** with power cable.

<RecipeFor id="battery_bank" />
"""),
  ("Energia", """Cada rack, servidor, máquina e arrefecedor gasta **FE**. Quando a rede fica sem energia, tudo pára ao mesmo tempo e
cada contrato regista uma falha.

**O gerador que vem com o mod**

Um **Gerador a Combustão** dá 60 FE/t e queima 1 carvão a cada 80 s. Chega para a garagem, não para um datacenter.

<RecipeFor id="combustion_generator" />

**Faz as contas antes de crescer**

| O quê | FE/t |
|---|---|
| Controlador | 10 |
| Rack | 5 |
| CPU: Basic / Pro / Extreme | 4 / 8 / 16 cada |
| Chiller | 80 |
| Tanque de imersão | 10 |
| Forno de Arco | 120 |

Três contratos Enterprise e o Mainframe pedem cerca de 640 núcleos: mais de 400 FE/t só em servidores.

**Traz energia de fora**

O **Cabo de Energia** também aceita FE de outros mods: um reator ou Magmator do Powah, o Mekanism, o Create: New Age,
painéis solares. Encosta o gerador ao cabo. Combustível que não tens de minar vale mais do que um monte maior de carvão.

**Prioridades**

A carga do datacenter (controlador, racks, arrefecimento) é servida antes das máquinas da fábrica, por isso um forno de
arco guloso já não deita abaixo os teus clientes.

**Banco de Baterias**

Guarda 2 000 000 FE e alimenta a rede quando os geradores não chegam. Só carrega com o que sobra: faz um gerador a mais do
que precisas. Liga-o ao **controlador** com cabo de energia.

<RecipeFor id="battery_bank" />
""")),

 ("servers", "server_1u", "index",
  ["server_rack", "server_1u", "server_2u", "server_4u", "motherboard_single", "motherboard_dual", "cpu_basic", "cpu_pro",
   "cpu_extreme", "ram_16gb", "ram_64gb", "ram_16gb_ecc", "ram_64gb_ecc", "gpu_basic", "gpu_pro", "os_compute",
   "os_storage", "os_hypervisor"],
  ("Servers", """A **Rack** has 8 server slots. A **server** is a chassis with parts inside; open the rack and click a server to fill it.

**What a server needs, in the order it checks**

1. **Motherboard**: single (1 CPU, 4 RAM) or dual (2 CPUs, 8 RAM). It goes in first, the rest sits on it.
2. **CPU**: Basic 8, Pro 16 or Extreme 64 cores.
3. **RAM**: at least one module.
4. **Boot drive**: a blank HDD, SSD or NVMe.
5. **Operating system**: from an install stick, which you get back. It takes 20 s, with the rack powered and not critical.

Then it says **Running**, and the server's LED turns green.

**What each OS does**

| OS | Gives the network |
|---|---|
| Storage | space from its data drives, no cores |
| Compute | all its CPU cores (contracts, autocrafting, the terminal) |
| Hypervisor | both, at 75 % |

A network with no compute server cannot open its terminal. Most of your servers should run the **compute OS**.

**LEDs on the rack**

- **green**: fine · **orange**: over 70 °C, takes no new items · **blinking red**: 100 °C, critical and shut down
- **dark red**: no controller or no power

<RecipeFor id="server_rack" />

<RecipeFor id="os_compute" />
"""),
  ("Servidores", """Um **Rack** tem 8 lugares. Um **servidor** é um chassis com peças dentro: abre o rack e clica no servidor para o encher.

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
""")),

 ("heat", "cooling_fan", "index",
  ["cooling_fan", "containment_panel", "chiller", "immersion_tank", "dielectric_coolant", "cooling_tower_controller",
   "tower_casing", "tower_fan"],
  ("Heat and Cooling", """Servers turn power into heat. Each rack settles at a temperature that depends on **what runs in it** and **how much
cooling it gets**. Over **70 °C** it takes no new items; at **100 °C** it goes **critical** and shuts down until it is
back under 70 °C.

**Fans: aisles matter**

Racks breathe in at the front (the door) and blow hot air out the back. A **cooling fan** beside a rack works fully when it
faces the same way as the rack, and half as well when it blows into the hot aisle.

@scene:aisles@

Put rows **front to front** so they share a cold aisle (blue) and never breathe each other's hot air (red). Panels over the
cold aisle add 25 % to all air cooling, and 25 % more over the hot aisle.

<Row>
  <RecipeFor id="cooling_fan" />
  <RecipeFor id="containment_panel" />
</Row>

**Chiller and immersion: full racks**

A rack full of dual servers with Extreme CPUs needs more than fans.

- A **Water-Cooled Chiller** cools every rack and array within 8 blocks and splits its cooling between them. Put a water
  source next to it and it fills itself.
- An **Immersion Cooling Tank** next to a rack takes a big share of that rack's heat on its own. Fill it with bottles of
  dielectric coolant.

@scene:chiller@

In the scene: racks, an immersion tank behind the first one, and a chiller with a water source beside it. Both need power.

**Cooling tower**

Chillers near a **Cooling Tower** cool twice as much and stop using their own water. See [Multiblocks](multiblocks.md).

<Row>
  <RecipeFor id="chiller" />
  <RecipeFor id="immersion_tank" />
</Row>
"""),
  ("Calor e Arrefecimento", """Os servidores transformam energia em calor. Cada rack estabiliza numa temperatura que depende do **que corre lá dentro** e
de **quanto arrefecimento recebe**. Acima de **70 °C** não aceita itens novos; aos **100 °C** fica **crítico** e desliga-se
até voltar abaixo dos 70 °C.

**Ventoinhas: os corredores contam**

Os racks aspiram pela frente (a porta) e sopram ar quente por trás. Uma **ventoinha** ao lado de um rack trabalha a 100 %
quando está virada para o mesmo lado que ele, e a metade quando sopra para o corredor quente.

@scene:aisles@

Põe as filas **frente a frente**, a partilhar um corredor frio (azul), e nunca a respirar o ar quente umas das outras
(vermelho). Os painéis sobre o corredor frio dão mais 25 % a todo o arrefecimento a ar, e mais 25 % sobre o corredor quente.

<Row>
  <RecipeFor id="cooling_fan" />
  <RecipeFor id="containment_panel" />
</Row>

**Chiller e imersão: racks cheios**

Um rack cheio de servidores dual com CPUs Extreme precisa de mais do que ventoinhas.

- Um **Chiller** arrefece todos os racks e arrays a 8 blocos e divide o arrefecimento por eles. Encosta-lhe uma fonte de
  água e ele enche-se sozinho.
- Um **Tanque de Imersão** encostado a um rack tira-lhe, sozinho, uma grande parte do calor. Enche-o com frascos de fluido
  dielétrico.

@scene:chiller@

Na cena: os racks, um tanque de imersão atrás do primeiro, e um chiller com uma fonte de água ao lado. Ambos gastam energia.

**Torre de arrefecimento**

Os chillers perto de uma **Torre de Arrefecimento** arrefecem o dobro e deixam de gastar a sua água. Vê os
[Multiblocos](multiblocks.md).

<Row>
  <RecipeFor id="chiller" />
  <RecipeFor id="immersion_tank" />
</Row>
""")),

 ("storage", "storage_array", "index",
  ["storage_array", "hdd_drive", "ssd_drive", "nvme_drive", "tape_library", "lto_tape", "san_console"],
  ("Storage", """Items live on **drives**. A server with the **storage OS** shares its data drives; a **Storage Array** is a cabinet of 12
bays made only for that.

@scene:storage@

**RAID in an array**

The array joins its drives into one **volume** and picks a RAID level. RAID5 needs at least **3 drives** and survives one
dying; the rest of the drives hold the data and the space of one goes to parity.

**Hot spares: the surprise**

A drive you put in an array **after it holds items** does not add space. It becomes a **hot spare** and takes over by
itself when another drive dies. To get more space, build **another array** and fill it before you start using it.

**Tape and SAN**

- A **Tape Library** with **LTO tapes** is slow and huge: good for what you hardly use.
- The **SAN Console** splits storage into volumes (LUNs) and decides who sees what.

**The terminal says "No SAN volume mapped"?** By default new storage and new terminals belong to no volume. Place a **SAN
Console**, assign each device to a LUN and map that LUN to the terminal. (The Uptime pack turns this off.)

<RecipeFor id="storage_array" />
"""),
  ("Armazenamento", """Os itens vivem em **discos**. Um servidor com o **SO de armazenamento** partilha os seus discos de dados; um **Storage
Array** é um armário de 12 baías só para isso.

@scene:storage@

**RAID num array**

O array junta os discos num **volume** e escolhe um nível de RAID. O RAID5 pede pelo menos **3 discos** e aguenta a morte
de um: os outros guardam os dados e o espaço de um vai para a paridade.

**Discos de reserva: a surpresa**

Um disco que metes num array **depois de ele ter itens** não dá mais espaço. Fica como **hot spare** (reserva) e entra
sozinho quando outro morre. Para mais espaço, monta **outro array** e enche-o antes de o começares a usar.

**Fitas e SAN**

- Uma **Biblioteca de Fitas** com **fitas LTO** é lenta e enorme: boa para o que quase não usas.
- A **Consola SAN** divide o armazenamento em volumes (LUNs) e decide quem vê o quê.

**O terminal diz que não tem nenhum volume SAN mapeado?** Por omissão, o armazenamento e os terminais novos não pertencem a
nenhum volume. Põe uma **Consola SAN**, atribui cada dispositivo a uma LUN e mapeia essa LUN no terminal. (O pack Uptime
tem isto desligado.)

<RecipeFor id="storage_array" />
""")),

 ("contracts", "billing_console", "index",
  ["billing_console", "contract_basic", "contract_business", "contract_enterprise", "contract_burst", "contract_storage", "hardware_supplier"],
  ("Customers and Contracts", """Put contracts in a **Billing Console** on the network. Each one runs in cycles of 20 minutes: if the service was up long
enough for its **SLA**, the customer pays in emeralds.

**Counting cores**

Every running contract **reserves cores**. Only servers running the **compute OS** count (a hypervisor counts 75 %), added
up over the whole network.

| Contract | Cores |
|---|---|
| Basic | 8 |
| Burst | 16, and more during a spike |
| Business | 32 |
| Enterprise | 128 |
| Storage | none: it rents free space instead |

If the network does not have enough cores, **every contract fails at once**. Add it up before you sign: three Enterprise
contracts need 384 cores.

**When a cycle fails**

- A cycle below the SLA is a **breach**: less pay. A clean cycle wipes an old breach.
- Too many breaches and the customer **cancels**: the contract is gone.
- What brings the service down: no power, a critical rack with your compute servers, or too few cores.

The console shows each contract's uptime. Keep power and cooling with room to spare before signing the big ones.

**Your company**

What customers pay is your company's **revenue**: a **Garage** start-up becomes a **Colocation** provider at 120 and a
**Hyperscaler** at 1200. The **Hardware Supplier** sells parts for emeralds, with more offers at each stage, and in the
Uptime packs Enterprise customers only sign with a Colocation provider. Type `/sla` to see your company and `/sla top` for
the leaderboard.

<Row>
  <RecipeFor id="billing_console" />
  <RecipeFor id="contract_basic" />
  <RecipeFor id="hardware_supplier" />
</Row>
"""),
  ("Clientes e Contratos", """Põe contratos numa **Consola de Faturação** ligada à rede. Cada um corre em ciclos de 20 minutos: se o serviço esteve em
cima tempo suficiente para o seu **SLA**, o cliente paga em esmeraldas.

**Contar núcleos**

Cada contrato a correr **reserva núcleos**. Só contam os servidores com o **SO de computação** (um hipervisor conta 75 %),
somados em toda a rede.

| Contrato | Núcleos |
|---|---|
| Básico | 8 |
| Burst | 16, e mais durante um pico |
| Business | 32 |
| Enterprise | 128 |
| Armazenamento | nenhum: aluga espaço livre |

Se a rede não tiver núcleos que cheguem, **todos os contratos falham ao mesmo tempo**. Soma antes de assinar: três
contratos Enterprise pedem 384 núcleos.

**Quando um ciclo falha**

- Um ciclo abaixo do SLA é uma **falha**: pagam menos. Um ciclo limpo apaga uma falha antiga.
- Falhas a mais e o cliente **cancela**: perdes o contrato.
- O que deita o serviço abaixo: falta de energia, um rack crítico com os servidores de computação, ou núcleos a menos.

A consola mostra o uptime de cada contrato. Tem energia e arrefecimento a sobrar antes de assinares os grandes.

**A tua empresa**

O que os clientes pagam é a **faturação** da tua empresa: uma start-up de **Garagem** passa a fornecedor de **Colocation**
aos 120 e a **Hyperscaler** aos 1200. O **Fornecedor de Hardware** vende peças por esmeraldas, com mais ofertas em cada
fase, e nos packs Uptime os clientes Enterprise só assinam com um fornecedor de Colocation. Escreve `/sla` para veres a
empresa e `/sla top` para a classificação.

<Row>
  <RecipeFor id="billing_console" />
  <RecipeFor id="contract_basic" />
  <RecipeFor id="hardware_supplier" />
</Row>
""")),

 ("autocrafting", "pattern_provider", "index",
  ["import_bus", "export_bus", "stock_keeper", "level_emitter", "pattern_provider", "processing_pattern", "machine_interface"],
  ("Automation", """The network can move items and craft on its own.

- **Import Bus** and **Export Bus**: against a chest or a machine, pull items in or push them out. Filter what they move.
- **Stock Keeper**: keeps a set amount of an item in the network, crafting more when it runs low.
- **Level Emitter**: redstone when an item is above or below a level.
- **Pattern Provider** with **Processing Patterns**: put it against any machine (this mod's or another's) and the network
  can run that machine as part of autocrafting. Patterns take items and fluids, in and out.

Autocrafting uses the network's **compute cores**: more cores, more crafts at once.

<Row>
  <RecipeFor id="pattern_provider" />
  <RecipeFor id="processing_pattern" />
</Row>
"""),
  ("Automação", """A rede sabe mover itens e fabricar sozinha.

- **Bus de Importação** e **de Exportação**: encostados a um baú ou a uma máquina, metem itens na rede ou tiram-nos.
  Filtra o que movem.
- **Stock Keeper**: mantém uma quantidade de um item na rede e manda fazer mais quando está a acabar.
- **Level Emitter**: dá redstone quando um item passa acima ou abaixo de um nível.
- **Fornecedor de Padrões** com **Padrões de Processamento**: encosta-o a qualquer máquina (deste mod ou de outro) e a rede
  usa-a no autocrafting. Os padrões levam itens e fluidos, a entrar e a sair.

O autocrafting usa os **núcleos de computação** da rede: mais núcleos, mais coisas ao mesmo tempo.

<Row>
  <RecipeFor id="pattern_provider" />
  <RecipeFor id="processing_pattern" />
</Row>
""")),

 ("fab", "silicon_wafer", "index",
  ["crusher", "alloy_furnace", "metal_press", "wiremill", "assembler", "chemical_reactor", "wafer_saw", "chip_tester",
   "silicon_wafer", "silicon_boule", "metallurgical_silicon", "photoresist", "cpu_die", "cpu_package", "circuit_board"],
  ("Chip Fab", """Simple recipes make chips at a crafting table. The fab makes better ones, and in realistic packs it is the only way.

**The chain**

1. **Arc Furnace**: quartz dust and coal dust → metallurgical silicon
2. **Chemical Reactor**: silicon → polysilicon; also photoresist, boards and coolant
3. **Crystal Puller**: polysilicon and redstone → a silicon boule
4. **Wafer Saw**: boule → wafers
5. **Lithography**: a wafer, photoresist and a **photomask** → an exposed wafer, then etched into dies
6. **Assembler**: dies → packages
7. **Chip Tester**: packages → CPUs, GPUs and RAM, sorted by quality

The arc furnace, crystal puller and lithography are [multiblocks](multiblocks.md); the rest are single blocks. Dusts,
plates and wires come from the crusher, metal press and wiremill, alloys from the alloy furnace.

**Quality and binning**

Every die carries a **quality**. The tester rolls each chip's grade: better quality, better odds. The lens decides most of
it:

- the **DUV** lens gives about 40 % quality: mostly Basic, some Pro
- the **EUV** lens gives about 85 %: around one in five chips comes out **Extreme**

A closed **clean room** keeps dust off the wafers. Chips that fail turn into controller chips or scrap that goes back in.

**Machines and power**

The factory shares power with the datacenter, which is served first. Give the factory its own surplus, or it will run
slowly whenever your racks are busy.
"""),
  ("Fábrica de Chips", """As receitas simples fazem chips na mesa. A fábrica faz melhores, e nos packs realistas é a única maneira.

**A cadeia**

1. **Forno de Arco**: pó de quartzo e pó de carvão → silício metalúrgico
2. **Reator Químico**: silício → polissilício; também fotorresiste, placas e fluido dielétrico
3. **Puxador de Cristal**: polissilício e redstone → um lingote de silício (boule)
4. **Serra de Wafers**: boule → wafers
5. **Litografia**: um wafer, fotorresiste e uma **fotomáscara** → um wafer exposto, que depois se grava em dies
6. **Montadora**: dies → pacotes
7. **Testador de Chips**: pacotes → CPUs, GPUs e RAM, separados por qualidade

O forno de arco, o puxador e a litografia são [multiblocos](multiblocks.md); o resto são blocos únicos. Pós, chapas e fios
vêm do triturador, da prensa e da trefiladora, e as ligas do forno de ligas.

**Qualidade e binning**

Cada die tem uma **qualidade**. O testador sorteia o grau de cada chip: melhor qualidade, melhores hipóteses. Quem decide
quase tudo é a lente:

- a lente **DUV** dá cerca de 40 % de qualidade: quase tudo Basic, alguns Pro
- a lente **EUV** dá cerca de 85 %: perto de um em cada cinco chips sai **Extreme**

Uma **sala limpa** fechada tira o pó dos wafers. Os chips que falham viram controller chips ou sucata que volta à cadeia.

**Máquinas e energia**

A fábrica partilha a energia com o datacenter, que é servido primeiro. Dá à fábrica o seu próprio excedente, ou ela anda
devagar sempre que os racks estão ocupados.
""")),

 ("multiblocks", "arc_furnace_controller", "index",
  ["arc_furnace_controller", "heatproof_casing", "graphite_electrode", "crystal_puller_controller", "quartz_crucible",
   "heating_coil", "lithography_controller", "cleanroom_casing", "cleanroom_glass", "hepa_filter", "duv_lens", "euv_lens"],
  ("Multiblocks", """Big machines are built around a **controller** with a screen. If a block is wrong, the controller's screen names it:
layer, row and column, counting from its face. Drag the scenes to look around;
the second one of each pair has a wall open.

**Electric Arc Furnace** (3×3×3): 22 heat-proof casings, 3 graphite electrodes on top. The middle stays empty.

@scene:arc@

**Crystal Puller** (3×4×3): heating coils around a quartz crucible, clean glass around the growth chamber.

<Row>
@scene:puller@

@scene:puller_cut@
</Row>

**Lithography clean room** (5×4×5): clean room panels, glass or a door in the walls, HEPA filters in the ceiling and the
**lens** in the middle. DUV or EUV, one at a time.

<Row>
@scene:litho@

@scene:litho_cut@
</Row>

**Cooling Tower** (3×5×3): tower casings, a fan on top and a water source in the second layer. It makes every chiller within
16 blocks cool twice as much and save its water.

<Row>
@scene:tower@

@scene:tower_cut@
</Row>
"""),
  ("Multiblocos", """As máquinas grandes constroem-se à volta de um **controlador** com ecrã. Se um bloco estiver errado, o ecrã diz qual:
camada, fila e coluna, a contar da face dele. Arrasta as cenas para veres por
todos os lados; a segunda de cada par tem uma parede aberta.

**Forno de Arco Elétrico** (3×3×3): 22 carcaças refratárias, 3 elétrodos de grafite em cima. O meio fica vazio.

@scene:arc@

**Puxador de Cristal** (3×4×3): bobinas de aquecimento à volta de um cadinho de quartzo, e vidro limpo à volta da câmara.

<Row>
@scene:puller@

@scene:puller_cut@
</Row>

**Sala limpa da Litografia** (5×4×5): painéis de sala limpa, vidro ou uma porta nas paredes, filtros HEPA no teto e a
**lente** no meio. DUV ou EUV, uma de cada vez.

<Row>
@scene:litho@

@scene:litho_cut@
</Row>

**Torre de Arrefecimento** (3×5×3): carcaças da torre, uma ventoinha em cima e uma fonte de água na segunda camada. Cada
chiller a 16 blocos passa a arrefecer o dobro e a poupar a água.

<Row>
@scene:tower@

@scene:tower_cut@
</Row>
""")),

 ("cloud", "cloud_gateway", "index", ["cloud_gateway", "cloud_terminal", "cloud_link_card", "wireless_terminal"],
  ("Cloud", """A **Cloud Gateway** on your network lets you reach it from **any dimension**: put a **Cloud Terminal** at your outpost,
link it with a **Cloud Link Card**, and you have your items on the Moon.

- Far away costs FE and adds latency: the terminal answers slower.
- The gateway and the terminal both need the network online and powered.
- A **Wireless Terminal** is a terminal in your pocket, in range of the network.

<Row>
  <RecipeFor id="cloud_gateway" />
  <RecipeFor id="cloud_terminal" />
</Row>
"""),
  ("Nuvem", """Um **Cloud Gateway** na tua rede deixa-te chegar-lhe de **qualquer dimensão**: põe um **Cloud Terminal** no teu posto
avançado, liga-o com um **Cloud Link Card**, e tens os teus itens na Lua.

- Longe custa FE e dá latência: o terminal responde mais devagar.
- O gateway e o terminal precisam os dois da rede online e com energia.
- Um **Terminal Sem Fios** é um terminal no bolso, ao alcance da rede.

<Row>
  <RecipeFor id="cloud_gateway" />
  <RecipeFor id="cloud_terminal" />
</Row>
""")),

 ("endgame", "exascale_mainframe", "index", ["exascale_mainframe", "uptime_award"],
  ("The Exascale Mainframe", """The end goal: a supercomputer that stays up for a whole day while three Enterprise customers depend on it.

@scene:mainframe@

**1. Bring it online**

Connect the **Exascale Mainframe** to the network with fiber. It is online while the network has **256 cores more than your
contracts reserve**. With three Enterprise contracts (384 cores) you need **640 cores**: for example 6 Extreme CPUs in dual
servers and 16 Pro CPUs.

**2. Five nines for a day**

Now keep three Enterprise contracts running and the service up for **20 minutes in a row**. One second down starts over.
Use the Mainframe to see the count.

**Before you start the clock**

- Power with a margin of a few hundred FE/t, not coal you have to top up by hand
- Every compute rack under 70 °C with a chiller and immersion
- No other contracts on the console: they reserve cores too

<RecipeFor id="exascale_mainframe" />
"""),
  ("O Mainframe Exascale", """O objetivo final: um supercomputador que fica online um dia inteiro enquanto três clientes Enterprise dependem dele.

@scene:mainframe@

**1. Pô-lo online**

Liga o **Mainframe Exascale** à rede com fibra. Fica online enquanto a rede tiver **mais 256 núcleos do que os que os
contratos reservam**. Com três contratos Enterprise (384 núcleos) precisas de **640 núcleos**: por exemplo 6 CPUs Extreme
em servidores dual e 16 CPUs Pro.

**2. Cinco noves durante um dia**

Agora mantém três contratos Enterprise a correr e o serviço em cima durante **20 minutos seguidos**. Um segundo em baixo
recomeça a contagem. Usa o Mainframe para a veres.

**Antes de começares a contar**

- Energia com umas centenas de FE/t de margem, e não carvão que tens de repor à mão
- Todos os racks de computação abaixo dos 70 °C, com chiller e imersão
- Nenhum outro contrato na consola: também reservam núcleos

<RecipeFor id="exascale_mainframe" />
""")),

 ("incidents", "level_emitter", "index", [],
  ("Incidents", """In a real datacenter every outage ends in a **blameless post-mortem**: what happened, why, and what changes. The mod marks
each kind of incident the first time it happens to you, and the Uptime packs open a quest that explains it.

| Incident | What to check first |
|---|---|
| **Rack critical** | [Heat](heat.md): fans on the right side, panels over aisles, a chiller for full racks |
| **Blackout** | [Power](power.md): fuel, a hungry machine on the grid, a battery bank |
| **SLA breach** | [Contracts](contracts.md): was the network down, or short of cores? |
| **Oversold** | [Contracts](contracts.md): reserved cores against compute cores |
| **Customer cancelled** | Spare power, spare cooling and spare cores before the next contract |
| **Drive became a spare** | [Storage](storage.md): build another array for more space |

A server that says it is not running tells you why on its own screen, in order: motherboard, CPU, RAM, boot drive, OS.

**Tickets**

On servers with incidents on (the Uptime packs), a network that runs contracts sometimes gets a **ticket** in chat, with
a deadline. Click the coordinates to see where.

| Ticket | Fix |
|---|---|
| **Heat wave** (+15 °C for 3 min) | Cooling with headroom: no rack may go critical |
| **Generator trip** (90 s) | Battery banks: only they feed the controller |
| **Failed power supply** | Use a **PSU module** on the rack |
| **Cut fibre** | Put a cable back. A second fibre path keeps you up meanwhile |

`/sla tickets` lists the open ones. Met tickets count for your company.
"""),
  ("Incidentes", """Num datacenter a sério, cada falha acaba num **post-mortem sem culpados**: o que aconteceu, porquê, e o que muda. O mod
marca cada tipo de incidente da primeira vez que te acontece, e os packs Uptime abrem uma quest que o explica.

| Incidente | O que ver primeiro |
|---|---|
| **Rack crítico** | [Calor](heat.md): ventoinhas do lado certo, painéis nos corredores, um chiller para racks cheios |
| **Apagão** | [Energia](power.md): combustível, uma máquina gulosa na rede, um banco de baterias |
| **Falha de SLA** | [Contratos](contracts.md): a rede esteve em baixo, ou faltaram núcleos? |
| **Vendido a mais** | [Contratos](contracts.md): núcleos reservados contra núcleos de computação |
| **Cliente cancelou** | Energia, arrefecimento e núcleos a sobrar antes do próximo contrato |
| **Disco ficou de reserva** | [Armazenamento](storage.md): monta outro array para mais espaço |

Um servidor que não está a correr diz porquê no seu próprio ecrã, por ordem: placa-mãe, CPU, RAM, disco de arranque, SO.

**Tickets**

Nos servidores com incidentes ligados (os packs Uptime), uma rede com contratos recebe às vezes um **ticket** no chat,
com prazo. Clica nas coordenadas para ver onde.

| Ticket | Como resolver |
|---|---|
| **Onda de calor** (+15 °C durante 3 min) | Arrefecimento com folga: nenhum rack pode ficar crítico |
| **Disparo dos geradores** (90 s) | Baterias: só elas alimentam o controlador |
| **Fonte avariada** | Usa um **módulo PSU** no rack |
| **Fibra cortada** | Volta a pôr o cabo. Um segundo caminho de fibra segura-te entretanto |

`/sla tickets` mostra os abertos. Os tickets resolvidos contam para a tua empresa.
""")),
]


def render(body, lang):
    for name, make in SCENES.items():
        body = body.replace(f"@scene:{name}@", make(lang))
    assert "@scene:" not in body, body
    return body


def write(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write(text)


def main():
    seen = {}
    known = {f[:-5] for f in os.listdir(os.path.join(ASSETS, "models", "item"))}
    write(os.path.join(ASSETS, "guideme_guides", "guide.json"), json.dumps({
        "item_settings": {
            "display_name": {"translate": "guide.datacenter.title"},
            "tooltip_lines": [{"translate": "guide.datacenter.tooltip", "color": "gray"}]}}, indent=2) + "\n")
    for pos, (pid, icon, parent, items, en, pt) in enumerate(PAGES):
        for i in items:
            assert i in known, f"{pid}: unknown item {i}"
            assert i not in seen, f"{i} is in both {seen[i]} and {pid}"
            seen[i] = pid
        assert icon in known, f"{pid}: unknown icon {icon}"
        for folder, lang, (title, body) in (("", "en", en), ("_pt_pt", "pt", pt), ("_pt_br", "pt", pt)):
            head = ["---", "navigation:", f"  title: {json.dumps(title, ensure_ascii=False)}", f"  icon: {icon}"]
            if parent:
                head.append(f"  parent: {parent}.md")
            head.append(f"  position: {pos * 10}")
            if items:
                head += ["item_ids:"] + [f"  - datacenter:{i}" for i in items]
            head += ["---", "", f"# {title}", ""]
            write(os.path.join(OUT, folder, pid + ".md"), "\n".join(head) + "\n" + render(body, lang).strip() + "\n")
    print(f"guide: {len(PAGES)} pages in 3 languages, {len(seen)} items open it with G")


if __name__ == "__main__":
    main()
