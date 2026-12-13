package de.quartzgator.mixin;

import de.quartzgator.ScaledDrop;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemEntityRenderState.class)
public class ItemEntityStateMixin implements ScaledDrop {
    @Unique
    private float quartzgator$scale = 1f;

    @Override
    public float quartzgator$getScale() {
        return quartzgator$scale;
    }

    @Override
    public void quartzgator$setScale(float scale) {
        quartzgator$scale = scale;
    }
}
