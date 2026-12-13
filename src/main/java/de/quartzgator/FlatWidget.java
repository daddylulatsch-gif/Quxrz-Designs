package de.quartzgator;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Function;

/** Button oder Regler in der eingestellten UI-Farbe. */
public class FlatWidget extends AbstractWidget {
    private final Runnable onPress;
    private final Consumer<Float> onSlide;
    private final Function<Float, String> label;
    private final float min, max;
    private float value;

    private FlatWidget(int x, int y, int w, Runnable onPress, Consumer<Float> onSlide,
                       Function<Float, String> label, float min, float max, float value) {
        super(x, y, w, 18, Component.literal(label.apply(value)));
        this.onPress = onPress;
        this.onSlide = onSlide;
        this.label = label;
        this.min = min;
        this.max = max;
        this.value = value;
    }

    public static FlatWidget button(int x, int y, int w, String text, Runnable onPress) {
        return new FlatWidget(x, y, w, onPress, null, v -> text, 0, 1, 0);
    }

    public static FlatWidget slider(int x, int y, int w, float min, float max, float value,
                                    Function<Float, String> label, Consumer<Float> onSlide) {
        return new FlatWidget(x, y, w, null, onSlide, label, min, max, value);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int x = getX(), y = getY();
        g.fill(x, y, x + getWidth(), y + getHeight(), Config.data.color(isHovered() ? 0.8f : 0.6f));
        if (onSlide != null) {
            int filled = (int) ((value - min) / (max - min) * getWidth());
            g.fill(x, y, x + filled, y + getHeight(), Config.data.color(1.0f));
        }
        g.centeredText(Minecraft.getInstance().font, label.apply(value), x + getWidth() / 2, y + 5, 0xFFFFFFFF);
    }

    private void slideTo(double mouseX) {
        float t = (float) Math.clamp((mouseX - getX()) / getWidth(), 0.0, 1.0);
        value = Math.round((min + t * (max - min)) * 20f) / 20f;
        onSlide.accept(value);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        if (onSlide != null) slideTo(event.x());
        else onPress.run();
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        if (onSlide != null) slideTo(event.x());
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
