package dev.lumenmc.ui.logic;

import org.jetbrains.annotations.ApiStatus;
import java.util.HashMap;
import java.util.Map;

/** Drops a repeat of the same toast key inside a cooldown, so a loop cannot spam the corner. Pure; time is passed in. */
@ApiStatus.Experimental
public final class ToastGate {
    private final long cooldownMs;
    private final Map<String, Long> last = new HashMap<>();

    public ToastGate(long cooldownMs) {
        this.cooldownMs = cooldownMs;
    }

    /** True when the toast may show now (and records it). */
    public synchronized boolean allow(String key, long nowMs) {
        Long prev = last.get(key);
        if (prev != null && nowMs - prev < cooldownMs && nowMs >= prev) return false;
        last.put(key, nowMs);
        if (last.size() > 256) last.values().removeIf(t -> nowMs - t >= cooldownMs);
        return true;
    }
}
