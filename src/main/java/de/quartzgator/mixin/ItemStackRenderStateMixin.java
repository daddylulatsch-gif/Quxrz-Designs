package de.quartzgator.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.quartzgator.RenderContext;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStackRenderState.class)
public class ItemStackRenderStateMixin {
    @Unique
    private boolean quartzgator$pushed;

    @Inject(method = "submit", at = @At("HEAD"))
    private void quartzgator$scale(PoseStack pose, SubmitNodeCollector collector, int light, int overlay,
                                   int outline, CallbackInfo ci) {
        float s = RenderContext.scale;
        quartzgator$pushed = s != 1f;
        if (!quartzgator$pushed) return;
        pose.pushPose();
        if (RenderContext.dropped) {
            // Unterkante bleibt, wo sie ist, damit große Drops nicht im Boden stecken
            AABB box = ((ItemStackRenderState) (Object) this).getModelBoundingBox();
            pose.translate(0f, (float) box.minY * (1f - s), 0f);
        }
        pose.scale(s, s, s);
    }

    @Inject(method = "submit", at = @At("RETURN"))
    private void quartzgator$pop(PoseStack pose, SubmitNodeCollector collector, int light, int overlay,
                                 int outline, CallbackInfo ci) {
        if (quartzgator$pushed) pose.popPose();
        quartzgator$pushed = false;
    }
}
