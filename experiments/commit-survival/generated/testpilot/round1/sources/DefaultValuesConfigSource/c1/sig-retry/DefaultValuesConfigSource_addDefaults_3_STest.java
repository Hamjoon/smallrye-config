package io.smallrye.config;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class DefaultValuesConfigSource_addDefaults_3_STest {

    @Test
    public void testAddDefaults() throws Exception {
        // -----------------------------------------------------------------
        // 1. Obtain the default values that the source would provide.
        //    We do this via the public ConfigSource API instead of
        //    reflection on a private field (the field name changed in
        //    recent SmallRye Config versions).
        // -----------------------------------------------------------------
        Constructor<DefaultValuesConfigSource> ctor = DefaultValuesConfigSource.class
                .getDeclaredConstructor();
        ctor.setAccessible(true);
        DefaultValuesConfigSource source = ctor.newInstance();

        Map<String, String> expectedDefaults = source.getProperties();
        assertNotNull("Default values map should not be null", expectedDefaults);
        assertFalse("Default values map should contain at least one entry for a meaningful test",
                expectedDefaults.isEmpty());

        // -----------------------------------------------------------------
        // 2. Prepare a user‑supplied map that already contains one of the
        //    default entries with a custom value.
        // -----------------------------------------------------------------
        Map<String, String> userProperties = new HashMap<>();

        // Pick an arbitrary key from the defaults
        String overriddenKey = expectedDefaults.keySet().iterator().next();
        String originalDefaultValue = expectedDefaults.get(overriddenKey);
        String customValue = "custom-" + originalDefaultValue;
        userProperties.put(overriddenKey, customValue);

        // -----------------------------------------------------------------
        // 3. Invoke the method under test.
        // -----------------------------------------------------------------
        source.addDefaults(userProperties);

        // -----------------------------------------------------------------
        // 4. Verify that all default entries are now present.
        // -----------------------------------------------------------------
        for (Map.Entry<String, String> entry : expectedDefaults.entrySet()) {
            assertTrue("Result map should contain key: " + entry.getKey(),
                    userProperties.containsKey(entry.getKey()));
        }

        // -----------------------------------------------------------------
        // 5. Verify that the pre‑existing entry was NOT overwritten.
        // -----------------------------------------------------------------
        assertEquals("Existing value should not be overwritten by defaults",
                customValue, userProperties.get(overriddenKey));

        // -----------------------------------------------------------------
        // 6. Verify that keys which were not present before now have the
        //    correct default value.
        // -----------------------------------------------------------------
        for (Map.Entry<String, String> entry : expectedDefaults.entrySet()) {
            if (!entry.getKey().equals(overriddenKey)) {
                assertEquals("Default value should be added for key: " + entry.getKey(),
                        entry.getValue(), userProperties.get(entry.getKey()));
            }
        }
    }
}
