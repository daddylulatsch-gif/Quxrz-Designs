package de.quartzgator.mixin;

import de.quartzgator.Config;
import de.quartzgator.QuartzGator;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public class ContainerScreenMixin {
    @Shadow protected Slot hoveredSlot;
    @Shadow protected int leftPos;
    @Shadow protected int topPos;
    @Shadow @Final protected AbstractContainerMenu menu;

    @Unique
    private static boolean quartzgator$locked(Slot slot) {
        return slot != null && slot.container instanceof Inventory
                && Config.data.lockedSlots.contains(slot.getContainerSlot());
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void quartzgator$toggle(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (!QuartzGator.lockKey.matches(event) || hoveredSlot == null || !(hoveredSlot.container instanceof Inventory)) return;
        int index = hoveredSlot.getContainerSlot();
        if (!Config.data.lockedSlots.remove(index)) Config.data.lockedSlots.add(index);
        Config.save();
        cir.setReturnValue(true);
    }

    // Gesperrte Slots werden gar nicht angefasst: kein Wegwerfen, Verschieben oder Tauschen
    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void quartzgator$block(Slot slot, int slotId, int button, ContainerInput input, CallbackInfo ci) {
        boolean block = quartzgator$locked(slot)
                || (input == ContainerInput.SWAP && Config.data.lockedSlots.contains(button));
        if (!block && input == ContainerInput.PICKUP_ALL) {
            // Doppelklick würde sonst gleiche Items aus gesperrten Slots einsammeln
            ItemStack carried = menu.getCarried();
            for (Slot other : menu.slots) {
                if (quartzgator$locked(other) && ItemStack.isSameItemSameComponents(carried, other.getItem())) block = true;
            }
        }
        if (block) ci.cancel();
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void quartzgator$mark(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        for (Slot slot : menu.slots) {
            if (!quartzgator$locked(slot)) continue;
            int x = leftPos + slot.x, y = topPos + slot.y;
            g.fill(x, y, x + 16, y + 1, Config.data.color(1.4f));
            g.fill(x, y + 15, x + 16, y + 16, Config.data.color(1.4f));
            g.fill(x, y, x + 1, y + 16, Config.data.color(1.4f));
            g.fill(x + 15, y, x + 16, y + 16, Config.data.color(1.4f));
        }
    }
}
