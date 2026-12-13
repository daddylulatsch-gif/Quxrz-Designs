package de.quartzgator.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.quartzgator.Config;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import org.joml.Quaternionfc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemEntityRenderer.class)
public class FlatDropMixin {
    // Nach der Drehung zusätzlich flach legen. require = 0: fehlt die Stelle, startet das Spiel trotzdem.
    @WrapOperation(method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;mulPose(Lorg/joml/Quaternionfc;)V"), require = 0)
    private void quartzgator$flat(PoseStack pose, Quaternionfc rotation, Operation<Void> original) {
        original.call(pose, rotation);
        if (Config.data.flatDrops) original.call(pose, (Quaternionfc) Axis.XP.rotationDegrees(90f));
    }
}
