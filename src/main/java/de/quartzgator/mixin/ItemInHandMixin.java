package de.quartzgator.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.quartzgator.Config;
import de.quartzgator.RenderContext;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandMixin {
    @Inject(method = "submitArmWithItem", at = @At("HEAD"))
    private void quartzgator$start(AbstractClientPlayer player, float partial, float xRot, InteractionHand hand,
                                   float attack, ItemStack stack, float armHeight, PoseStack pose,
                                   SubmitNodeCollector collector, int light, CallbackInfo ci) {
        RenderContext.dropped = false;
        RenderContext.scale = stack.isEmpty() ? 1f : Config.data.hand(stack);
    }

    @Inject(method = "submitArmWithItem", at = @At("RETURN"))
    private void quartzgator$end(CallbackInfo ci) {
        RenderContext.reset();
    }
}
