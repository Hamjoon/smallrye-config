package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class DefaultValuesConfigSource_addDefaults_3_STest {

    @Test
    public void testAddDefaults() throws Exception {
        // Obtain the private static DEFAULTS map via reflection
        Field defaultsField = DefaultValuesConfigSource.class.getDeclaredField("DEFAULTS");
        defaultsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> expectedDefaults = (Map<String, String>) defaultsField.get(null);
        assertNotNull("DEFAULTS field should not be null", expectedDefaults);
        assertFalse("DEFAULTS should contain at least one entry for a meaningful test", expectedDefaults.isEmpty());

        // Create a map that already contains one of the default entries with a different value
        Map<String, String> userProperties = new HashMap<>();
        // Pick an arbitrary key from the defaults
        String overriddenKey = expectedDefaults.keySet().iterator().next();
        String originalDefaultValue = expectedDefaults.get(overriddenKey);
        String customValue = "custom-" + originalDefaultValue;
        userProperties.put(overriddenKey, customValue);

        // Instantiate DefaultValuesConfigSource (constructor may be non‑public)
        Constructor<DefaultValuesConfigSource> ctor = DefaultValuesConfigSource.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        DefaultValuesConfigSource source = ctor.newInstance();

        // Invoke the method under test
        source.addDefaults(userProperties);

        // Verify that all default entries are present
        for (Map.Entry<String, String> entry : expectedDefaults.entrySet()) {
            assertTrue("Result map should contain key: " + entry.getKey(),
                    userProperties.containsKey(entry.getKey()));
        }

        // Verify that the pre‑existing entry was NOT overwritten
        assertEquals("Existing value should not be overwritten by defaults",
                customValue, userProperties.get(overriddenKey));

        // Verify that a key that was not present before now has the default value
        for (Map.Entry<String, String> entry : expectedDefaults.entrySet()) {
            if (!entry.getKey().equals(overriddenKey)) {
                assertEquals("Default value should be added for key: " + entry.getKey(),
                        entry.getValue(), userProperties.get(entry.getKey()));
            }
        }
    }
}
