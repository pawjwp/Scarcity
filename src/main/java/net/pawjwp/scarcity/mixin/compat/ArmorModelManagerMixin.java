package net.pawjwp.scarcity.mixin.compat;

import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.pawjwp.scarcity.compat.tinkers.ModifierArmorLayers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

// Adds custom Tinkers' modifier layers to Tinkers' armor models
@Pseudo
@Mixin(targets = "slimeknights.tconstruct.library.client.armor.ArmorModelManager", remap = false)
public class ArmorModelManagerMixin {

    // Wrap both the obfuscated and deobfuscated names
    @WrapOperation(method = {
            "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            "m_5787_(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V"},
            at = @At(value = "INVOKE", target = "Lslimeknights/mantle/data/loadable/record/RecordLoadable;convert(Lcom/google/gson/JsonElement;Ljava/lang/String;)Ljava/lang/Object;"),
            require = 0)
    private Object scarcity$addModifierLayers(@Coerce Object loadable, JsonElement json, String key, Operation<Object> original) {
        return ModifierArmorLayers.addLayers(original.call(loadable, json, key), key);
    }
}
