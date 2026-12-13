package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefaultValuesConfigSource#getPropertyNames()}.
 *
 * The {@code DefaultValuesConfigSource} class does not expose a public constructor that
 * accepts a map of default values, nor does it provide a setter for its internal
 * storage.  For the purpose of this unit test we therefore use reflection to inject
 * a known map into the private {@code properties} field (the actual field name used
 * by the current implementation).  The test then verifies that {@code getPropertyNames()}
 * returns exactly the keys of that map.
 */
public class DefaultValuesConfigSource_getPropertyNames_1_STest {

    @Test
    public void testGetPropertyNames() throws Exception {
        // Prepare a map with a few distinct entries.
        Map<String, String> defaults = new HashMap<>();
        defaults.put("app.name", "demo");
        defaults.put("app.version", "1.0.0");
        defaults.put("feature.enabled", "true");

        // Create an instance using the no‑arg constructor.
        DefaultValuesConfigSource source = new DefaultValuesConfigSource();

        // Inject the map into the private field that holds the properties.
        // The field name in the current SmallRye Config implementation is "properties".
        // If the implementation changes, this test will fail, signalling that the
        // contract of {@code getPropertyNames()} should be re‑validated.
        Field field = DefaultValuesConfigSource.class.getDeclaredField("properties");
        field.setAccessible(true);
        field.set(source, defaults);

        // Invoke the method under test.
        Set<String> propertyNames = source.getPropertyNames();

        // Verify that the returned set contains exactly the keys we injected.
        assertNotNull("The returned set must not be null", propertyNames);
        assertEquals("The size of the returned set must match the number of injected keys",
                defaults.size(), propertyNames.size());
        assertTrue("All injected keys must be present in the returned set",
                propertyNames.containsAll(defaults.keySet()));
    }
}
