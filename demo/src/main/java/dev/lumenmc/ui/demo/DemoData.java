package dev.lumenmc.ui.demo;

import java.util.ArrayList;
import java.util.List;

/** Fake waypoints for the list demos. */
final class DemoData {
    static final class Wp {
        final String id;
        String name;
        String folder;
        final int color;
        final int x;
        final int z;
        boolean visible = true;

        Wp(String id, String name, String folder, int color, int x, int z) {
            this.id = id;
            this.name = name;
            this.folder = folder;
            this.color = color;
            this.x = x;
            this.z = z;
        }
    }

    static final List<Wp> WAYPOINTS = new ArrayList<>();
    static final List<String> COLLAPSED = new ArrayList<>();

    static {
        String[] folders = {"Home", "Mines", "Nether", ""};
        String[] names = {"Base", "Farm", "Storage", "Portal", "Iron mine", "Diamonds", "Village", "Stronghold",
                "Fortress", "Bastion", "Spawn", "Ocean monument", "Mansion", "Mushroom isle"};
        int[] colors = {0xFF5555, 0x55FF55, 0x5555FF, 0xFFFF55, 0xFF55FF, 0x55FFFF, 0xFFAA00};
        for (int i = 0; i < names.length; i++) {
            WAYPOINTS.add(new Wp("wp" + i, names[i], folders[i % folders.length], colors[i % colors.length],
                    (i * 397) % 2000 - 1000, (i * 613) % 2000 - 1000));
        }
    }

    private DemoData() {
    }
}
