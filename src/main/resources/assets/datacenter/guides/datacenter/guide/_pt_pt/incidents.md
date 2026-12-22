---
navigation:
  title: "Incidentes"
  icon: level_emitter
  parent: index.md
  position: 120
---

# Incidentes

Num datacenter a sério, cada falha acaba num **post-mortem sem culpados**: o que aconteceu, porquê, e o que muda. O mod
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
