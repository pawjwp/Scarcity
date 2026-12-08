package net.pawjwp.scarcity.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;
import net.pawjwp.scarcity.Scarcity;
import net.pawjwp.scarcity.compat.tinkers.TinkersCompat;
import slimeknights.tconstruct.library.client.modifiers.model.MaterialModifierModel;
import slimeknights.tconstruct.library.data.AbstractModifierModelMapProvider;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.tools.data.ModifierIds;

import java.util.List;

// The modifier maps that apply textures to Scarcity Tinkers' tools
public class ScarcityModifierModelMaps extends AbstractModifierModelMapProvider {
    public ScarcityModifierModelMaps(PackOutput output) {
        super(output, Scarcity.MOD_ID);
    }

    @Override
    protected void addModels() {
        // Same modifiers as the base Tinkers' pickaxe
        for (RegistryObject<Item> tool : List.of(TinkersCompat.CROOK, TinkersCompat.CRUSHING_HAMMER)) {
            tool(tool.getId())
                    .basic(
                            ModifierIds.diamond, ModifierIds.emerald, ModifierIds.netherite,
                            ModifierIds.reinforced, ModifierIds.overforced, ModifierIds.magnetic, ModifierIds.soulbound,
                            ModifierIds.experienced, ModifierIds.luck, TinkerModifiers.severing.getId(), ModifierIds.silky,
                            ModifierIds.sharpness, ModifierIds.smite, ModifierIds.antiaquatic, ModifierIds.baneOfSssss, ModifierIds.cooling,
                            ModifierIds.knockback, ModifierIds.necrotic,
                            ModifierIds.blasting, ModifierIds.hydraulic
                    )
                    .fluid(ModifierIds.bucketing).tank()
                    .luminosity(15, ModifierIds.lightspeed, ModifierIds.glowing)
                    .luminosity(10, ModifierIds.fiery)
                    .luminosity(7, ModifierIds.haste)
                    .luminosity(2, ModifierIds.unbreakable);
            tool(tool.getId(), "_broken")
                    .basic("_broken", ModifierIds.diamond, ModifierIds.netherite, TinkerModifiers.severing.getId(), ModifierIds.silky, ModifierIds.sharpness)
                    .luminosity(10, "_broken", ModifierIds.fiery);
        }
        // Draw heavy hammering modifier underneath other modifiers and recolor to the tool's material color
        tool(TinkersCompat.CRUSHING_HAMMER.getId()).first(TinkersCompat.HEAVY_HAMMERING,
                new MaterialModifierModel.Index(toolMaterial("crushing_hammer/modifiers/scarcity_heavy_hammering"), null, 0));
    }

    @Override
    public String getName() {
        return "Scarcity Modifier Model Maps";
    }
}
