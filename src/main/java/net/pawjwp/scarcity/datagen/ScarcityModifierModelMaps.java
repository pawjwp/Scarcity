package net.pawjwp.scarcity.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;
import net.pawjwp.scarcity.Scarcity;
import net.pawjwp.scarcity.compat.tinkers.TinkersCompat;
import slimeknights.tconstruct.library.client.modifiers.NormalModifierModel;
import slimeknights.tconstruct.library.client.modifiers.model.ConditionalModifierModel;
import slimeknights.tconstruct.library.client.modifiers.model.MaterialModifierModel;
import slimeknights.tconstruct.library.data.AbstractModifierModelMapProvider;
import slimeknights.tconstruct.library.json.predicate.tool.HasModifierPredicate;
import slimeknights.tconstruct.library.json.predicate.tool.ToolStackPredicate;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.modules.util.ModifierCondition;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.tools.data.ModifierIds;

import java.util.List;

// The modifier maps that apply textures to Scarcity Tinkers' tools
public class ScarcityModifierModelMaps extends AbstractModifierModelMapProvider {
    // If the tool has the Heavy Hammering modifier or not
    private static final ModifierCondition<IToolStackView> HAS_HEAVY_HAMMERING = ModifierCondition.ANY_TOOL.with(
            ToolStackPredicate.context(HasModifierPredicate.hasUpgrade(TinkersCompat.HEAVY_HAMMERING, 1)));
    private static final ModifierCondition<IToolStackView> NO_HEAVY_HAMMERING = ModifierCondition.ANY_TOOL.with(
            ToolStackPredicate.context(HasModifierPredicate.hasUpgrade(TinkersCompat.HEAVY_HAMMERING, 1).inverted()));

    public ScarcityModifierModelMaps(PackOutput output) {
        super(output, Scarcity.MOD_ID);
    }

    @Override
    protected void addModels() {
        // Modifiers with alternate heavy hammering textures (unbreakable is added separately)
        ModifierId[] heavyTextureModifiers = {
                ModifierIds.diamond,
                ModifierIds.netherite,
                TinkerModifiers.severing.getId(),
                ModifierIds.silky,
                ModifierIds.sharpness,
                ModifierIds.reinforced,
                ModifierIds.overforced
        };
        // Modifiers with alternate broken heavy hammering textures
        ModifierId[] heavyBrokenTextureModifiers = {
                ModifierIds.diamond,
                ModifierIds.netherite,
                TinkerModifiers.severing.getId(),
                ModifierIds.silky,
                ModifierIds.sharpness
        };

        // Same modifiers as the base Tinkers' pickaxe (heavy hammering ones added separately)
        for (RegistryObject<Item> tool : List.of(TinkersCompat.CROOK, TinkersCompat.CRUSHING_HAMMER)) {
            tool(tool.getId())
                    .basic(
                            ModifierIds.emerald, ModifierIds.magnetic, ModifierIds.soulbound,
                            ModifierIds.experienced, ModifierIds.luck,
                            ModifierIds.smite, ModifierIds.antiaquatic, ModifierIds.baneOfSssss, ModifierIds.cooling,
                            ModifierIds.knockback, ModifierIds.necrotic,
                            ModifierIds.blasting, ModifierIds.hydraulic
                    )
                    .fluid(ModifierIds.bucketing).tank()
                    .luminosity(15, ModifierIds.lightspeed, ModifierIds.glowing)
                    .luminosity(10, ModifierIds.fiery)
                    .luminosity(7, ModifierIds.haste);
            tool(tool.getId(), "_broken").luminosity(10, "_broken", ModifierIds.fiery);
        }
        tool(TinkersCompat.CROOK.getId()).basic(heavyTextureModifiers).luminosity(2, ModifierIds.unbreakable);
        tool(TinkersCompat.CROOK.getId(), "_broken").basic("_broken", heavyBrokenTextureModifiers);

        // Draw heavy hammering modifier underneath other modifiers and recolor to the tool's material color
        Builder hammerMap = tool(TinkersCompat.CRUSHING_HAMMER.getId()).first(TinkersCompat.HEAVY_HAMMERING,
                new MaterialModifierModel.Index(toolMaterial("crushing_hammer/modifiers/scarcity_heavy_hammering"), null, 0));
        heavyModifierTextureSwap(hammerMap, "", 0, heavyTextureModifiers);
        heavyModifierTextureSwap(hammerMap, "", 2, ModifierIds.unbreakable);
        Builder brokenHammerMap = tool(TinkersCompat.CRUSHING_HAMMER.getId(), "_broken").first(TinkersCompat.HEAVY_HAMMERING,
                new MaterialModifierModel.Index(toolMaterial("crushing_hammer/modifiers/scarcity_heavy_hammering_broken"), null, 0));
        heavyModifierTextureSwap(brokenHammerMap, "_broken", 0, heavyBrokenTextureModifiers);
    }

    // Add crushing hammer modifiers that use alternate textures when the hammer has the heavy hammering modifier
    private void heavyModifierTextureSwap(Builder map, String suffix, int light, ModifierId... modifiers) {
        for (ModifierId modifier : modifiers) {
            String texture = "crushing_hammer/modifiers/" + modifier.getNamespace() + '_' + modifier.getPath();
            map.modifier(modifier,
                    new ConditionalModifierModel(HAS_HEAVY_HAMMERING, new NormalModifierModel(toolMaterial(texture + "_heavy" + suffix), null, -1, light)),
                    new ConditionalModifierModel(NO_HEAVY_HAMMERING, new NormalModifierModel(toolMaterial(texture + suffix), null, -1, light)));
        }
    }

    @Override
    public String getName() {
        return "Scarcity Modifier Model Maps";
    }
}
