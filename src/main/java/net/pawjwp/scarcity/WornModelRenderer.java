package net.pawjwp.scarcity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;

// Places models worn on the body
public final class WornModelRenderer {

    // Moves to a centered spot on a player's back
    public static void toBack(LivingEntity wearer, PoseStack poseStack) {
        if (wearer.isCrouching()) {
            poseStack.translate(0.0, 3.0 / 16, 0.0);
            poseStack.mulPose(Axis.XP.rotationDegrees(210));
            poseStack.translate(0.0, -6.25 / 16, -2.6 / 16);
        } else {
            poseStack.mulPose(Axis.XP.rotationDegrees(180)); // flip upright + face toward the back
            poseStack.translate(0.0, -6.0 / 16, -3.0 / 16); // 6px down, 3px off the back
        }
    }

    // Moves to the center of a body part and follows its movement
    public static void toPart(ModelPart part, float centerY, PoseStack poseStack) {
        part.translateAndRotate(poseStack);
        poseStack.translate(0.0, centerY / 16, 0.0);
        poseStack.mulPose(Axis.XP.rotationDegrees(180)); // flip upright + face toward the back
    }
}
