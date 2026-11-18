package net.pawjwp.scarcity.compat.adastra;

import com.mojang.blaze3d.vertex.PoseStack;
import earth.terrarium.adastra.api.systems.PlanetData;
import earth.terrarium.adastra.client.config.AdAstraConfigClient;
import earth.terrarium.adastra.client.screens.player.OverlayScreen;
import earth.terrarium.adastra.client.utils.ClientData;
import earth.terrarium.adastra.common.items.armor.SpaceSuitItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.event.RenderGuiEvent;
import slimeknights.tconstruct.library.tools.capability.fluid.ToolTankHelper;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

// Client-only space suit features, only loaded if Tinkers Construct and Ad Astra are present
public final class SpaceSuitClient {

    // Draws Ad Astra's oxygen gauge when wearing a chestplate with the life support modifier
    public static void renderOxygenGauge(RenderGuiEvent.Post event) {
        var player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator()) return;

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.renderDebug) return;
        var font = minecraft.font;
        GuiGraphics graphics = event.getGuiGraphics();
        PoseStack poseStack = graphics.pose();

        // Taken from the Oxygen overlay section of Ad Astra's OverlayScreen
        // Oxygen overlay
        var chestStack = player.getInventory().getArmor(2);
        if (SpaceSuitItem.hasFullSet(player) && SpaceSuitModifiers.hasLifeSupport(chestStack)) {
            long amount = SpaceSuitItem.getOxygenAmount(player);
            long capacity = ToolTankHelper.TANK_HELPER.getCapacity(ToolStack.from(chestStack));
            double ratio = (double) amount / capacity;
            int barHeight = (int) (ratio * 52);

            int x = AdAstraConfigClient.oxygenBarX;
            int y = AdAstraConfigClient.oxygenBarY;
            float scale = AdAstraConfigClient.oxygenBarScale;

            poseStack.pushPose();
            poseStack.scale(scale, scale, scale);
            graphics.blit(OverlayScreen.OXYGEN_TANK_EMPTY, x, y, 0, 0, 62, 52, 62, 52);
            graphics.blit(OverlayScreen.OXYGEN_TANK, x, y + 52 - barHeight, 0, 52 - barHeight, 62, barHeight, 62, 52);

            var text = String.format("%.1f%%", ratio * 100);
            int textWidth = font.width(text);
            int color = ratio <= 0 ? 0xDC143C : 0xFFFFFF;
            PlanetData localData = ClientData.getLocalData();
            if (localData != null && localData.oxygen()) {
                color = 0x55ff55;
            }
            graphics.drawString(font, text, (int) (x + (62 - textWidth) / 2f), y + 52 + 3, color);
            poseStack.popPose();
        }
    }
}
