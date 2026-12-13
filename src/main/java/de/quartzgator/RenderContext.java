package de.quartzgator;

/** Merkt sich, welches Item gerade gezeichnet wird (nur Render-Thread). */
public class RenderContext {
    public static float scale = 1f;
    public static boolean dropped = false;

    public static void reset() {
        scale = 1f;
        dropped = false;
    }
}
