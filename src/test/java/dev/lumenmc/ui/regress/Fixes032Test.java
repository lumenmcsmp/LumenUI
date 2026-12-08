package dev.lumenmc.ui.regress;

import dev.lumenmc.ui.logic.ToastGate;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertNull;

class Fixes032Test {
    @Test
    void toastGateSurvivesSeveralThreads() throws InterruptedException {
        ToastGate gate = new ToastGate(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        List<Thread> threads = new ArrayList<>();
        for (int t = 0; t < 8; t++) {
            int id = t;
            Thread th = new Thread(() -> {
                for (int i = 0; i < 20_000; i++) gate.allow(id + ":" + i, i);
            });
            th.setUncaughtExceptionHandler((x, e) -> failure.set(e));
            threads.add(th);
            th.start();
        }
        for (Thread th : threads) th.join(30_000);
        assertNull(failure.get());
    }
}
