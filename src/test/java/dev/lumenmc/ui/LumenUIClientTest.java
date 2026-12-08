package dev.lumenmc.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class LumenUIClientTest {
    @Test
    void modIdMatchesFabricModJson() {
        assertEquals("lumenui", LumenUIClient.MOD_ID);
    }
}
