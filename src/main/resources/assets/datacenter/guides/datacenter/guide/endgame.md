---
navigation:
  title: "The Exascale Mainframe"
  icon: exascale_mainframe
  parent: index.md
  position: 110
item_ids:
  - datacenter:exascale_mainframe
  - datacenter:uptime_award
---

# The Exascale Mainframe

The end goal: a supercomputer that stays up for a whole day while three Enterprise customers depend on it.

<GameScene zoom="3" interactive={true}>
  <Block id="datacenter:server_rack" x="0" y="0" z="0" p:facing="north" p:half="lower" p:open="false" />
  <Block id="datacenter:server_rack" x="0" y="1" z="0" p:facing="north" p:half="upper" p:open="false" />
  <Block id="datacenter:server_rack" x="1" y="0" z="0" p:facing="north" p:half="lower" p:open="false" />
  <Block id="datacenter:server_rack" x="1" y="1" z="0" p:facing="north" p:half="upper" p:open="false" />
  <Block id="datacenter:fiber_cable" x="2" y="0" z="0" p:east="true" p:west="true" />
  <Block id="datacenter:exascale_mainframe" x="3" y="0" z="0" p:facing="north" p:online="true" />
</GameScene>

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
