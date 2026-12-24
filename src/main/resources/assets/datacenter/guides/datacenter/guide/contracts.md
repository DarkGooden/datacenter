---
navigation:
  title: "Customers and Contracts"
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

# Customers and Contracts

Put contracts in a **Billing Console** on the network. Each one runs in cycles of 20 minutes: if the service was up long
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
