---
navigation:
  title: "Servers"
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

# Servers

A **Rack** has 8 server slots. A **server** is a chassis with parts inside; open the rack and click a server to fill it.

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
