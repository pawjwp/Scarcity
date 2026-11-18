package net.pawjwp.scarcity.mixin.compat;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.pawjwp.scarcity.compat.Mods;
import net.pawjwp.scarcity.compat.adastra.SpaceSuitModifiers;
import net.pawjwp.scarcity.config.ScarcityConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Allow Ad Astra's hasFullSet and getOxygenAmount checks accept Tinkers' armor as well
@Pseudo
@Mixin(targets = "earth.terrarium.adastra.common.items.armor.SpaceSuitItem", remap = false)
public class SpaceSuitItemMixin {

    // Allows Tinkers' armor to count towards a full space suit set
    @WrapOperation(method = "hasFullSet(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/tags/TagKey;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/tags/TagKey;)Z", remap = true), require = 0)
    private static boolean scarcity$countTinkersPiece(ItemStack stack, TagKey<Item> tag, Operation<Boolean> original) {
        return original.call(stack, tag) || Mods.TINKERS && ScarcityConfig.enableSpaceSuitModifiers && SpaceSuitModifiers.countsAsSuitPiece(stack, tag);
    }

    // Allows the oxygen check to read a Tinkers' life support modifier oxygen tank
    @Inject(method = "getOxygenAmount", at = @At("HEAD"), cancellable = true, require = 0)
    private static void scarcity$readLifeSupportTank(Entity entity, CallbackInfoReturnable<Long> cir) {
        if (Mods.TINKERS && ScarcityConfig.enableSpaceSuitModifiers && entity instanceof LivingEntity livingEntity) {
            ItemStack stack = livingEntity.getItemBySlot(EquipmentSlot.CHEST);
            if (SpaceSuitModifiers.hasLifeSupport(stack)) {
                cir.setReturnValue(SpaceSuitModifiers.getOxygenAmount(stack));
            }
        }
    }
}
