package de.quartzgator.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.quartzgator.Config;
import de.quartzgator.RenderContext;
import de.quartzgator.ScaledDrop;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public class ItemEntityRendererMixin {
    private static final String EXTRACT = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V";
    private static final String SUBMIT = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V";

    @Inject(method = EXTRACT, at = @At("TAIL"))
    private void quartzgator$extract(ItemEntity entity, ItemEntityRenderState state, float partial, CallbackInfo ci) {
        ((ScaledDrop) state).quartzgator$setScale(Config.data.drop(entity.getItem()));
    }

    @Inject(method = SUBMIT, at = @At("HEAD"))
    private void quartzgator$start(ItemEntityRenderState state, PoseStack pose, SubmitNodeCollector collector,
                                   CameraRenderState camera, CallbackInfo ci) {
        RenderContext.scale = ((ScaledDrop) state).quartzgator$getScale();
        RenderContext.dropped = true;
    }

    @Inject(method = SUBMIT, at = @At("RETURN"))
    private void quartzgator$end(CallbackInfo ci) {
        RenderContext.reset();
    }
}
