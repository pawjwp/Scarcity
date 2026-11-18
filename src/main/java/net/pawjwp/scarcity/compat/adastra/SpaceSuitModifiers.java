package net.pawjwp.scarcity.compat.adastra;

import earth.terrarium.adastra.common.tags.ModItemTags;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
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

    public static void register() {
        ModifierModule.LOADER.register(ResourceLocation.fromNamespaceAndPath(Scarcity.MOD_ID, "life_support"), LifeSupportModule.LOADER);
    }

    // Check if a Tinkers' armor piece is sealed and not broken
    public static boolean countsAsSuitPiece(ItemStack stack, TagKey<Item> tag) {
        if (tag.equals(ModItemTags.SPACE_SUITS) || tag.equals(ModItemTags.FREEZE_RESISTANT_ARMOR)) {
            return ModifierUtil.getModifierLevel(stack, SEALED) > 0 && !ToolDamageUtil.isBroken(stack);
        }
        return false;
    }

    public static boolean hasLifeSupport(ItemStack stack) {
        return ModifierUtil.getModifierLevel(stack, LIFE_SUPPORT) > 0 && !ToolDamageUtil.isBroken(stack);
    }

    public static long getOxygenAmount(ItemStack stack) {
        return LifeSupportModule.getOxygenAmount(ToolStack.from(stack));
    }
}
