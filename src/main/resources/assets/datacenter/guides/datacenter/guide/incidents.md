---
navigation:
  title: "Incidents"
  icon: level_emitter
  parent: index.md
  position: 120
---

# Incidents

In a real datacenter every outage ends in a **blameless post-mortem**: what happened, why, and what changes. The mod marks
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
