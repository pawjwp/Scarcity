package net.pawjwp.scarcity.compat.adastra;

import earth.terrarium.adastra.common.items.armor.SpaceSuitItem;
import earth.terrarium.adastra.common.tags.ModItemTags;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.pawjwp.scarcity.Scarcity;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.modules.ModifierModule;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

// Tinkers Construct armor modifiers that replicate features of Ad Astra space suits
// Used in SpaceSuitItemMixin if Tinkers Construct and Ad Astra are present
public final class SpaceSuitModifiers {
    public static final ModifierId SEALED = new ModifierId(Scarcity.MOD_ID, "sealed");
    public static final ModifierId LIFE_SUPPORT = new ModifierId(Scarcity.MOD_ID, "life_support");
    public static final ModifierId THERMAL_REGULATION = new ModifierId(Scarcity.MOD_ID, "thermal_regulation");
    public static final ModifierId HEAT_SHIELDING = new ModifierId(Scarcity.MOD_ID, "heat_shielding");

    public static void register() {
        ModifierModule.LOADER.register(ResourceLocation.fromNamespaceAndPath(Scarcity.MOD_ID, "life_support"), LifeSupportModule.LOADER);
    }

    // Check if a Tinkers' armor piece is sealed and part of the right suit tags
    public static boolean countsAsSuitPiece(ItemStack stack, TagKey<Item> tag) {
        if (tag.equals(ModItemTags.SPACE_SUITS)) return hasModifier(stack, SEALED);
        if (tag.equals(ModItemTags.FREEZE_RESISTANT_ARMOR) || tag.equals(ModItemTags.HEAT_RESISTANT_ARMOR)) return hasModifier(stack, THERMAL_REGULATION);
        if (tag.equals(ModItemTags.NETHERITE_SPACE_SUITS)) return hasModifier(stack, HEAT_SHIELDING);
        return false;
    }

    public static boolean hasFullSet(Entity entity) {
        return entity instanceof LivingEntity livingEntity && SpaceSuitItem.hasFullSet(livingEntity);
    }

    public static boolean hasFullHeatShielding(Entity entity) {
        return entity instanceof LivingEntity livingEntity && SpaceSuitItem.hasFullNetheriteSet(livingEntity);
    }

    public static boolean hasLifeSupport(ItemStack stack) {
        return hasModifier(stack, LIFE_SUPPORT);
    }

    public static boolean hasThermalRegulation(ItemStack stack) {
        return hasModifier(stack, THERMAL_REGULATION);
    }

    public static boolean hasHeatShielding(ItemStack stack) {
        return hasModifier(stack, HEAT_SHIELDING);
    }

    private static boolean hasModifier(ItemStack stack, ModifierId modifier) {
        return ModifierUtil.getModifierLevel(stack, modifier) > 0 && !ToolDamageUtil.isBroken(stack);
    }

    public static long getOxygenAmount(ItemStack stack) {
        return LifeSupportModule.getOxygenAmount(ToolStack.from(stack));
    }
}
