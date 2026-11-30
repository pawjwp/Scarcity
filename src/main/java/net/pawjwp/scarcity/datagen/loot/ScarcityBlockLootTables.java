package net.pawjwp.scarcity.datagen.loot;

import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.pawjwp.scarcity.block.ScarcityBlocks;
import net.pawjwp.scarcity.block.VentBlock;
import net.pawjwp.scarcity.compat.thermal.ThermalCompat;

import java.util.List;
import java.util.Set;

public class ScarcityBlockLootTables extends BlockLootSubProvider {
    public ScarcityBlockLootTables() {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags());
    }

    @Override
    protected void generate() {
        dropSelf(ThermalCompat.MACHINE_SIEVE.get());
        dropSelf(ScarcityBlocks.HEATER.get());

        // Vents drop themselves and the heater inside them
        Block vent = ScarcityBlocks.VENT.get();
        Block heater = ScarcityBlocks.HEATER.get();
        add(vent, LootTable.lootTable()
                .withPool(applyExplosionCondition(vent, LootPool.lootPool().add(LootItem.lootTableItem(vent))))
                .withPool(applyExplosionCondition(heater, LootPool.lootPool().add(LootItem.lootTableItem(heater))
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(vent)
                                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(VentBlock.HEATER, true))))));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return List.of(
                ThermalCompat.MACHINE_SIEVE.get(),
                ScarcityBlocks.HEATER.get(), ScarcityBlocks.VENT.get()
        );
    }
}
