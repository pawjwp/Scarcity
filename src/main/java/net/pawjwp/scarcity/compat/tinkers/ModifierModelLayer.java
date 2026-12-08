package net.pawjwp.scarcity.compat.tinkers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.data.ModelData;
import net.pawjwp.scarcity.Scarcity;
import net.pawjwp.scarcity.WornModelRenderer;
import slimeknights.tconstruct.library.client.model.ModelProperties;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.item.armor.ModifiableArmorItem;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.Set;
import java.util.stream.Collectors;

// Draws 3D models for Scarcity's armor modifiers on each Tinkers' armor model
// Model are stored at models/armor/<modifier namespace>/<modifier>/<helmet, chestplate, leggings or boots>.json
public class ModifierModelLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final String FOLDER = "armor";

    private static Set<ResourceLocation> models = Set.of();

    public ModifierModelLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    // Registers every modifier model in Scarcity's asset list
    public static void registerModels(ModelEvent.RegisterAdditional event) {
        models = Minecraft.getInstance().getResourceManager().listResources("models/" + FOLDER, file -> file.getPath().endsWith(".json")).keySet().stream()
                .filter(file -> file.getNamespace().equals(Scarcity.MOD_ID))
                .map(file -> file.withPath(path -> path.substring("models/".length(), path.length() - ".json".length())))
                .collect(Collectors.toUnmodifiableSet());
        models.forEach(event::register);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int light, AbstractClientPlayer player, float limbSwing,
                       float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (models.isEmpty()) {
            return;
        }
        for (ItemStack stack : player.getArmorSlots()) {
            if (!(stack.getItem() instanceof ModifiableArmorItem armor)) {
                continue;
            }
            ToolStack tool = ToolStack.from(stack);
            for (ModifierEntry entry : tool.getModifiers()) {
                ResourceLocation id = entry.getId();
                ResourceLocation model = ResourceLocation.fromNamespaceAndPath(Scarcity.MOD_ID,
                        FOLDER + "/" + id.getNamespace() + "/" + id.getPath() + "/" + armor.getType().getName());
                if (!models.contains(model)) {
                    continue;
                }
                MaterialVariantId material = tool.getMaterial(0).getVariant();
                switch (armor.getType()) {
                    case HELMET -> renderOnPart(model, getParentModel().head, -4, material, poseStack, buffer, light);
                    case CHESTPLATE -> {
                        poseStack.pushPose();
                        WornModelRenderer.toBack(player, poseStack);
                        renderModel(model, material, poseStack, buffer, light);
                        poseStack.popPose();
                    }
                    default -> {
                        renderOnPart(model, getParentModel().rightLeg, 6, material, poseStack, buffer, light);
                        renderOnPart(model, getParentModel().leftLeg, 6, material, poseStack, buffer, light);
                    }
                }
            }
        }
    }

    // Draws the model centered on a body part
    private static void renderOnPart(ResourceLocation model, ModelPart part, float centerY, MaterialVariantId material, PoseStack poseStack, MultiBufferSource buffer, int light) {
        poseStack.pushPose();
        WornModelRenderer.toPart(part, centerY, poseStack);
        renderModel(model, material, poseStack, buffer, light);
        poseStack.popPose();
    }

    // Draws the model centered on the current spot (same as the camel packs)
    private static void renderModel(ResourceLocation model, MaterialVariantId material, PoseStack poseStack, MultiBufferSource buffer, int light) {
        poseStack.translate(-0.5, -0.5, -0.5);
        BakedModel baked = Minecraft.getInstance().getModelManager().getModel(model);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS));
        ModelData data = ModelData.builder().with(ModelProperties.MATERIAL, material).build();
        RandomSource random = RandomSource.create();
        for (Direction side : new Direction[] {null, Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST}) {
            random.setSeed(423453);
            for (BakedQuad quad : baked.getQuads(null, side, random, data, null)) {
                // Uses Tinkers' material_block loader colors if present
                consumer.putBulkData(poseStack.last(), quad, 1, 1, 1, 1, light, OverlayTexture.NO_OVERLAY, true);
            }
        }
    }
}
