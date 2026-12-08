package dev.lumenmc.ui.regress;

import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.Bootstrap;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Enough of a client to build screens without a window: blank (never constructed) Minecraft and Font instances with fixed-width text. Anything
 * that would really draw still fails, so tests only drive layout, state and input.
 */
final class Headless {
    private Headless() {
    }

    /** Focusing a text box would talk to the OS window. */
    private static final class NoTextInput extends com.mojang.blaze3d.platform.TextInputManager {
        NoTextInput() {
            super(null);
        }

        @Override
        public void onTextInputFocusChange(Object owner, boolean focused) {
        }
    }

    static void boot() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        try {
            Minecraft mc = blank(Minecraft.class);
            set(Minecraft.class, null, "instance", mc);
            Font font = blank(Font.class);
            set(Font.class, font, "splitter", new net.minecraft.client.StringSplitter((codepoint, style) -> 6));
            set(Minecraft.class, mc, "font", font);
            set(Minecraft.class, mc, "textInputManager", new NoTextInput());
            set(Minecraft.class, mc, "gui", blank(net.minecraft.client.gui.Gui.class));
        } catch (Exception e) {
            throw new AssertionError(e);
        }
    }

    private static <T> T blank(Class<T> type) throws Exception {
        Field f = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
        f.setAccessible(true);
        Object unsafe = f.get(null);
        return type.cast(unsafe.getClass().getMethod("allocateInstance", Class.class).invoke(unsafe, type));
    }

    private static void set(Class<?> owner, Object target, String name, Object value) throws Exception {
        Field f = owner.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    static void size(Screen s, int w, int h) {
        s.width = w;
        s.height = h;
    }

    /** Calls a non-public method, rethrowing what it throws. */
    static Object call(Class<?> owner, Object target, String name, Class<?>[] types, Object... args) throws Throwable {
        Method m = owner.getDeclaredMethod(name, types);
        m.setAccessible(true);
        try {
            return m.invoke(target, args);
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw e.getCause();
        }
    }

    static Object field(Class<?> owner, Object target, String name) throws Exception {
        Field f = owner.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }
}
