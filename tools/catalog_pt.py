"""Portuguese texts of the PDF catalogue (tools/make_catalog.py --lang pt).

Chapters line up with make_catalog.CHAPTERS by position: only the texts are here, the item lists come from the English
chapters, so a new item only has to be listed once.
"""

UI = {
    "doc_title": "Advanced Datacenter — Catálogo de blocos, itens e receitas",
    "footer": "Advanced Datacenter — catálogo v{v}",
    "subtitle": "Catálogo de blocos, itens, receitas e máquinas",
    "byline": "por ZetrixPT · Minecraft 1.21.1 / NeoForge · versão {v}",
    "cover": "Capa",
    "contents": "Índice",
    "chapter": "CAPÍTULO {n}",
    "key_facts": "Factos principais",
    "used_in": "Usado em: ",
    "and_more": "e mais {n}",
    "no_recipe": "Sem receita própria: obtém-se como subproduto, por binning ou noutra máquina.",
    "crafting": "Mesa de crafting",
    "smelting": "Fornalha / alto-forno",
    "binning": " — binning (DUV / EUV)",
    "simple_only": "[só no modo SIMPLE]",
    "realistic_only": "[só no modo REALISTIC]",
    "any": " (qualquer)",
    "or": " ou ",
    "tool": "ferramenta",
    "blueprints": "Plantas",
    "blueprints_hint": "A camada 1 é a de baixo; a linha de cima de cada camada é a frente (para onde o controlador C olha). "
                       "O ecrã do controlador aponta o primeiro bloco em falta.",
    "layer": "Camada {n}",
    "reference": "Apêndice: referência rápida",
    "quick_reference": "Referência rápida",
    "intro": ("O Advanced Datacenter é um mod de armazenamento digital construído como um datacenter a sério: racks de servidores "
              "bare-metal com placa-mãe, CPUs, RAM e sistema operativo; storage arrays com RAID; bibliotecas de fitas; uma SAN com "
              "volumes e mapeamento; corredores quente e frio, chillers, imersão e a métrica PUE; terminais cloud em qualquer "
              "dimensão. Tudo sai de cadeias de produção ao estilo GregTech, do minério de estanho a um CPU classificado numa sala "
              "limpa de litografia."),
    "how_to_read": ("Como ler este catálogo: cada capítulo começa por explicar como funciona essa parte do mod e os seus números "
                    "principais, e depois lista os blocos e itens. Cada entrada mostra o ícone, o nome e o id, uma descrição, onde é "
                    "usado e todas as receitas que o fazem. As receitas marcadas [só no modo SIMPLE] ou [só no modo REALISTIC] "
                    "dependem da opção recipeMode; as receitas de máquinas mostram o tempo e a energia."),
}

D = {
    "server_rack": "Armário de dois blocos com 8 slots de servidor, porta de vidro e LEDs por baía. Aquece com os discos, CPUs e GPUs.",
    "controller": "O cérebro da rede: recebe FE, descobre os blocos ligados, gere a cache de RAM, o orçamento de I/O e o autocrafting. Um por rede.",
    "terminal": "Consola KVM para ver, guardar e tirar itens dos LUNs mapeados; separador de autocrafting.",
    "fiber_cable": "Cabo de fibra ótica OM4 que liga os blocos da rede (não leva energia).",
    "cooling_fan": "Unidade de refrigeração in-row: tira 0,05 °/tick a cada rack ou array em que encosta (100 % virada como o rack, 75 % de lado, 50 % virada para o corredor quente).",
    "noc_display": "Ecrã de parede com o estado da rede: energia, PUE, armazenamento, CPU, RAM, cache e tarefas.",
    "import_bus": "Puxa itens, e fluidos de tanques, do bloco em que está montado para a rede (com filtro e controlo por redstone).",
    "export_bus": "Envia os itens do filtro, ou o fluido de um balde, da rede para o bloco em que está montado (controlo por redstone).",
    "machine_interface": "Deixa o autocrafting usar as fornalhas, as máquinas deste mod e as de outros mods encostadas (craftMachines).",
    "level_emitter": "Dá sinal de redstone conforme a quantidade de um item na rede: pelo menos N ou menos de N, por item ou por tag.",
    "stock_keeper": "Mantém até 9 itens em stock: põe tarefas de autocrafting na fila sempre que a rede tem menos do que a quantidade marcada.",
    "access_port": "Mostra a rede a tubos, funis e máquinas de outros mods como um só inventário (host SAN): itens e fluidos entram e saem por todos os lados.",
    "cloud_gateway": "Publica a rede para os Terminais Cloud em qualquer sítio (host SAN, 40 FE/t, mantém carregados os chunks da rede).",
    "cloud_terminal": "Terminal de Armazenamento que chega a um Gateway Cloud de qualquer dimensão: 0,3 s por ida e volta (1 s entre dimensões), 200 FE por ação.",
    "cloud_link_card": "Usa-se num Gateway Cloud e depois nos Terminais Cloud, para os emparelhar.",
    "wireless_terminal": "Um Terminal de Armazenamento na mão, ligado a um Gateway Cloud.",
    "manual": "Um livro com o essencial do mod em 18 páginas: energia, rede, servidores, SAN, calor, armazenamento, automação, cloud, chips, fluidos, contenção, clientes, padrões e DataCoin.",
    "crypto_console": "Escolhe quanto das GPUs de computação minera DataCoin; mostra o saldo e o preço, e passa moedas para itens, carteiras, esmeraldas e a loja.",
    "datacoin": "A moeda do datacenter, minerada pelas GPUs. A recompensa cai para metade a cada 1000 moedas mineradas no mundo. Não tem receita.",
    "wallet": "Guarda DataCoin como saldo. Fica de quem a usa primeiro; qualquer um lhe paga, só o dono a esvazia.",
    "containment_panel": "Vidro com moldura para fechar um corredor: por cima do corredor frio ou do quente dá +25 % de arrefecimento a ar aos racks e arrays desse corredor.",
    "billing_console": "Corre até 9 contratos de clientes: verifica o serviço a cada segundo e paga as esmeraldas dos clientes para a rede a cada ciclo.",
    "hardware_supplier": "Vende peças pelas esmeraldas que os clientes pagam; mais ofertas à medida que a empresa cresce de Garagem para Colocation e Hyperscaler.",
    "contract_basic": "Um cliente que aluga 8 núcleos de CPU com SLA de 95 %; paga 2 esmeraldas por ciclo de 20 minutos numa Consola de Faturação.",
    "contract_business": "Um cliente que aluga 32 núcleos de CPU com SLA de 99 %; paga 8 esmeraldas por ciclo.",
    "contract_enterprise": "Um cliente que aluga 128 núcleos de CPU com SLA de 99,9 %; paga 32 esmeraldas por ciclo.",
    "contract_burst": "Um cliente que aluga 16 núcleos de CPU e precisa de 64 nos picos de carga (um minuto a cada ~5); SLA de 97 %, 12 esmeraldas por ciclo.",
    "contract_storage": "Um cliente que aluga armazenamento: a rede mantém 262 144 itens de espaço livre; SLA de 99 %, 8 esmeraldas por ciclo.",
    "pattern_provider": "Encostado a qualquer máquina, leva até 9 Padrões de Processamento e deixa o autocrafting usá-los lá, com itens e fluidos.",
    "processing_pattern": "Uma receita de máquina definida por ti: até 9 itens e 3 fluidos para dentro, até 3 itens e 3 fluidos para fora. Usa-o para editar; agachar + usar limpa-o.",
    "tape_library": "Arquivo frio com 6 cartuchos LTO: capacidade enorme, sem calor, robot lento.",
    "storage_array": "Prateleira de 12 discos que forma um volume RAID 0/1/5/6/10 com hot spares e reconstrução.",
    "san_console": "Gestão da SAN: nomes dos 8 LUNs, atribuição de dispositivos, mapeamento de hosts, dono e membros.",
    "creative_power": "Fonte de FE infinita (só em criativo).",
    "combustion_generator": "Queima combustível de fornalha e produz 60 FE/t. Modo backup: só arranca quando as baterias descem abaixo de 30 %.",
    "battery_bank": "UPS de 2 M FE, entra e sai até 2000 FE/t; mostra a autonomia enquanto descarrega.",
    "power_cable": "Leva FE dos geradores e baterias às máquinas e ao controlador.",
    "chiller": "Arrefece todos os racks e arrays até 8 blocos (0,6 °/tick repartidos) enquanto tiver FE e água; x2 com uma torre de arrefecimento.",
    "immersion_tank": "Mergulha os racks e arrays encostados em líquido dielétrico: 0,25 °/tick cada, com uma bomba de 10 FE/t.",
    "cooling_tower_controller": "Multibloco 3x5x3: serve todos os chillers até 16 blocos (refrigeração x2, sem gastar a água deles). 100 FE/t.",
    "tower_casing": "Revestimento com persianas da torre de arrefecimento.",
    "tower_fan": "Ventoinha do topo da torre de arrefecimento.",
    "dielectric_coolant": "Líquido de refrigeração para os tanques de imersão (1000 mB por frasco).",
    "server_1u": "Chassis 1U: 2 baías de dados, sem PCIe, aquece x1,3.",
    "server_2u": "Chassis 2U: 4 baías de dados, 1 slot PCIe.",
    "server_4u": "Chassis 4U: 8 baías de dados, 2 slots PCIe, aquece só x0,8.",
    "motherboard_single": "1 socket de CPU e 4 slots DIMM.",
    "motherboard_dual": "2 sockets de CPU e 8 slots DIMM.",
    "os_compute": "Instala o SO de Computação: CPU, RAM e GPUs para o autocrafting; não exporta os discos.",
    "os_storage": "Instala o SO de Armazenamento: serve os discos de dados à rede.",
    "os_hypervisor": "Instala o Hipervisor: armazenamento e computação a 75 %.",
    "cpu_basic": "8 núcleos. Débito da rede e velocidade do autocrafting.",
    "cpu_pro": "16 núcleos, calor e energia x2.",
    "cpu_extreme": "64 núcleos, calor x5, energia x4.",
    "ram_16gb": "16 GB: cache, sessões de terminal e tamanho das tarefas.",
    "ram_64gb": "64 GB.",
    "ram_16gb_ecc": "16 GB ECC: protege os discos do servidor da corrupção em HARDCORE.",
    "ram_64gb_ecc": "64 GB ECC.",
    "gpu_basic": "+4 crafts por tick no autocrafting.",
    "gpu_pro": "+16 crafts por tick; aquece muito.",
    "hdd_drive": "8 192 itens, 32 tipos. Barato e fresco.",
    "ssd_drive": "32 768 itens, 63 tipos.",
    "nvme_drive": "131 072 itens, 63 tipos; quase 3x o calor de um SSD.",
    "lto_tape": "Cartucho de fita para a biblioteca: 1 M de itens.",
    "circuit_board": "Placa de circuito impresso, a base de quase todos os componentes.",
    "machine_casing": "Estrutura de aço comum às máquinas, ao gerador, ao banco de baterias, ao chiller e aos controladores dos multiblocos.",
    "heatproof_casing": "Paredes do Forno de Arco e do Puxador de Cristais: aguenta o calor do silício fundido.",
    "heating_coil": "O anel de resistências do Puxador de Cristais que mantém o cadinho fundido.",
    "graphite_electrode": "Três no forno de arco fazem o arco que reduz o quartzo a silício.",
    "quartz_crucible": "Guarda o silício fundido no centro do Puxador de Cristais.",
    "cleanroom_casing": "Painéis do chão, paredes e teto da Sala Limpa de Litografia.",
    "cleanroom_glass": "Janelas para as paredes da sala limpa e os lados do Puxador de Cristais.",
    "hepa_filter": "O teto filtrado 3x3 da sala limpa, que mantém o pó longe dos wafers.",
    "duv_lens": "Lente Deep-UV para a sala limpa: os wafers saem a 40 % de qualidade, por isso a maioria dos chips fica nas gamas baixas.",
    "euv_lens": "Lente Extreme-UV, feita a partir de uma DUV: 85 % de qualidade, binning muito melhor.",
    "metallurgical_silicon": "Silício a 98 % feito de quartzo e pó de carvão no forno de arco (ou sucata reciclada no triturador). Início da cadeia dos chips.",
    "polysilicon": "Silício purificado com ácido sulfúrico no reator químico; o puxador de cristais transforma-o num lingote.",
    "silicon_boule": "Lingote monocristalino do Puxador de Cristais; a serra corta-o em 8 wafers.",
    "silicon_wafer": "Um wafer virgem, pronto a ser exposto na sala limpa.",
    "silicon_scrap": "Restos da serra e chips que falharam o teste; o triturador volta a fazê-los silício metalúrgico.",
    "sulfuric_acid": "Feito de pó de enxofre no reator químico: purifica o silício e grava wafers e placas de circuito.",
    "photoresist": "Revestimento sensível à luz, gasto em cada exposição de um wafer.",
    "fiberglass_sheet": "Folha de fibra de vidro FR-4 do forno de ligas: a base de todas as placas de circuito.",
    "copper_clad_board": "Fibra de vidro com uma chapa de cobre, gravada em placas de circuito com ácido sulfúrico.",
    "blank_photomask": "Vidro e uma chapa de prata: a montadora desenha nela a máscara de CPU, GPU, DRAM ou NAND.",
    "heatsink": "Alhetas de alumínio para GPUs, discos NVMe e os blocos de refrigeração.",
    "fan_module": "Uma pequena ventoinha para chassis, GPUs, fontes de alimentação e os blocos de refrigeração.",
    "psu_module": "Fonte de alimentação de servidor: todos os chassis precisam de uma.",
    "hdd_platter": "Disco magnético para discos rígidos.",
    "hdd_motor": "Motor de eixo para discos rígidos e para a ventoinha da torre de arrefecimento.",
    "dram_chip": "Um chip de memória que passou no teste: pentes de RAM e GPUs.",
    "dram_chip_ecc": "Os melhores chips DRAM, bons o suficiente para memória ECC.",
    "nand_chip": "Memória flash para SSDs, discos NVMe e medias de instalação de SO.",
    "controller_chip": "Controlador embebido, classificado a partir dos CPUs mais fracos: discos, fitas, placas-mãe, medias de SO e o gateway cloud.",
    "cpu_package": "Um die de CPU no seu substrato. O testador classifica-o pela qualidade em CPU de 8, 16 ou 64 núcleos, controlador ou sucata.",
    "gpu_package": "Um die de GPU no seu substrato. O testador classifica-o em núcleo de GPU ou GPU Pro, ou sucata.",
    "gpu_core_basic": "Um núcleo de GPU classificado como modelo básico.",
    "gpu_core_pro": "Um núcleo de GPU da melhor gama, para a GPU Pro.",
}


def families(gp, d):
    """The generated descriptions (chips, ores, metals), in Portuguese."""
    chips = {"cpu": "CPU", "gpu": "GPU", "dram": "DRAM", "nand": "NAND flash"}
    for c, n in chips.items():
        d[f"photomask_{c}"] = f"O padrão do chip {n}. Fica no slot de ferramenta da sala limpa: não se gasta, leva 1 de dano por wafer."
        d[f"exposed_wafer_{c}"] = f"Um wafer de {n} depois da litografia. Leva a qualidade da lente, que decide o binning dos chips."
        d[f"etched_wafer_{c}"] = f"Um wafer de {n} gravado no reator químico; a serra corta-o em dies."
        d[f"{c}_die"] = f"Um chip {n} cortado do wafer, ainda nu; a montadora encapsula-o."
    ores = {"tin": ("estanho", "-24 a 96", "pedra"), "silver": ("prata", "-64 a 32", "ferro"), "bauxite": ("bauxite", "32 a 128", "pedra")}
    for m, (n, h, p) in ores.items():
        d[f"{m}_ore"] = f"Gera-se entre Y {h}. Precisa de picareta de {p} e dá {n} em bruto."
        d[f"deepslate_{m}_ore"] = f"Variante de ardósia do minério de {n}, mais fundo. Dá o mesmo."
        d[f"raw_{m}"] = ("Tritura-se em 2 pós (duplica o minério) ou funde-se num lingote." if m != "bauxite"
                         else "Minério de alumínio: tritura-se em pó de bauxite; só o forno de arco o reduz a alumínio.")
    notes = {"tin": "funde-se do minério, do estanho em bruto ou do pó", "silver": "funde-se do minério, da prata em bruto ou do pó",
             "bronze": "liga de cobre e estanho, do forno de ligas", "steel": "ferro e carvão endurecidos no forno de ligas ou de arco",
             "electrum": "liga de ouro e prata", "solder": "liga de estanho e prata para encapsular chips",
             "aluminum": "reduzido da bauxite no forno de arco"}
    for m in gp.INGOTS:
        d.setdefault(f"{m}_ingot", "Lingote" + (f": {notes[m]}." if m in notes else "."))
    for m in gp.DUSTS:
        d.setdefault(f"{m}_dust", "Moído no triturador." + (" Funde-se de volta num lingote." if m in gp.INGOTS or m in ("iron", "gold", "copper") else ""))
    for m in gp.PLATES:
        d.setdefault(f"{m}_plate", "Prensado de um lingote na prensa.")
    for m in gp.WIRES:
        d.setdefault(f"{m}_wire", "Trefilado de um lingote na trefiladora.")
    for m in gp.STORAGE_BLOCKS:
        d.setdefault(f"{m}_block", "Nove lingotes num bloco, para guardar; volta a dar os lingotes na mesa.")


# one entry per English chapter, same order; "subs" lists (title, intro) per English subsection
CHAPTERS = [
    {"title": "Primeiros passos", "caption": "O Terminal de Armazenamento de uma rede a funcionar",
     "intro": ["Uma rede a funcionar precisa de cinco coisas: energia, um controlador, um servidor que sirva discos, um terminal "
               "e refrigeração. Este capítulo é o caminho curto de uma sala vazia até à primeira pilha guardada; os capítulos "
               "seguintes descrevem cada bloco e item em pormenor."],
     "steps": [
         ("1. Energia", "Coloca um Gerador a Combustão (ou uma UPS Criativa) e passa Cabo de Energia de Cobre até ao controlador. "
                        "Junta um Banco de Baterias para a rede continuar ligada quando o combustível acabar."),
         ("2. Controlador", "Um Controlador de Rede por rede. Fica online com energia e pelo menos um servidor; clicar nele mostra o "
                            "dono e os membros."),
         ("3. Fibra", "Liga o rack, o terminal e todos os outros blocos da rede ao controlador com Cabo de Fibra Ótica."),
         ("4. Servidor", "No rack, monta um servidor: chassis, placa-mãe, 1 CPU e 1 RAM. Põe um disco vazio no slot do SO e a media do "
                         "SO de Armazenamento ao lado, carrega em Instalar SO e espera 20 s. Depois põe discos de dados nas baías de baixo."),
         ("5. Mapeamento SAN", "Na Consola SAN, põe o armazenamento do servidor no LUN 0 (separador Armazenamento) e liga o 0 do teu "
                               "terminal e do motor de autocrafting (separador Hosts). Um host sem mapeamento não vê nada."),
         ("6. Terminal", "Abre o Terminal de Armazenamento: shift + clique guarda, clique tira, a caixa de texto pesquisa. "
                         "Um balde cheio despeja fluidos; um vazio enche-se com eles."),
         ("7. Arrefecer", "Os racks aquecem com os discos e os CPUs. Põe Unidades de Refrigeração encostadas, viradas para o mesmo lado "
                          "que o rack, e não deixes as costas quentes de um rack virado para a frente de outro."),
     ],
     "facts": ["O Manual do Datacenter (livro + cabo de fibra) traz este guia dentro do jogo.",
               "Com o Jade instalado, olhar para um bloco da rede mostra o seu estado.",
               "Os avanços acompanham o caminho do primeiro controlador até à sala limpa de litografia."],
     "subs": []},
    {"title": "Núcleo da rede", "caption": "O Ecrã NOC com o estado da rede em direto",
     "intro": ["O controlador é o coração da rede: recebe FE, descobre todos os blocos ligados por fibra, gere a cache de RAM, "
               "reparte o orçamento de I/O e corre o autocrafting. Tudo o que a rede faz passa por ele, por isso cada rede tem "
               "exatamente um."],
     "facts": ["Consumo: 10 FE/t do controlador, mais 5 FE/t por rack e 2 a 5 FE/t por disco; 20 FE por cada vez que guardas ou tiras.",
               "Débito: 16 itens por tick por cada núcleo de CPU dos servidores online.",
               "O dono junta e retira membros; mais ninguém abre, parte ou se liga à rede."],
     "subs": [("Controlador e cablagem", ""), ("Consolas e ecrãs", "Onde os jogadores usam e vigiam a rede.")]},
    {"title": "Servidores e computação", "caption": "Um servidor bare-metal: chassis, placa-mãe, CPUs, RAM e discos",
     "intro": ["O armazenamento e a capacidade de cálculo vêm de servidores bare-metal dentro de um Rack de Servidores. Cada servidor "
               "monta-se com chassis, placa-mãe, CPUs, RAM e um sistema operativo instalado a partir de uma media USB; as GPUs vão "
               "nos slots PCIe.",
               "O sistema operativo decide o papel do servidor: o SO de Armazenamento serve os discos de dados, o SO de Computação "
               "empresta CPU, RAM e GPUs ao autocrafting, e o Hipervisor faz as duas coisas a 75 %."],
     "facts": ["Sem nenhum servidor online nenhum item se move: o terminal mostra SEM SERVIDORES.",
               "Os núcleos de CPU dão o débito e a velocidade do autocrafting (núcleos / 8 crafts por tick); cada GPU soma 4 ou 16.",
               "A RAM limita as sessões de terminal, a cache e o tamanho de uma tarefa (256 itens por GB).",
               "Um servidor em overclock duplica o calor dos CPUs.",
               "Os clientes alugam núcleos e pagam esmeraldas em cada ciclo que cumpra o SLA; os núcleos alugados não contam para o autocrafting."],
     "subs": [("Rack e chassis", "Um rack leva 8 servidores. Chassis maiores levam mais discos e aquecem menos."),
              ("Placas-mãe e sistemas operativos", ""), ("CPUs, memória e GPUs", ""),
              ("Clientes e faturação", "Um ciclo abaixo do SLA paga metade e conta uma falha; ao fim de 3 falhas o cliente sai."),
              ("DataCoin", "As GPUs a minerar saem do autocrafting e aquecem até 1,5× mais; as moedas vendem-se por esmeraldas ou compram peças na loja.")]},
    {"title": "Armazenamento", "caption": "Um Storage Array em RAID 5",
     "intro": ["Os itens e os fluidos ficam dentro dos próprios discos, por isso um disco guarda o que tem quando sai do rack. "
               "Há três sítios para pôr discos: as baías de dados de um servidor, um Storage Array que junta 12 discos num só "
               "volume RAID, e uma Biblioteca de Fitas para arquivo frio.",
               "Os fluidos guardam-se como itens: 1000 mB de um fluido ocupam o espaço de um item."],
     "facts": ["HDD: 8 192 itens, 32 tipos · SSD: 32 768, 63 tipos · NVMe: 131 072, 63 tipos · Fita LTO: 1 M de itens.",
               "RAID 0, 1, 5, 6 e 10 com hot spares e reconstrução automática; um array degradado corre a metade da velocidade.",
               "Um array falhado não perde nada enquanto puderes devolver os discos originais.",
               "As fitas não aquecem, mas o robot da biblioteca é lento."],
     "subs": [("Discos", "Discos mais rápidos guardam mais e aquecem mais."), ("Storage Array", ""), ("Arquivo em fita", "")]},
    {"title": "SAN e controlo de acesso", "caption": "Consola SAN: que host vê que LUN",
     "intro": ["A SAN decide quem vê o quê. Os dispositivos de armazenamento (servidores, arrays, bibliotecas de fitas) ficam em até "
               "8 LUNs; os hosts (terminais, módulos, a Porta de Acesso, o Emissor de Nível, o gateway cloud e o motor de "
               "autocrafting) são mapeados para os LUNs que podem usar.",
               "A mesma consola guarda o dono e os membros da rede: só eles abrem, partem ou ligam blocos à rede."],
     "facts": ["requireMapping = false (configuração) deixa todos os hosts verem tudo, como nos mods de armazenamento mais simples.",
               "Guarda um cofre: um LUN que não esteja mapeado no motor de autocrafting nunca é gasto em crafts.",
               "Os operadores (nível 2) passam sempre; uma rede sem dono fica aberta até alguém a reclamar."],
     "subs": [("Consola SAN", "")]},
    {"title": "Logística e automação", "caption": "Separador de autocrafting do terminal",
     "intro": ["Os módulos movem itens e fluidos entre a rede e o bloco em que estão montados; a Porta de Acesso abre a rede inteira "
               "a tubos e outros mods. Cada módulo tem um filtro de 9 slots (por item ou por tag, lista branca ou negra) com uma "
               "quantidade por slot, e pode seguir um sinal de redstone.",
               "O autocrafting planeia árvores de receitas inteiras, faz as receitas de mesa com tempo de CPU e GPU, e usa fornalhas, "
               "as máquinas deste mod e as de outros mods através de uma Interface de Máquinas."],
     "facts": ["Importação: a quantidade deixa esse tanto na origem. Exportação: a quantidade mantém esse tanto no destino.",
               "Até ioItemsPerOperation itens (64) e ioFluidPerOperation mB (1000) por operação.",
               "O autocrafting desce 12 níveis e escolhe a receita cujos ingredientes tens.",
               "O Gestor de Stock conta as tarefas na fila, por isso nunca pede a mais.",
               "Os Padrões de Processamento ensinam ao autocrafting qualquer receita de máquina, com fluidos, através de um Fornecedor de Padrões."],
     "subs": [("Mover itens e fluidos", ""), ("Redstone", ""), ("Autocrafting", "")]},
    {"title": "Cloud e sem fios", "caption": "O Terminal sem Fios na mão",
     "intro": ["Um Gateway Cloud publica a rede para que os terminais lhe cheguem de qualquer sítio, outras dimensões incluídas. "
               "Cada ação espera por uma ida e volta e custa FE, por isso a cloud serve para chegar à rede, não para mover grandes "
               "quantidades."],
     "facts": ["Ação pela cloud: 0,3 s na mesma dimensão, 1 s entre dimensões, 200 FE cada.",
               "Terminal sem Fios até 64 blocos do gateway: sem espera e 20 FE por ação.",
               "Com um gateway, a rede mantém carregados os chunks de todos os seus blocos."],
     "subs": [("Gateway e terminais", "")]},
    {"title": "Energia", "caption": "",
     "intro": ["Os blocos da rede e as máquinas funcionam com FE. O mod traz o seu próprio gerador, cabo e UPS para se jogar sem um "
               "mod de energia, e aceita FE dos cabos de qualquer outro mod."],
     "facts": ["Um Gerador a Combustão produz 60 FE/t; um carvão são 96 000 FE.",
               "Os geradores alimentam primeiro as máquinas e os controladores; só o que sobra carrega as baterias.",
               "Sem energia a rede fica offline: os itens ficam seguros nos discos, mas não se veem."],
     "subs": [("Produção e armazenamento", "")]},
    {"title": "Refrigeração", "caption": "Corredor quente entre duas filas de racks",
     "intro": ["Cada disco, CPU e pente de RAM aquece o seu rack ou array. Acima de 70 °C um rack deixa de aceitar itens novos; a "
               "100 °C fica crítico (em HARDCORE os discos corrompem e os CPUs queimam). Organiza os racks em corredores quente e "
               "frio como num datacenter a sério: um rack que respira o ar quente de outro aquece 25 % mais.",
               "A refrigeração vai das unidades in-row aos chillers, à torre de arrefecimento e aos tanques de imersão. Os Painéis "
               "de Contenção por cima dos corredores melhoram o arrefecimento a ar em 25 % por corredor contido."],
     "facts": ["Uma Unidade de Refrigeração tira 0,05 °/tick na força toda (virada para o mesmo lado que o rack).",
               "8 servidores com CPU de 8 núcleos, 16 GB e 2 HDD chegam aos 70 °C em ~27 s sem refrigeração; 2 unidades mantêm-nos estáveis.",
               "O Ecrã NOC mostra o PUE: energia total a dividir pela energia de TI."],
     "subs": [("Ar", ""), ("Chillers e torre de arrefecimento", ""), ("Imersão", "")]},
    {"title": "Máquinas de produção", "caption": "Uma fila de máquinas de produção",
     "intro": ["As máquinas de um bloco transformam os minérios nos metais, chapas, fios e peças do hardware. Cada uma gasta FE, tem "
               "o seu ecrã com progresso e slots de subprodutos, e pode ser usada pelo autocrafting através de uma Interface de "
               "Máquinas."],
     "facts": ["Consumo de 16 FE/t (triturador) a 128 FE/t (montadora, nas receitas mais pesadas).",
               "machineSpeed (configuração) acelera todas as máquinas.",
               "No modo de receitas SIMPLE os componentes fazem-se na mesa e a cadeia dos chips é opcional."],
     "subs": [("Máquinas", "")]},
    {"title": "Multiblocos", "caption": "Forno de arco e sala limpa de litografia",
     "intro": ["Os passos pesados da cadeia dos chips precisam de estruturas: o Forno de Arco Elétrico, o Puxador de Cristais e a "
               "Sala Limpa de Litografia. A Torre de Arrefecimento também é um multibloco. Constrói a estrutura à volta do "
               "controlador; o ecrã do controlador aponta o primeiro bloco em falta. As plantas estão no fim deste capítulo."],
     "facts": ["Forno de arco 120 FE/t · Puxador de cristais 200 FE/t · Sala limpa 400 FE/t · Torre de arrefecimento 100 FE/t.",
               "A lente da sala limpa (DUV ou EUV) define a qualidade de todos os wafers que expõe."],
     "subs": [("Controladores", ""), ("Blocos da estrutura", "")]},
    {"title": "Fabrico de chips", "caption": "A sala limpa de litografia a expor um wafer",
     "intro": ["No modo REALISTIC (o padrão) todos os CPUs, GPUs, chips de memória e de flash saem de uma fábrica de semicondutores "
               "construída por ti: o quartzo passa a silício, o silício a monocristal, o cristal é cortado em wafers, e os wafers "
               "são expostos, gravados, cortados em dies, encapsulados e por fim testados.",
               "Testar é fazer binning: o mesmo encapsulamento pode sair CPU de 64 núcleos ou sucata. As probabilidades seguem a "
               "qualidade que a lente deu ao wafer, 40 % com DUV e 85 % com EUV."],
     "steps": [
         ("Silício", "Quartzo + pó de carvão → forno de arco → silício metalúrgico → reator → polissilício → puxador → lingote → serra → 8 wafers."),
         ("Litografia", "Wafer + fotorresiste na sala limpa, com a fotomáscara do chip no slot de ferramenta → wafer exposto."),
         ("Gravar e cortar", "Reator químico com ácido sulfúrico → wafer gravado → serra de wafers → dies (alguns saem sucata)."),
         ("Encapsular e testar", "Montadora: die + placa de circuito + fio de ouro + solda → encapsulamento. Testador de chips: binning."),
     ],
     "facts": [],
     "subs": [("Silício", ""), ("Químicos", ""), ("Fotomáscaras", "Uma por família de chip, feitas a partir de uma fotomáscara virgem."),
              ("Wafers", "Expostos na sala limpa e depois gravados no reator químico."), ("Dies", ""),
              ("Encapsulamentos e chips testados", "")]},
    {"title": "Componentes", "caption": "",
     "intro": ["As peças que entram nos servidores, discos e blocos de refrigeração, feitas no forno de ligas, no reator químico e "
               "na montadora."],
     "facts": [],
     "subs": [("Placas de circuito", ""), ("Peças de hardware", "")]},
    {"title": "Minérios e metais", "caption": "",
     "intro": ["Geram-se três minérios novos no mundo: estanho, prata e bauxite. O triturador duplica qualquer minério em pó; o "
               "forno de ligas faz bronze, aço, electrum e solda; a prensa e a trefiladora dão forma aos metais. Todos os itens "
               "têm as tags comuns c:, por isso os metais de outros mods também servem nestas receitas."],
     "facts": ["Estanho: Y -24 a 96, picareta de pedra · Prata: Y -64 a 32, picareta de ferro · Bauxite: Y 32 a 128, picareta de pedra.",
               "O alumínio só sai do forno de arco."],
     "subs": [("Minérios", ""), ("Materiais em bruto", ""), ("Lingotes", ""), ("Pós", ""), ("Chapas", ""), ("Fios", ""),
              ("Blocos de armazenamento", "")]},
]

MULTIBLOCKS = {
    "arc_furnace": ("Forno de Arco Elétrico (3×3×3)", "H = Revestimento Refratário · E = Elétrodo de Grafite · C = controlador · . = ar"),
    "crystal_puller": ("Puxador de Cristais (3×4×3)",
                       "H = Revestimento Refratário · K = Resistência de Aquecimento · Q = Cadinho de Quartzo · G = Vidro de Sala Limpa · C = controlador · . = ar"),
    "lithography": ("Sala Limpa de Litografia (5×4×5)",
                    "R = Painel de Sala Limpa · W = painel, vidro de sala limpa ou porta · F = Filtro HEPA · L = lente DUV/EUV · C = controlador"),
    "cooling_tower": ("Torre de Arrefecimento (3×5×3)",
                      "T = Revestimento da Torre · B = fonte de água (bacia) · F = Ventoinha da Torre · C = controlador · . = ar"),
}

REFERENCE = [
    ("Discos", [["Disco", "Itens", "Tipos", "Calor", "FE/t"],
                ["HDD", "8 192", "32", "x1,0", "2"], ["SSD", "32 768", "63", "x0,6", "3"],
                ["NVMe", "131 072", "63", "x1,8", "5"], ["Fita LTO", "1 000 000", "—", "nenhum", "—"]], [40, 34, 26, 26, 26]),
    ("Níveis RAID (Storage Array)", [["Nível", "Mín. discos", "Útil", "Aguenta", "Escrita"],
                                     ["RAID 0", "2", "n", "0 falhas", "n"], ["RAID 1", "2", "1", "n-1", "1"],
                                     ["RAID 5", "3", "n-1", "1", "n/4"], ["RAID 6", "4", "n-2", "2", "n/6"],
                                     ["RAID 10", "4 (par)", "n/2", "1 por par", "n/2"]], [30, 30, 30, 40, 48]),
    ("Servidores", [["Chassis", "Baías", "PCIe", "Calor", "Placa-mãe", "CPU", "DIMM"],
                    ["1U", "2", "0", "x1,3", "Single-socket", "1", "4"], ["2U", "4", "1", "x1,0", "Dual-socket", "2", "8"],
                    ["4U", "8", "2", "x0,8", "", "", ""]], [22, 18, 16, 18, 40, 18, 18]),
    (None, [["CPU", "Núcleos", "Calor", "Energia", "Sistema operativo", "Papel"],
            ["8 núcleos", "8", "x1", "x1", "Armazenamento", "serve os discos de dados"],
            ["16 núcleos", "16", "x2", "x2", "Computação", "CPU, RAM e GPU para crafts"],
            ["64 núcleos", "64", "x5", "x4", "Hipervisor", "as duas coisas, a 75 %"]], [22, 16, 16, 16, 34, 74]),
    ("Estados de temperatura", [["Estado", "Quando", "Efeito"],
                                ["Online", "< 70 °C", "normal"],
                                ["Limitado", ">= 70 °C", "não aceita itens novos; ainda se lê"],
                                ["Crítico", ">= 100 °C", "CASUAL: desliga · HARDCORE: discos corrompem, CPUs queimam"]], [30, 30, 118]),
    ("Máquinas (consumo)", [["Máquina", "FE/t", "Máquina", "FE/t"],
                            ["Triturador / Trefiladora", "16", "Forno de Arco", "120"],
                            ["Prensa / Testador de Chips", "20", "Puxador de Cristais", "200"],
                            ["Forno de Ligas / Serra de Wafers", "24", "Sala Limpa de Litografia", "400"],
                            ["Reator Químico", "30-40", "Chiller", "80"],
                            ["Tanque de Imersão", "10", "Torre de Arrefecimento", "100"],
                            ["Montadora", "24-128", "Gerador (produz)", "60"]], [55, 25, 55, 25]),
    ("Opções principais (config/datacenter-common.toml)", [["Opção", "Padrão", "Efeito"],
        ["recipeMode", "REALISTIC", "SIMPLE devolve as receitas de mesa dos componentes"],
        ["[san] requireMapping", "true", "false: todos os hosts veem todo o armazenamento"],
        ["difficulty", "CASUAL", "HARDCORE: o sobreaquecimento corrompe discos e queima CPUs"],
        ["[machines] machineSpeed", "1.0", "multiplicador da velocidade das máquinas"],
        ["[machines] duv/euvQuality", "40 / 85", "qualidade da litografia (decide o binning)"],
        ["[compute] osInstallSeconds", "20", "tempo de instalação do SO"],
        ["ioItemsPerOperation", "64", "itens que um módulo move por operação"],
        ["ioFluidPerOperation", "1000", "fluido (mB) que um módulo move por operação"],
        ["sounds", "true", "os sons próprios do mod (alarmes, tarefa feita)"]], [52, 24, 102]),
]
