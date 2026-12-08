package dev.lumenmc.ui.dialog;

import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.layout.Row;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/** "Are you sure?" dialog. The confirm label turns red when {@code destructive}. Returns to the parent either way. */
public final class ConfirmDialog extends Modal {
    private static final int WIDTH = 220;

    private final Component message;
    private final Component confirmLabel;
    private final boolean destructive;
    private final Runnable onConfirm;
    private List<FormattedCharSequence> lines = List.of();

    public ConfirmDialog(Screen parent, Component title, Component message, Component confirmLabel, boolean destructive,
                         Runnable onConfirm) {
        super(title, parent);
        this.message = message;
        this.confirmLabel = confirmLabel;
        this.destructive = destructive;
        this.onConfirm = onConfirm;
    }

    /** Opens a confirm dialog over {@code parent}. */
    public static void open(Screen parent, String title, String message, String confirm, boolean destructive,
                            Runnable onConfirm) {
        Minecraft.getInstance().setScreenAndShow(new ConfirmDialog(parent, Component.literal(title),
                Component.literal(message), Component.literal(confirm), destructive, onConfirm));
    }

    @Override
    protected int contentWidth() {
        return WIDTH;
    }

    @Override
    protected int contentHeight() {
        lines = font.split(message, WIDTH);
        return lines.size() * font.lineHeight + 12 + theme().buttonHeight();
    }

    @Override
    protected void build(Rect content) {
        int by = content.bottom() - theme().buttonHeight();
        List<Rect> cells = Row.split(new Rect(content.x(), by, content.w(), theme().buttonHeight()), 2, theme().gap());
        Component label = destructive ? Component.empty().append(confirmLabel).withColor(palette().negative())
                : confirmLabel;
        addRenderableWidget(Button.builder(label, b -> {
            onConfirm.run();
            finish();
        }).bounds(cells.get(0).x(), by, cells.get(0).w(), theme().buttonHeight()).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), b -> close())
                .bounds(cells.get(1).x(), by, cells.get(1).w(), theme().buttonHeight()).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
        super.extractRenderState(g, mouseX, mouseY, partial);
        int y = panel().y() + PAD + font.lineHeight + 8;
        for (FormattedCharSequence line : lines) {
            g.text(font, line, panel().x() + (panel().w() - WIDTH) / 2, y, palette().text());
            y += font.lineHeight;
        }
    }
}
