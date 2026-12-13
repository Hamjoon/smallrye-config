package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigValueMapStringView#values()}.
 */
public class ConfigValueMapStringView_values_8_SBTest {

    @Test
    public void testValues() {
        // Prepare a deterministic map with two distinct ConfigValue mocks
        final Map<String, ConfigValue> backingMap = new LinkedHashMap<>();
        ConfigValue value1 = Mockito.mock(ConfigValue.class);
        ConfigValue value2 = Mockito.mock(ConfigValue.class);
        backingMap.put("first", value1);
        backingMap.put("second", value2);

        // Create a concrete instance of the abstract view that delegates to the backing map
        ConfigValueMapStringView view = new ConfigValueMapStringView() {
            @Override
            public Set<Entry<String, ConfigValue>> entrySet() {
                return backingMap.entrySet();
            }
        };

        // First call – collection should be created and contain the two values
        Collection<ConfigValue> valuesFirstCall = view.values();
        assertNotNull("values() must not return null", valuesFirstCall);
        assertEquals("Collection size must match map size", backingMap.size(), valuesFirstCall.size());
        assertThat("Collection must contain exactly the map values",
                valuesFirstCall, Matchers.containsInAnyOrder(backingMap.values().toArray()));

        // Second call – the same collection instance must be returned (cached)
        Collection<ConfigValue> valuesSecondCall = view.values();
        assertSame("Subsequent calls must return the same collection instance",
                valuesFirstCall, valuesSecondCall);
    }
}
