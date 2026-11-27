# Blocos e itens

![Galeria](images/gallery.png)

## Blocos

### Server Rack
<img src="images/items/server_rack.png" width="96" align="right">

O coração do armazenamento. 4 baias para discos.

- **LEDs** por disco: verde = online, a piscar = leitura/escrita, laranja = limitado, vermelho a piscar = crítico, vermelho escuro = sem rede.
- **LED de estado** no canto superior direito: azul = ok.
- **Porta de vidro**: agachar + usar com a mão vazia.
- Gera calor conforme os discos instalados. Ver [Calor](Calor-e-Refrigeracao.md).
- Partir o rack deixa cair os discos com os itens lá dentro.

![GUI do rack](images/screenshots/gui_rack.png)

### Network Controller
<img src="images/items/controller.png" width="96" align="right">

Alimenta e gere a rede. Guarda FE (200K por defeito), procura racks e terminais ligados a cada segundo e executa todas as operações de armazenamento. Acende quando está online. **Clicar** mostra: estado, nº de racks, armazenamento usado, energia e consumo.

### Storage Terminal
<img src="images/items/terminal.png" width="96" align="right">

Interface para ver, guardar e tirar itens da rede. Ver [Primeiros passos](Primeiros-Passos.md#4-usar-o-terminal) para os controlos.

![Terminal](images/screenshots/gui_terminal.png)

### Fiber Optic Cable
<img src="images/items/fiber_cable.png" width="96" align="right">

Liga blocos da rede. Brilha no escuro (luz 4 + textura sempre iluminada). Liga-se automaticamente a racks, terminais, controladores e outros cabos. Não transporta energia.

### Cooling Fan
<img src="images/items/cooling_fan.png" width="96" align="right">

Arrefece todos os racks em que toca (qualquer face). Cada ventoinha remove 0.05 °C/tick por defeito. Tem a hélice animada.

### Creative Power Supply
<img src="images/items/creative_power.png" width="96" align="right">

Só em criativo. Empurra FE infinita para todos os blocos vizinhos. Útil para testes.

## Itens

### Discos

| | Disco | Capacidade | Tipos | Calor | Energia |
|---|---|---|---|---|---|
| <img src="images/items/hdd_drive.png" width="48"> | **HDD** | 8 192 itens | 32 | x1.0 | x1.0 |
| <img src="images/items/ssd_drive.png" width="48"> | **SSD** | 32 768 itens | 63 | x0.6 | x1.5 |
| <img src="images/items/nvme_drive.png" width="48"> | **NVMe** | 131 072 itens | 63 | **x1.8** | x2.5 |

- O conteúdo fica guardado no próprio item (podes transportar discos cheios).
- A barra por baixo do ícone mostra quanto está cheio (verde → vermelho).
- O tooltip mostra itens, tipos e os multiplicadores.
- Não podes guardar um disco **com itens** dentro da rede (evita armazenamento infinito encaixado).

**Escolha:** o SSD é o equilíbrio; o NVMe tem 4x a capacidade do SSD mas aquece quase 3x mais — precisa de boa refrigeração.

### Circuit Board
<img src="images/items/circuit_board.png" width="64" align="right">

Componente base usado em quase todas as receitas.
