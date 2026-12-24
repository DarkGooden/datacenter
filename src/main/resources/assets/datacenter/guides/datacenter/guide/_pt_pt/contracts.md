---
navigation:
  title: "Clientes e Contratos"
  icon: billing_console
  parent: index.md
  position: 60
item_ids:
  - datacenter:billing_console
  - datacenter:contract_basic
  - datacenter:contract_business
  - datacenter:contract_enterprise
  - datacenter:contract_burst
  - datacenter:contract_storage
  - datacenter:hardware_supplier
---

# Clientes e Contratos

Põe contratos numa **Consola de Faturação** ligada à rede. Cada um corre em ciclos de 20 minutos: se o serviço esteve em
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
