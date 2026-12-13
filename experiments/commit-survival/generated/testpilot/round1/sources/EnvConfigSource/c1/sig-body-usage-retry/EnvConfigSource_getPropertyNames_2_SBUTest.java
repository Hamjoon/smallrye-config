package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link EnvConfigSource#getPropertyNames()}.
 */
public class EnvConfigSource_getPropertyNames_2_SBUTest {

    @Test
    public void testGetPropertyNames() throws Exception {
        // Prepare a deterministic environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("TEST_VAR_A", "alpha");
        fakeEnv.put("TEST_VAR_B", "beta");
        fakeEnv.put("TEST_VAR_C", "gamma");

        // Create the EnvConfigSource using the constructor that only takes an ordinal.
        // The actual environment map will be replaced via reflection.
        EnvConfigSource configSource = new EnvConfigSource(0);

        // Replace the internal environment map with our fake one.
        // The field name in the current SmallRye Config implementation is "env".
        Field envField = EnvConfigSource.class.getDeclaredField("env");
        envField.setAccessible(true);
        envField.set(configSource, fakeEnv);

        // Invoke the method under test
        Set<String> propertyNames = configSource.getPropertyNames();

        // Verify that the returned set contains exactly the keys we supplied
        assertEquals("Unexpected number of property names", fakeEnv.size(), propertyNames.size());
        assertTrue("Returned set does not contain all expected keys", propertyNames.containsAll(fakeEnv.keySet()));
        // Also ensure no extra keys are present
        for (String name : propertyNames) {
            assertTrue("Returned set contains an unexpected key: " + name, fakeEnv.containsKey(name));
        }
    }
}
