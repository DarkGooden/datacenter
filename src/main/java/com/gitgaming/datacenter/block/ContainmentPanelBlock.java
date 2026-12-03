package com.gitgaming.datacenter.block;

import net.minecraft.world.level.block.TransparentBlock;

/**
 * Aisle containment: a glass panel that roofs (or walls off) a cold or hot aisle so the two kinds of air never
 * mix. Racks and storage arrays whose aisle is roofed with it get more out of their air cooling (see
 * {@link com.gitgaming.datacenter.storage.Airflow#containment}).
 */
public class ContainmentPanelBlock extends TransparentBlock {
    public ContainmentPanelBlock(Properties properties) {
        super(properties);
    }
}
