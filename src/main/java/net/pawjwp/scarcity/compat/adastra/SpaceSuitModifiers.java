package net.pawjwp.scarcity.compat.adastra;

import earth.terrarium.adastra.api.events.AdAstraEvents;
import earth.terrarium.adastra.common.tags.ModItemTags;
import earth.terrarium.adastra.common.items.armor.SpaceSuitItem;
import earth.terrarium.botarium.common.fluid.FluidConstants;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.pawjwp.scarcity.Scarcity;
import net.pawjwp.scarcity.config.ScarcityConfig;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.modules.ModifierModule;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

// Tinkers Construct armor modifiers that replicate features of Ad Astra space suits
// Only loaded if Tinkers Construct and Ad Astra are present
public final class SpaceSuitModifiers {
    public static final ModifierId SEALED = new ModifierId(Scarcity.MOD_ID, "sealed");
    public static final ModifierId LIFE_SUPPORT = new ModifierId(Scarcity.MOD_ID, "life_support");

    public static void register() {
        ModifierModule.LOADER.register(ResourceLocation.fromNamespaceAndPath(Scarcity.MOD_ID, "life_support"), LifeSupportModule.LOADER);

        // Stops Ad Astra's freezing effects that run after Ad Astra's space suit check has failed
        AdAstraEvents.ColdTemperatureTickEvent.register((level, entity) -> !ScarcityConfig.enableSpaceSuitModifiers || !hasFullSet(entity));
        // Stops Ad Astra's suffocation damage
        AdAstraEvents.OxygenTickEvent.register((level, entity) -> !ScarcityConfig.enableSpaceSuitModifiers || !(hasFullSet(entity) && hasOxygen(entity)));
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

    // How much oxygen is in the stored tank, whether it is an Ad Astra space suit or the life support modifier
    public static long getOxygenAmount(Entity entity) {
        if (!(entity instanceof LivingEntity livingEntity)) return 0;
        var stack = livingEntity.getItemBySlot(EquipmentSlot.CHEST);
        if (stack.getItem() instanceof SpaceSuitItem) return SpaceSuitItem.getOxygenAmount(entity);
        if (ModifierUtil.getModifierLevel(stack, LIFE_SUPPORT) == 0) return 0;
        return LifeSupportModule.getOxygenAmount(ToolStack.from(stack));
    }

    public static boolean hasOxygen(Entity entity) {
        return getOxygenAmount(entity) > FluidConstants.fromMillibuckets(1);
    }
}
