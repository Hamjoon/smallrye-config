package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class EnvConfigSource_getProperties_1_SUTest {

    @Test
    public void testGetProperties() throws Exception {
        // Prepare a deterministic environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("TEST_KEY", "value1");
        fakeEnv.put("ANOTHER_KEY", "value2");

        // EnvConfigSource has a package‑private constructor that accepts a Map<String,String>
        // (used by the library for testing). Use reflection to access it.
        Constructor<EnvConfigSource> ctor = EnvConfigSource.class.getDeclaredConstructor(Map.class);
        ctor.setAccessible(true);
        EnvConfigSource source = ctor.newInstance(fakeEnv);

        // The map returned by getProperties() must contain the same entries
        Map<String, String> props = source.getProperties();
        assertEquals("Map size must match the supplied environment", 2, props.size());
        assertEquals("value1", props.get("TEST_KEY"));
        assertEquals("value2", props.get("ANOTHER_KEY"));

        // The returned map must be unmodifiable – attempts to change it should throw
        try {
            props.put("NEW_KEY", "newValue");
            fail("Properties map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Changing the original map after the source has been created must NOT affect the source
        fakeEnv.put("ADDED_LATER", "later");
        assertNull("Source must not reflect modifications to the original map after construction",
                source.getProperties().get("ADDED_LATER"));
    }
}
