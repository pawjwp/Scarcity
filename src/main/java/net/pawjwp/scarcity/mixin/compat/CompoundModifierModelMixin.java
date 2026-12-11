package net.pawjwp.scarcity.mixin.compat;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.client.modifiers.model.CompoundModifierModel;
import slimeknights.tconstruct.library.client.modifiers.model.ModifierModel;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.List;
import java.util.Objects;

// Fixes lists of modifier models only using the first model's cache key
@Pseudo
@Mixin(value = CompoundModifierModel.class, remap = false)
public class CompoundModifierModelMixin {
    @Shadow @Final private List<ModifierModel> models;

    // Returns cache keys of every model in the list, so a tool gets a new model whenever any of them changes
    @Inject(method = "getCacheKey", at = @At("HEAD"), cancellable = true, require = 0)
    private void scarcity$useEveryCacheKey(IToolStackView tool, ModifierEntry modifier, CallbackInfoReturnable<Object> cir) {
        List<Object> keys = models.stream().map(model -> model.getCacheKey(tool, modifier)).toList();
        cir.setReturnValue(keys.stream().anyMatch(Objects::nonNull) ? keys : null);
    }
}
