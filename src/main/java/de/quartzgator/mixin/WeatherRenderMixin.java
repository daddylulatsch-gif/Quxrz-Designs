package de.quartzgator.mixin;

import de.quartzgator.Config;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Blendet nur die Darstellung aus. Der Regenwert der Welt bleibt, also kein Dreizack-Vorteil.
@Mixin(WeatherEffectRenderer.class)
public class WeatherRenderMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void quartzgator$hide(Vec3 camera, WeatherRenderState state, CallbackInfo ci) {
        if (Config.data.weather != 0) ci.cancel();
    }
}
