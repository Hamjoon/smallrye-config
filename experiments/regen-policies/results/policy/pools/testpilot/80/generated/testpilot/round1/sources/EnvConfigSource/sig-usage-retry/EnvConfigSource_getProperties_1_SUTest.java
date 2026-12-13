package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link EnvConfigSource#getProperties()}.
 */
public class EnvConfigSource_getProperties_1_SUTest {

    @Test
    public void testGetProperties() throws Exception {
        // Prepare a deterministic environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("TEST_KEY", "testValue");
        fakeEnv.put("ANOTHER_KEY", "anotherValue");

        // Create the EnvConfigSource using the default constructor
        EnvConfigSource configSource = new EnvConfigSource();

        // Inject the fake environment map via reflection (the constructor does not accept a map in this version)
        Field envField = EnvConfigSource.class.getDeclaredField("env");
        envField.setAccessible(true);
        envField.set(configSource, fakeEnv);

        // Retrieve the properties map
        Map<String, String> properties = configSource.getProperties();

        // Verify that the map contains the expected entries
        assertEquals("testValue", properties.get("TEST_KEY"));
        assertEquals("anotherValue", properties.get("ANOTHER_KEY"));
        assertThat(properties.keySet(), Matchers.hasItems("TEST_KEY", "ANOTHER_KEY"));

        // Verify that the returned map is unmodifiable (as required by the contract)
        try {
            properties.put("NEW_KEY", "newValue");
            fail("Expected UnsupportedOperationException when modifying the properties map");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Ensure that subsequent calls return the same (unmodifiable) view
        Map<String, String> secondCall = configSource.getProperties();
        assertSame("Subsequent calls should return the same map instance", properties, secondCall);
    }
}
