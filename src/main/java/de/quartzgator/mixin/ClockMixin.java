package de.quartzgator.mixin;

import de.quartzgator.Config;
import net.minecraft.client.ClientClockManager;
import net.minecraft.core.Holder;
import net.minecraft.world.clock.WorldClock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientClockManager.class)
public class ClockMixin {
    @Inject(method = "getTotalTicks", at = @At("RETURN"), cancellable = true)
    private void quartzgator$time(Holder<WorldClock> clock, CallbackInfoReturnable<Long> cir) {
        int time = Config.data.time;
        if (time < 0) return;
        long real = cir.getReturnValue();
        cir.setReturnValue(real - Math.floorMod(real, 24000L) + time);
    }
}
