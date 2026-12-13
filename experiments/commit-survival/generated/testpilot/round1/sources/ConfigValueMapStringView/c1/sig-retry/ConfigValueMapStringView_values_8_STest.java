package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ConfigValueMapStringView#values()}.
 */
public class ConfigValueMapStringView_values_8_STest {

    @Test
    public void testValues() {
        // Backing map that the view will wrap (raw string values)
        Map<String, String> backing = new HashMap<>();
        backing.put("first", "value1");
        backing.put("second", "value2");

        // The view expects a map of String->String, a prefix (empty) and an ordinal (0)
        ConfigValueMapStringView view = new ConfigValueMapStringView(backing, "", 0);

        // Initial collection from values()
        Collection<ConfigValue> values = view.values();

        // Grab the ConfigValue objects that correspond to the keys we inserted
        ConfigValue cv1 = values.stream()
                .filter(v -> "first".equals(v.getName()))
                .findFirst()
                .orElse(null);
        ConfigValue cv2 = values.stream()
                .filter(v -> "second".equals(v.getName()))
                .findFirst()
                .orElse(null);

        // Verify that the collection contains exactly the two values we put in
        assertNotNull(cv1);
        assertNotNull(cv2);
        assertEquals("value1", cv1.getValue());
        assertEquals("value2", cv2.getValue());
        assertThat(values, Matchers.containsInAnyOrder(cv1, cv2));
        assertEquals(2, values.size());

        // Modify the backing map after the view has been created
        backing.put("third", "value3");

        // The collection view should reflect the change
        ConfigValue cv3 = values.stream()
                .filter(v -> "third".equals(v.getName()))
                .findFirst()
                .orElse(null);
        assertNotNull(cv3);
        assertEquals("value3", cv3.getValue());
        assertThat(values, Matchers.containsInAnyOrder(cv1, cv2, cv3));
        assertEquals(3, values.size());

        // Remove an entry via the collection view and ensure the backing map updates
        boolean removed = values.remove(cv2);
        assertTrue("Expected cv2 to be removed via the collection view", removed);
        assertFalse(backing.containsKey("second"));
        assertEquals(2, values.size());
        assertThat(values, Matchers.containsInAnyOrder(cv1, cv3));
    }
}
