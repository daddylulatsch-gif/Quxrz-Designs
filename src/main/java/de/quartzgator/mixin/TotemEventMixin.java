package de.quartzgator.mixin;

import de.quartzgator.Config;
import de.quartzgator.Effects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class TotemEventMixin {
    // TAIL: läuft erst auf dem Spiel-Thread
    @Inject(method = "handleEntityEvent", at = @At("TAIL"))
    private void quartzgator$pop(ClientboundEntityEventPacket packet, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (packet.getEventId() == 35 && mc.level != null && packet.getEntity(mc.level) instanceof LivingEntity living) {
            Effects.play(Config.data.totemEffect, living);
        }
    }
}
