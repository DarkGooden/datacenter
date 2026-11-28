# Autocrafting

> **Com o JEI:** com um Terminal de Armazenamento aberto, o botão **+** de uma receita de mesa de crafting, fornalha, alto-forno ou defumador pede à rede para **fabricar** esse item: 1 vez, ou um stack com **Shift**. O planeador escolhe a receita a partir do stock da rede, como no separador ⚒.

A rede sabe fabricar **qualquer receita da mesa de crafting** (vanilla e de outros mods) e, com uma [Interface de Máquinas](Importacao-e-Exportacao.md) e fornalhas, **qualquer receita de fundição** usando os itens guardados, e fabrica **os intermédios em falta** sozinha (troncos → tábuas → paus → …). Não precisas de padrões.

![Separador de autocrafting](images/screenshots/gui_craft.png)

## Pedir um craft

1. Abre o **Storage Terminal** e clica no botão **⚒** (ao lado da pesquisa). O título passa a *Autocrafting* e a grelha mostra tudo o que se pode fabricar (a pesquisa funciona).
2. Clica num item:
   - **esquerdo** → 1 craft (ex.: 4 tábuas),
   - **direito** → 8 crafts,
   - **Shift** → 64 crafts.
3. A linha de baixo mostra o resultado: *A fabricar 64 × Baú (2 passos)*, ou o que falta (*Falta: 3× Tronco de carvalho*), ou se precisas de mais RAM.
4. Em cima vês *Tarefas: 2 · 66%*. O **✖** cancela todas as tarefas.

Os itens fabricados vão para a rede. Sobras (baldes vazios, etc.) também. Se a rede estiver cheia, caem por cima do controlador.

## Requisitos

| Recurso | Para quê |
|---|---|
| **CPU** | Sem núcleos não há tarefas. Faz `núcleos / 8` crafts por tick (mínimo 1). |
| **GPU** | Cada GPU soma +4 (GPU) ou +16 (GPU Pro) crafts por tick. |
| **Fornalhas** | Para receitas de fundição: fornalhas encostadas a uma Interface de Máquinas. |
| **RAM** | Uma tarefa pode envolver até `256 itens × GB`. Uma tarefa de 64 baús (~1 200 itens) precisa de ~5 GB. |
| **Energia** | Cada craft custa `operationCost` FE. |

Até **8 tarefas** em fila; correm por ordem. Se um ingrediente desaparecer a meio (alguém o tirou), a tarefa fica à espera até voltar a haver.

## Como funciona (planeamento)

- Para cada ingrediente com várias opções (ex.: *qualquer tábua*), escolhe a que tens em maior quantidade; se não tiveres nenhuma, escolhe uma que se possa fabricar.
- Entre várias receitas para o mesmo item, prefere a que tem todos os ingredientes em stock; se nenhuma tiver, prefere uma cujos ingredientes em falta se possam fabricar (paus a partir de tábuas, não de bambu).
- Recursão até 12 níveis; receitas que consomem o próprio resultado (tingir, reparar) são ignoradas.

## Comando de admin

```
/datacenter craft <x y z do controlador> <item> [quantidade]
```

Pede um craft diretamente ao controlador (nível de permissão 2). Útil em servidores e nos testes automáticos.
