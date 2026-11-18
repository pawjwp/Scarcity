package net.pawjwp.scarcity.datagen;

import net.minecraft.data.PackOutput;
import net.minecraftforge.common.crafting.conditions.ModLoadedCondition;
import net.pawjwp.scarcity.compat.adastra.SpaceSuitModifiers;
import net.pawjwp.scarcity.compat.tinkers.TinkersCompat;
import slimeknights.tconstruct.library.data.tinkering.AbstractModifierProvider;
import slimeknights.tconstruct.library.modifiers.util.ModifierLevelDisplay;

public class ScarcityModifiers extends AbstractModifierProvider {
    public ScarcityModifiers(PackOutput packOutput) {
        super(packOutput);
    }

    @Override
    protected void addModifiers() {
        // Add modifier, functionality is handled in Ex Deorum mixins
        buildModifier(TinkersCompat.HEAVY_HAMMERING).levelDisplay(ModifierLevelDisplay.NO_LEVELS);

        // Space suit modifiers, functionality is handled in SpaceSuitModifiers
        buildModifier(SpaceSuitModifiers.SEALED, new ModLoadedCondition("ad_astra")).levelDisplay(ModifierLevelDisplay.NO_LEVELS);
    }

    @Override
    public String getName() {
        return "Scarcity Modifiers";
    }
}