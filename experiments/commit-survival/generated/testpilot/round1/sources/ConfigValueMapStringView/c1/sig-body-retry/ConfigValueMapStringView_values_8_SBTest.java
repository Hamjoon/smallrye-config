package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link ConfigValueMapStringView#values()}.
 */
public class ConfigValueMapStringView_values_8_SBTest {

    @Test
    public void testValues() {
        // Prepare a deterministic map with two distinct string values
        final Map<String, String> backingMap = new LinkedHashMap<>();
        backingMap.put("first", "value-1");
        backingMap.put("second", "value-2");

        // ConfigValueMapStringView is a final class with a constructor
        // (Map<String,String> rawMap, String prefix, int ordinal)
        // We use an empty prefix and a dummy ordinal (0) – they are irrelevant for this test.
        ConfigValueMapStringView view = new ConfigValueMapStringView(backingMap, "", 0);

        // First call – collection should be created and contain the two ConfigValue objects
        Collection<ConfigValue> valuesFirstCall = view.values();
        assertNotNull("values() must not return null", valuesFirstCall);
        assertEquals("Collection size must match map size", backingMap.size(), valuesFirstCall.size());

        // Verify that each ConfigValue holds the original string value
        for (ConfigValue cv : valuesFirstCall) {
            assertNotNull("ConfigValue must not be null", cv);
            String expected = backingMap.get(cv.getName());
            assertEquals("ConfigValue#getValue() must match the original string",
                    expected, cv.getValue());
        }

        // The collection must contain exactly the two ConfigValue instances (order not important)
        assertThat("Collection must contain exactly the map values",
                valuesFirstCall, Matchers.containsInAnyOrder(
                        view.get("first"),
                        view.get("second")
                ));

        // Second call – the same collection instance must be returned (cached)
        Collection<ConfigValue> valuesSecondCall = view.values();
        assertSame("Subsequent calls must return the same collection instance",
                valuesFirstCall, valuesSecondCall);
    }
}
