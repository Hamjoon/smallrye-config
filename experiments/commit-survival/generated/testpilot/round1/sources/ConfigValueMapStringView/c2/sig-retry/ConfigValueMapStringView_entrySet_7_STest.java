package io.smallrye.config;

import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigValueMapStringView#entrySet()}.
 *
 * The {@code ConfigValueMapStringView} constructor in the current SmallRye Config version
 * expects three arguments: the backing {@code Map<String,String>}, a prefix (which can be
 * empty) and the depth of the view (normally {@code 0} for the top‑level view).  The test
 * therefore creates a simple {@code Map<String,String>} and passes the required arguments.
 *
 * The view lazily creates {@link ConfigValue} instances for each entry, so the test checks
 * that the keys are present and that the values are proper {@code ConfigValue} objects
 * whose underlying string values match the original map.
 */
public class ConfigValueMapStringView_entrySet_7_STest {

    @Test
    public void testEntrySet() {
        // Arrange: create a backing map with two simple string values
        Map<String, String> backing = new HashMap<>();
        backing.put("firstKey", "value1");
        backing.put("secondKey", "value2");

        // Act: create the view (prefix = "", depth = 0) and obtain its entry set
        ConfigValueMapStringView view = new ConfigValueMapStringView(backing, "", 0);
        Set<Map.Entry<String, ConfigValue>> entrySet = view.entrySet();

        // Assert: the entry set reflects the backing map
        assertNotNull("entrySet should not be null", entrySet);
        assertEquals("entrySet size must match backing map size", backing.size(), entrySet.size());

        // Verify that all expected keys are present
        Set<String> keys = entrySet.stream()
                                   .map(Map.Entry::getKey)
                                   .collect(Collectors.toSet());
        assertThat("entrySet must contain exactly the expected keys",
                keys, Matchers.containsInAnyOrder("firstKey", "secondKey"));

        // Verify that the values are ConfigValue instances with the correct underlying values
        Map<String, String> expected = new HashMap<>(backing);
        for (Map.Entry<String, ConfigValue> e : entrySet) {
            assertNotNull("ConfigValue must not be null for key " + e.getKey(), e.getValue());
            assertEquals("Underlying value for key " + e.getKey() + " must match backing map",
                    expected.get(e.getKey()), e.getValue().getValue());
        }

        // Ensure that the entries are live – removing an entry from the set updates the backing map
        // (if the view is mutable; otherwise an UnsupportedOperationException is expected)
        try {
            entrySet.removeIf(e -> "firstKey".equals(e.getKey()));
            assertFalse("Backing map should no longer contain 'firstKey' after removal via entrySet",
                    backing.containsKey("firstKey"));
            assertEquals("Backing map size should be reduced by one after removal",
                    1, backing.size());
        } catch (UnsupportedOperationException ignored) {
            // If the view is immutable, the exception is acceptable – the test still validates read‑only behavior above.
        }
    }
}
