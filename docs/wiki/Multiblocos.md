# Multiblocos

Três máquinas são **estruturas de vários blocos**, como no GregTech: um **controlador** (com o ecrã) e uma estrutura à volta dele. O controlador verifica a estrutura uma vez por segundo e só trabalha com ela completa.

Se faltar alguma coisa, o ecrã mostra **"Estrutura incompleta"** e o primeiro bloco errado, por exemplo: *"Elétrodo de Grafite: camada 3, linha 2, coluna 1"*.

**Como ler as plantas:**
- **Camadas:** a camada 1 é a de baixo.
- **Linhas:** a linha 1 é a da frente, onde fica a cara do controlador.
- **Colunas:** contam da esquerda para a direita, para quem está de frente para o controlador.

![Forno de arco e sala limpa](images/screenshots/shot_multiblocks.png)

Os itens entram e saem pelo controlador (à mão, ou com funis e tubos), e a energia chega também ao controlador. As receitas destes blocos estão em [Receitas](Receitas.md#peças-de-multiblocos).

## Forno de Arco Elétrico (3×3×3)

Faz **silício metalúrgico** (2 pó de quartzo + 2 pó de carvão), **alumínio** (2 pó de bauxite + 1 pó de carvão) e **aço** (4 pó de ferro + 1 pó de carvão → 4). Gasta 120 FE/t.

Legenda: `H` = Carcaça Refratária, `E` = Elétrodo de Grafite, `C` = controlador, `.` = ar.

```
Camada 1     Camada 2     Camada 3
H H H        H C H        H H H
H H H        H . H        E E E
H H H        H H H        H H H
```

20 carcaças refratárias, 3 elétrodos e o controlador. O interior fica vazio: é onde o arco funde o material.

## Puxador de Cristais — Czochralski (3×4×3)

Faz crescer um **lingote de silício monocristalino** a partir de 8 polissilício e 1 redstone (o dopante). Demora 60 s a 200 FE/t.

Legenda: `H` = Carcaça Refratária, `K` = Bobina de Aquecimento, `Q` = Cadinho de Quartzo, `G` = Vidro de Sala Limpa, `C` = controlador, `.` = ar.

```
Camada 1     Camada 2     Camada 3     Camada 4
H H H        K C K        H G H        H H H
H H H        K Q K        G . G        H H H
H H H        K K K        H G H        H H H
```

- **Camada 2:** o cadinho fica rodeado de bobinas.
- **Camada 3:** é a câmara de crescimento. Tem visores de vidro e o cristal sobe pelo meio.

## Sala Limpa de Litografia (5×4×5)

É a máquina mais cara do mod: uma **sala limpa** fechada com filtros HEPA no teto e a **lente do stepper** no meio. Expõe wafers com fotorresiste através de uma **fotomáscara** (ver [Fabrico de chips](Fabrico-de-Chips.md)). Gasta 400 FE/t durante 30 s por wafer.

Legenda: `R` = Painel de Sala Limpa, `W` = parede (painel, vidro de sala limpa **ou uma porta**), `F` = Filtro HEPA, `L` = lente (DUV ou EUV), `C` = controlador, ` ` = qualquer coisa.

```
Camada 1 (chão)   Camada 2          Camada 3          Camada 4 (teto)
R R R R R         W W C W W         W W W W W         R R R R R
R R R R R         W       W         W       W         R F F F R
R R R R R         W   L   W         W       W         R F F F R
R R R R R         W       W         W       W         R F F F R
R R R R R         W W W W W         W W W W W         R R R R R
```

O interior (3×2×3) é livre e podes entrar pela porta.

![Ecrã da sala limpa](images/screenshots/gui_lithography.png)

### Qualidade do processo

A lente decide o **nó de fabrico** e a qualidade dos wafers:

| Lente | Qualidade | Nó |
|---|---|---|
| **Lente de Projeção DUV** | 40 % (`duvQuality`) | 45 nm |
| **Ótica de Projeção EUV** | 85 % (`euvQuality`) | 7 nm |

A qualidade fica gravada no wafer e passa para os dies e os encapsulamentos. No fim, o [Testador de Chips](Fabrico-de-Chips.md#binning) usa-a para classificar os chips: com EUV saem muito mais CPUs Pro e Extreme.
