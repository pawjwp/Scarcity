package net.pawjwp.scarcity.datagen;

import net.minecraft.data.PackOutput;
import net.minecraftforge.common.crafting.conditions.ModLoadedCondition;
import net.minecraftforge.fluids.FluidType;
import net.pawjwp.scarcity.compat.adastra.LifeSupportModule;
import net.pawjwp.scarcity.compat.adastra.SpaceSuitModifiers;
import net.pawjwp.scarcity.compat.tinkers.TinkersCompat;
import net.pawjwp.scarcity.config.ScarcityConfigCondition;
import slimeknights.tconstruct.library.data.tinkering.AbstractModifierProvider;
import slimeknights.tconstruct.library.modifiers.modules.ConditionalModifierModule;
import slimeknights.tconstruct.library.modifiers.modules.build.ModifierRequirementsModule;
import slimeknights.tconstruct.library.modifiers.modules.build.StatBoostModule;
import slimeknights.tconstruct.library.modifiers.modules.build.VolatileFlagModule;
import slimeknights.tconstruct.library.modifiers.util.ModifierLevelDisplay;
import slimeknights.tconstruct.library.tools.IndestructibleItemEntity;
import slimeknights.tconstruct.library.tools.capability.fluid.ToolTankHelper;

public class ScarcityModifiers extends AbstractModifierProvider {
    public ScarcityModifiers(PackOutput packOutput) {
        super(packOutput);
    }

    @Override
    protected void addModifiers() {
        // Add modifier, functionality is handled in Ex Deorum mixins
        buildModifier(TinkersCompat.HEAVY_HAMMERING).levelDisplay(ModifierLevelDisplay.NO_LEVELS);

        // Space suit modifiers, functionality is handled in SpaceSuitModifiers
        ModLoadedCondition adAstra = new ModLoadedCondition("ad_astra");
        buildModifier(SpaceSuitModifiers.SEALED, adAstra).levelDisplay(ModifierLevelDisplay.NO_LEVELS).priority(93);
        // Modifer that adds a tank to a chestplate with sealed and allows breathing from it
        buildModifier(SpaceSuitModifiers.LIFE_SUPPORT, adAstra)
                .levelDisplay(ModifierLevelDisplay.NO_LEVELS).priority(91)
                .addModule(ModifierRequirementsModule.builder().requireModifier(SpaceSuitModifiers.SEALED, 1).modifierKey(SpaceSuitModifiers.LIFE_SUPPORT).build())
                .addModules(StatBoostModule.add(ToolTankHelper.CAPACITY_STAT).flat(FluidType.BUCKET_VOLUME), ToolTankHelper.TANK_HANDLER, LifeSupportModule.INSTANCE);
        // Cold Sweat mod insulation modifier
        buildModifier(TinkersCompat.INSULATED, new ModLoadedCondition("cold_sweat")).levelDisplay(ModifierLevelDisplay.NO_LEVELS).priority(94);
        // Ad Astra heat and cold damage protection and Cold Sweat insulation
        buildModifier(SpaceSuitModifiers.THERMAL_REGULATION, adAstra)
                .levelDisplay(ModifierLevelDisplay.NO_LEVELS).priority(92)
                .addModule(new ConditionalModifierModule(
                        ModifierRequirementsModule.builder().requireModifier(SpaceSuitModifiers.SEALED, 1).requireModifier(TinkersCompat.INSULATED, 1)
                                .modifierKey(SpaceSuitModifiers.THERMAL_REGULATION).build(),
                        ModifierRequirementsModule.builder().requireModifier(SpaceSuitModifiers.SEALED, 1)
                                .modifierKey(SpaceSuitModifiers.THERMAL_REGULATION).build(),
                        new ModLoadedCondition("cold_sweat"), new ScarcityConfigCondition(ScarcityConfigCondition.INSULATED_MODIFIER)));
        // Ad Astra fire and lava immunity, Cold Sweat heat protection, and items indestructibility
        buildModifier(SpaceSuitModifiers.HEAT_SHIELDING, adAstra)
                .levelDisplay(ModifierLevelDisplay.NO_LEVELS).priority(90)
                .addModule(ModifierRequirementsModule.builder().requireModifier(SpaceSuitModifiers.THERMAL_REGULATION, 1)
                        .modifierKey(SpaceSuitModifiers.HEAT_SHIELDING).build())
                .addModule(new VolatileFlagModule(IndestructibleItemEntity.INDESTRUCTIBLE_ENTITY));
    }

    @Override
    public String getName() {
        return "Scarcity Modifiers";
    }
}