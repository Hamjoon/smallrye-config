package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigValueMapStringView#entrySet()}.
 *
 * The original test attempted to construct {@code ConfigValueMapStringView} with a
 * {@code Map<String, ConfigValue>}, but the actual constructor expects a
 * {@code Map<String, String>} together with a prefix and an ordinal.
 *
 * This fixed version creates a backing {@code Map<String, String>}, supplies an
 * empty prefix and a dummy ordinal (0), and then validates the behaviour of
 * {@code entrySet()} – size, key/value correspondence and immutability of the
 * returned entries.
 */
public class ConfigValueMapStringView_entrySet_7_STest {

    @Test
    public void testEntrySet() {
        // ----- arrange -------------------------------------------------------
        // create a backing map of raw string values
        Map<String, String> backingMap = new HashMap<>();
        backingMap.put("first", "value-1");
        backingMap.put("second", "value-2");

        // the view expects a prefix (empty) and an ordinal (any int, e.g. 0)
        ConfigValueMapStringView view = new ConfigValueMapStringView(backingMap, "", 0);

        // ----- act -----------------------------------------------------------
        Set<Map.Entry<String, ConfigValue>> entrySet = view.entrySet();

        // ----- assert --------------------------------------------------------
        // the entry set must contain exactly the two entries we put in
        assertEquals("entrySet size must match backing map size",
                backingMap.size(), entrySet.size());

        // verify each entry maps the key to a ConfigValue whose underlying value
        // equals the original string value
        for (Map.Entry<String, ConfigValue> e : entrySet) {
            String key = e.getKey();
            ConfigValue cv = e.getValue();

            assertTrue("entry key must be present in backing map", backingMap.containsKey(key));
            assertEquals("ConfigValue#getValue() must return the original string value",
                    backingMap.get(key), cv.getValue());

            // the ConfigValue should report the same name as the map key (prefix is empty)
            assertEquals("ConfigValue#getName() must be the map key", key, cv.getName());

            // ordinal should be the one we passed to the view
            assertEquals("ConfigValue#getOrdinal() must be the view's ordinal", 0, cv.getOrdinal());
        }

        // ----- mutability check ------------------------------------------------
        // The view is expected to be immutable – attempting to modify an entry
        // should throw UnsupportedOperationException.
        Map.Entry<String, ConfigValue> anyEntry = entrySet.iterator().next();
        ConfigValue newCv = Mockito.mock(ConfigValue.class);
        try {
            anyEntry.setValue(newCv);
            fail("Expected UnsupportedOperationException when calling setValue on an entry");
        } catch (UnsupportedOperationException expected) {
            // expected path – the entry set is immutable
        }
    }
}
