package gg.garf.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class GarfVisualsScreen extends Screen {
    private long openedAt;

    public GarfVisualsScreen() {
        super(Text.literal("Garf Visuals"));
    }

    @Override
    protected void init() {
        openedAt = System.currentTimeMillis();
        int centerX = this.width / 2;
        int top = this.height / 2 - 66;
        int buttonWidth = 190;
        int left = centerX - buttonWidth / 2;

        addDrawableChild(net.minecraft.client.gui.widget.ButtonWidget.builder(
                toggleText("Visuals", GarfVisualsClient.visualsEnabled),
                button -> {
                    GarfVisualsClient.visualsEnabled = !GarfVisualsClient.visualsEnabled;
                    button.setMessage(toggleText("Visuals", GarfVisualsClient.visualsEnabled));
                }).dimensions(left, top, buttonWidth, 20).build());

        addDrawableChild(net.minecraft.client.gui.widget.ButtonWidget.builder(
                toggleText("Ambient particles", GarfVisualsClient.ambientEnabled),
                button -> {
                    GarfVisualsClient.ambientEnabled = !GarfVisualsClient.ambientEnabled;
                    button.setMessage(toggleText("Ambient particles", GarfVisualsClient.ambientEnabled));
                }).dimensions(left, top + 25, buttonWidth, 20).build());

        addDrawableChild(net.minecraft.client.gui.widget.ButtonWidget.builder(
                toggleText("Sprint trail", GarfVisualsClient.sprintTrailEnabled),
                button -> {
                    GarfVisualsClient.sprintTrailEnabled = !GarfVisualsClient.sprintTrailEnabled;
                    button.setMessage(toggleText("Sprint trail", GarfVisualsClient.sprintTrailEnabled));
                }).dimensions(left, top + 50, buttonWidth, 20).build());

        addDrawableChild(net.minecraft.client.gui.widget.ButtonWidget.builder(
                toggleText("Hurt burst", GarfVisualsClient.hurtBurstEnabled),
                button -> {
                    GarfVisualsClient.hurtBurstEnabled = !GarfVisualsClient.hurtBurstEnabled;
                    button.setMessage(toggleText("Hurt burst", GarfVisualsClient.hurtBurstEnabled));
                }).dimensions(left, top + 75, buttonWidth, 20).build());

        addDrawableChild(net.minecraft.client.gui.widget.ButtonWidget.builder(
                Text.literal("Close"),
                button -> close()).dimensions(left, top + 100, buttonWidth, 20).build());
    }

    private static Text toggleText(String name, boolean enabled) {
        return Text.literal(name + ": " + (enabled ? "ON" : "OFF"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xFF050505);

        // Slow drifting monochrome starfield.
        long now = System.currentTimeMillis();
        for (int i = 0; i < 75; i++) {
            double phase = (i * 97.31) + (now - openedAt) * (0.00015 + (i % 4) * 0.00004);
            int x = (int) Math.floorMod((long) (i * 173 + Math.sin(phase) * 24), Math.max(1, width));
            int y = (int) Math.floorMod((long) (i * 89 + Math.cos(phase * 0.7) * 18), Math.max(1, height));
            int alpha = 90 + (int) (70 * (0.5 + 0.5 * Math.sin(phase * 1.8)));
            context.fill(x, y, x + 2, y + 2, (alpha << 24) | 0x00FFFFFF);
        }

        int panelW = 230;
        int panelH = 190;
        int left = width / 2 - panelW / 2;
        int top = height / 2 - panelH / 2;
        context.fill(left - 2, top - 2, left + panelW + 2, top + panelH + 2, 0xFFEDEDED);
        context.fill(left, top, left + panelW, top + panelH, 0xFF101010);
        context.drawCenteredTextWithShadow(textRenderer, "GARF VISUALS", width / 2, top - 19, 0xFFFFFFFF);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
