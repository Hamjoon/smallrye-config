package io.smallrye.config;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigValueMapStringView#entrySet()}.
 */
public class ConfigValueMapStringView_entrySet_7_SBTest {

    @Test
    public void testEntrySet() {
        // ----- arrange -------------------------------------------------------
        // a deterministic delegate map (LinkedHashMap preserves insertion order)
        Map<String, String> delegate = new LinkedHashMap<>();
        delegate.put("alpha", "123");
        delegate.put("beta", null);

        // create a view that overrides the conversion to ConfigValue so we can
        // verify the mapping without depending on the real implementation
        ConfigValueMapStringView view = new ConfigValueMapStringView(delegate) {
            @Override
            protected ConfigValue toConfigValue(String key, String value) {
                ConfigValue mock = Mockito.mock(ConfigValue.class);
                Mockito.when(mock.getName()).thenReturn(key);
                Mockito.when(mock.getValue()).thenReturn(value);
                return mock;
            }
        };

        // ----- act -----------------------------------------------------------
        Set<Map.Entry<String, ConfigValue>> entrySet1 = view.entrySet();

        // ----- assert --------------------------------------------------------
        assertNotNull("entrySet should not be null", entrySet1);
        assertEquals("entrySet size must match delegate size", delegate.size(), entrySet1.size());

        // verify each entry is correctly converted
        for (Map.Entry<String, ConfigValue> entry : entrySet1) {
            String key = entry.getKey();
            ConfigValue cv = entry.getValue();

            if ("alpha".equals(key)) {
                assertNotNull("ConfigValue for key 'alpha' must not be null", cv);
                assertEquals("ConfigValue#getName must return the key", "alpha", cv.getName());
                assertEquals("ConfigValue#getValue must return the original string value", "123", cv.getValue());
            } else if ("beta".equals(key)) {
                // a null string value should be represented as a null ConfigValue
                assertNull("ConfigValue for key 'beta' must be null because the underlying value is null", cv);
            } else {
                fail("Unexpected key in entrySet: " + key);
            }
        }

        // entrySet should be cached – subsequent calls return the same instance
        Set<Map.Entry<String, ConfigValue>> entrySet2 = view.entrySet();
        assertSame("entrySet should be cached and return the same instance", entrySet1, entrySet2);
    }
}
