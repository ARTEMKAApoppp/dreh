package ru.derzhava.home;

import org.junit.Test;
import static org.junit.Assert.*;

public class LauncherTest {
    @Test public void noHandler() {
        assertFalse(Launcher.open("MAX", entry -> null, unused -> fail()));
        assertFalse(Launcher.open("GOOGLE", entry -> entry, unused -> fail()));
    }

    @Test public void catalog() {
        assertEquals(9, Launcher.values().length);
        for (Launcher app : Launcher.values()) {
            assertTrue(Launcher.open(app.name(), entry -> entry, target -> assertSame(app, target)));
            assertEquals(app == Launcher.DIAL, app.packageName == null);
        }
    }
}
