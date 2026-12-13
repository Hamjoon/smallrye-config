package io.smallrye.config;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class EnvConfigSource_getValue_3_SUTest {

    @Test
    public void testGetValue() {
        // Prepare a fake environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("MY_PROP", "envValue");
        fakeEnv.put("OTHER", "otherValue");

        // Create the source with the fake map (EnvConfigSource has a constructor that accepts a map)
        EnvConfigSource source = new EnvConfigSource(fakeEnv);

        // 1. Property name is converted to upper‑case with underscores.
        assertEquals("envValue", source.getValue("my.prop"));

        // 2. A name that already matches an environment variable works as‑is.
        assertEquals("otherValue", source.getValue("OTHER"));

        // 3. Unknown property returns null.
        assertNull(source.getValue("non.existent"));
    }
}
