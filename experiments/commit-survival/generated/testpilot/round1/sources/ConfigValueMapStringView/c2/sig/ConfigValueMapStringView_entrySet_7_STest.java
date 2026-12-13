package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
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
 */
public class ConfigValueMapStringView_entrySet_7_STest {

    @Test
    public void testEntrySet() {
        // Arrange: create a backing map with two mock ConfigValue instances
        ConfigValue cv1 = Mockito.mock(ConfigValue.class);
        ConfigValue cv2 = Mockito.mock(ConfigValue.class);

        Map<String, ConfigValue> backing = new HashMap<>();
        backing.put("firstKey", cv1);
        backing.put("secondKey", cv2);

        // Act: create the view and obtain its entry set
        ConfigValueMapStringView view = new ConfigValueMapStringView(backing);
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

        // Verify that the values correspond to the original ConfigValue instances
        Set<ConfigValue> values = entrySet.stream()
                                          .map(Map.Entry::getValue)
                                          .collect(Collectors.toSet());
        assertThat("entrySet must contain exactly the expected ConfigValue instances",
                values, Matchers.containsInAnyOrder(cv1, cv2));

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
