package net.pawjwp.scarcity.compat.adastra;

import earth.terrarium.adastra.api.events.AdAstraEvents;
import earth.terrarium.adastra.common.tags.ModItemTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.pawjwp.scarcity.Scarcity;
import net.pawjwp.scarcity.config.ScarcityConfig;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;

// Tinkers Construct armor modifiers that replicate features of Ad Astra space suits
// Only loaded if Tinkers Construct and Ad Astra are present
public final class SpaceSuitModifiers {
    public static final ModifierId SEALED = new ModifierId(Scarcity.MOD_ID, "sealed");

    public static void register() {
        // Stops Ad Astra's freezing effects that run after Ad Astra's space suit check has failed
        AdAstraEvents.ColdTemperatureTickEvent.register((level, entity) -> !ScarcityConfig.enableSpaceSuitModifiers || !hasFullSet(entity));
    }

    // Check if each armor slot holds either an Ad Astra space suit piece or an unbroken and sealed Tinkers armor piece
    public static boolean hasFullSet(LivingEntity entity) {
        for (ItemStack stack : entity.getArmorSlots()) {
            if (!stack.is(ModItemTags.SPACE_SUITS) && (ModifierUtil.getModifierLevel(stack, SEALED) == 0 || ToolDamageUtil.isBroken(stack))) {
                return false;
            }
        }
        return true;
    }
}
