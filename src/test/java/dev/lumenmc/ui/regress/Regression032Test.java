package dev.lumenmc.ui.regress;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumenmc.ui.config.ConfigBuilder;
import dev.lumenmc.ui.dialog.ChoiceDialog;
import dev.lumenmc.ui.dialog.ConfirmDialog;
import dev.lumenmc.ui.dialog.ItemPicker;
import dev.lumenmc.ui.dialog.TextPrompt;
import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.logic.ButtonPrefs;
import dev.lumenmc.ui.logic.ListModel;
import dev.lumenmc.ui.logic.Paginator;
import dev.lumenmc.ui.logic.Scroller;
import dev.lumenmc.ui.logic.Selection;
import dev.lumenmc.ui.screen.ListScreen;
import dev.lumenmc.ui.theme.Palette;
import dev.lumenmc.ui.theme.Theme;
import dev.lumenmc.ui.theme.ThemeRegistry;
import dev.lumenmc.ui.widget.ListView;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Regression tests for the 0.3.2 bug pass; screens are driven without a window. */
class Regression032Test {
    @BeforeAll
    static void boot() {
        Headless.boot();
    }

    private static Throwable thrownBy(org.junit.jupiter.api.function.Executable e) {
        try {
            e.execute();
            return null;
        } catch (Throwable t) {
            return t;
        }
    }

    @Test
    void dialogOverAScreenThatWasNeverShownDoesNotTripOnItsWidgets() {
        Screen neverShown = ConfigBuilder.create("x").toggle("a", () -> true, v -> { }, true).build(null);
        var dialog = new ChoiceDialog<Void>(neverShown, Component.literal("Help"), Component.literal("text"), List.of(), v -> { });
        // No graphics here, so drawing still ends in an NPE; it must not be the parent blowing up first.
        Throwable t = thrownBy(() -> dialog.extractRenderState(null, 0, 0, 0));
        assertFalse(t instanceof IndexOutOfBoundsException, String.valueOf(t));
    }

    @Test
    void dialogWithoutAParentDoesNotDereferenceIt() {
        var dialog = new ConfirmDialog(null, Component.literal("t"), Component.literal("m"), Component.literal("ok"), false, () -> { });
        Throwable t = thrownBy(() -> dialog.extractRenderState(null, 0, 0, 0));
        assertFalse(String.valueOf(t).contains("parent"), String.valueOf(t));
    }

    @Test
    void itemPickerOpensBeforeAnyWorldWasLoaded() {
        assertDoesNotThrow(() -> new ItemPicker(null, id -> { }));
    }

    private static EditBox boxOf(TextPrompt p) throws Exception {
        return (EditBox) Headless.field(TextPrompt.class, p, "box");
    }

    private static TextPrompt prompt(List<String> done) throws Throwable {
        TextPrompt p = new TextPrompt(null, Component.literal("t"), "old", 32, s -> true, done::add);
        Headless.size(p, 320, 240);
        build(p);
        return p;
    }

    private static void build(TextPrompt p) throws Throwable {
        Headless.call(TextPrompt.class, p, "build", new Class<?>[] {Rect.class}, new Rect(0, 0, 200, 48));
    }

    @Test
    void textPromptKeepsTypingAcrossAResize() throws Throwable {
        TextPrompt p = prompt(new ArrayList<>());
        boxOf(p).setValue("typed");
        build(p);
        assertEquals("typed", boxOf(p).getValue());
    }

    @Test
    void enterOnCancelDoesNotConfirm() throws Throwable {
        List<String> done = new ArrayList<>();
        TextPrompt p = prompt(done);
        GuiEventListener cancel = p.children().get(p.children().size() - 1);
        p.setFocused(cancel);
        thrownBy(() -> p.keyPressed(new KeyEvent(InputConstants.KEY_RETURN, 0, 0))); // closing needs a real client
        assertEquals(List.of(), done);
    }

    @Test
    void bulkButtonsShowTheLiveSelectionCount() throws Throwable {
        ListScreen<String> s = ListScreen.<String>builder(Component.literal("t"), () -> List.of("a", "b"), x -> x, x -> x)
                .bulk(Component.literal("Delete"), picked -> { })
                .build(null);
        @SuppressWarnings("unchecked")
        Selection<String> sel = (Selection<String>) Headless.field(ListScreen.class, s, "selection");
        sel.setMode(true);
        Headless.size(s, 320, 240);
        Headless.call(ListScreen.class, s, "init", new Class<?>[0]);
        sel.toggle("a");
        sel.toggle("b");
        Headless.call(ListScreen.class, s, "updateButtons", new Class<?>[0]);
        assertTrue(s.children().stream().anyMatch(c -> c instanceof Button b && b.getMessage().getString().equals("Delete (2)")));
    }

    private static ListView<String> view(ListView.Config<String> cfg, boolean paged, Paginator pager) {
        ListModel<String> model = new ListModel<>(x -> x);
        model.setItems(List.of("a", "b", "c", "d", "e"));
        return new ListView<>(0, 0, 100, 44, 22, paged, new Scroller(), pager, model, cfg);
    }

    @Test
    void enterTicksTheRowInSelectMode() {
        ListView.Config<String> cfg = new ListView.Config<>();
        List<String> activated = new ArrayList<>();
        cfg.onActivate = activated::add;
        cfg.selection = new Selection<>();
        cfg.selection.setMode(true);
        ListView<String> v = view(cfg, false, new Paginator());
        v.keyPressed(new KeyEvent(InputConstants.KEY_DOWN, 0, 0));
        v.keyPressed(new KeyEvent(InputConstants.KEY_RETURN, 0, 0));
        assertTrue(cfg.selection.isSelected("a"));
        assertEquals(List.of(), activated);
    }

    @Test
    void sidewaysScrollDoesNotTurnThePage() {
        Paginator pager = new Paginator();
        ListView<String> v = view(new ListView.Config<>(), true, pager);
        pager.setPage(1);
        v.mouseScrolled(10, 10, 1, 0);
        assertEquals(1, pager.page());
    }

    @Test
    void reRegisteringTheCurrentThemeApplies() {
        Theme before = ThemeRegistry.current();
        try {
            Theme changed = before.withPalette(before.id(), Palette.LIGHT.withAccent(0xFF123456));
            ThemeRegistry.register(changed);
            assertEquals(changed, ThemeRegistry.current());
        } finally {
            ThemeRegistry.register(before);
        }
    }

    @Test
    void aTypoInTheShownColumnDoesNotHideTheButton() {
        assertTrue(ButtonPrefs.parse("a:b\ttreu\t0\t0\n").isEnabled("a:b"));
    }
}
