package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Collections;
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

        /*
         * EnvConfigSource does not expose a public constructor that accepts a Map.
         * It has a no‑arg constructor that reads the real process environment.
         * For the purpose of the test we instantiate it via the no‑arg constructor
         * and then, using reflection, replace the internal map that holds the
         * environment variables with our deterministic map.
         */
        Constructor<EnvConfigSource> defaultCtor = EnvConfigSource.class.getDeclaredConstructor();
        defaultCtor.setAccessible(true);
        EnvConfigSource source = defaultCtor.newInstance();

        // Find the (presumably) private field that stores the environment map.
        // The field name may differ between versions, therefore we look for the
        // first field of type Map<String,String>.
        Field envField = null;
        for (Field f : EnvConfigSource.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                envField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal environment map field", envField);
        envField.setAccessible(true);
        // Replace the internal map with our fake one (make a defensive copy to avoid
        // accidental modifications from the source implementation).
        envField.set(source, new HashMap<>(fakeEnv));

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
