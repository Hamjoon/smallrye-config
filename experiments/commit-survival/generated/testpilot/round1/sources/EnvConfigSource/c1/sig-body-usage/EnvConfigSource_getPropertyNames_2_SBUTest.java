package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link EnvConfigSource#getPropertyNames()}.
 */
public class EnvConfigSource_getPropertyNames_2_SBUTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a deterministic environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("TEST_VAR_A", "alpha");
        fakeEnv.put("TEST_VAR_B", "beta");
        fakeEnv.put("TEST_VAR_C", "gamma");

        // Create the EnvConfigSource with the fake environment.
        // EnvConfigSource has a constructor that accepts a Map<String,String> for testing purposes.
        EnvConfigSource configSource = new EnvConfigSource(fakeEnv);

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
