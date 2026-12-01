package net.pawjwp.scarcity.compat.tinkers;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.pawjwp.scarcity.Scarcity;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.tconstruct.library.client.armor.ArmorModelManager.ArmorModel;
import slimeknights.tconstruct.library.client.armor.texture.ArmorTextureSupplier;
import slimeknights.tconstruct.library.client.armor.texture.FirstArmorTextureSupplier;
import slimeknights.tconstruct.library.client.armor.texture.FixedArmorTextureSupplier;
import slimeknights.tconstruct.library.client.armor.texture.MaterialArmorTextureSupplier;
import slimeknights.tconstruct.library.client.armor.texture.TintedArmorTexture;
import slimeknights.tconstruct.library.client.armor.texture.TrimArmorTextureSupplier;
import slimeknights.tconstruct.library.client.materials.MaterialRenderInfo;
import slimeknights.tconstruct.library.client.materials.MaterialRenderInfoLoader;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.ArrayList;
import java.util.List;

// Draws a layer for each of Scarcity's armor modifiers on each Tinkers' armor model
// Draws tinker_armor/<armor set>/<modifier>_armor.png and <modifier>_leggings.png if present
// If not, default to tinker_armor/<modifier>_armor.png and <modifier>_leggings.png
// The optional <modifier>_glow_armor.png and <modifier>_glow_leggings.png is drawn at a set brightness on top
public final class ModifierArmorLayers {

    // A modifier's layer, if it draws under the default armor layers, if it's tinted by its material, and its glow level
    private record Layer(String modifier, boolean underArmor, boolean tinted, int glow) {}

    // The layers in the order they are drawn
    private static final List<Layer> LAYERS = List.of(
            new Layer("insulated", true, false, 15),
            new Layer("sealed", true, false, 15),
            new Layer("thermal_regulation", false, false, 7),
            new Layer("life_support", false, true, 7),
            new Layer("heat_shielding", false, true, 7)
    );

    // Returns the armor model with modifier layers added
    public static Object addLayers(Object loaded, String key) {
        String set = ResourceLocation.parse(key).getPath();
        List<ArmorTextureSupplier> under = new ArrayList<>();
        List<ArmorTextureSupplier> over = new ArrayList<>();
        for (Layer layer : LAYERS) {
            ModifierId modifier = new ModifierId(Scarcity.MOD_ID, layer.modifier());
            List<ArmorTextureSupplier> list = layer.underArmor() ? under : over;
            list.add(new OnlyWithModifier(modifier, new FirstArmorTextureSupplier(
                    texture(set + "/" + layer.modifier(), layer.tinted()), texture(layer.modifier(), layer.tinted()))));
            list.add(new OnlyWithModifier(modifier, new FirstArmorTextureSupplier(
                    glow(set + "/" + layer.modifier(), layer), glow(layer.modifier(), layer))));
        }

        List<ArmorTextureSupplier> layers = new ArrayList<>(((ArmorModel) loaded).layers());
        int trim = 0;
        while (trim < layers.size() && !(layers.get(trim) instanceof TrimArmorTextureSupplier)) {
            trim++;
        }
        layers.addAll(trim, over);
        layers.addAll(0, under);
        return new ArmorModel(layers);
    }

    // A modifier texture, optionally tinted by the armor's primary material
    private static ArmorTextureSupplier texture(String name, boolean tinted) {
        ResourceLocation prefix = ResourceLocation.fromNamespaceAndPath(Scarcity.MOD_ID, name + "_");
        return tinted ? new MaterialArmorTextureSupplier.Material(prefix, 0) : new FixedArmorTextureSupplier(prefix, "", -1, 0, null);
    }

    // A modifier glow texture, drawn at the layer's set brightness with its tint
    private static ArmorTextureSupplier glow(String name, Layer layer) {
        ResourceLocation prefix = ResourceLocation.fromNamespaceAndPath(Scarcity.MOD_ID, name + "_glow_");
        return layer.tinted() ? new TintedGlow(prefix, layer.glow()) : new FixedArmorTextureSupplier(prefix, "", -1, layer.glow(), null);
    }

    // A material-tinted glow texture
    private record TintedGlow(ResourceLocation prefix, int luminosity) implements ArmorTextureSupplier {
        @Override
        public ArmorTexture getArmorTexture(ItemStack stack, TextureType type, RegistryAccess access) {
            ResourceLocation name = prefix.withSuffix(type == TextureType.LEGGINGS ? "leggings" : "armor");
            if (type == TextureType.WINGS || !TEXTURE_VALIDATOR.test(name)) {
                return ArmorTexture.EMPTY;
            }
            int color = MaterialRenderInfoLoader.INSTANCE.getRenderInfo(ToolStack.from(stack).getMaterial(0).getVariant())
                    .map(MaterialRenderInfo::vertexColor).orElse(-1);
            return new TintedArmorTexture(ArmorTextureSupplier.getTexturePath(name), color, luminosity);
        }

        @Override
        public RecordLoadable<? extends ArmorTextureSupplier> getLoader() {
            throw new UnsupportedOperationException("Scarcity's modifier armor layers can't be written to JSON");
        }
    }

    // Draws a layer if the armor piece has the modifier
    private record OnlyWithModifier(ModifierId modifier, ArmorTextureSupplier layer) implements ArmorTextureSupplier {
        @Override
        public ArmorTexture getArmorTexture(ItemStack stack, TextureType type, RegistryAccess access) {
            return ModifierUtil.getModifierLevel(stack, modifier) > 0 ? layer.getArmorTexture(stack, type, access) : ArmorTexture.EMPTY;
        }

        @Override
        public RecordLoadable<? extends ArmorTextureSupplier> getLoader() {
            throw new UnsupportedOperationException("Scarcity's modifier armor layers can't be written to JSON");
        }
    }
}
