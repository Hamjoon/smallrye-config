package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class EnvConfigSource_getValue_3_SUTest {

    @Test
    public void testGetValue() throws Exception {
        // Prepare a fake environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("MY_PROP", "envValue");
        fakeEnv.put("OTHER", "otherValue");

        // Create the source (uses System.getenv() internally)
        EnvConfigSource source = new EnvConfigSource();

        // Inject the fake map into the private field that holds the environment.
        // The field name differs between SmallRye versions; try both.
        Field envField;
        try {
            envField = EnvConfigSource.class.getDeclaredField("env");
        } catch (NoSuchFieldException e) {
            envField = EnvConfigSource.class.getDeclaredField("environment");
        }
        envField.setAccessible(true);
        envField.set(source, fakeEnv);

        // 1. Property name is converted to upper‑case with underscores.
        assertEquals("envValue", source.getValue("my.prop"));

        // 2. A name that already matches an environment variable works as‑is.
        assertEquals("otherValue", source.getValue("OTHER"));

        // 3. Unknown property returns null.
        assertNull(source.getValue("non.existent"));
    }
}
