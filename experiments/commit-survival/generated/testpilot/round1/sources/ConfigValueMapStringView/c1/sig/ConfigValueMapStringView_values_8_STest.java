package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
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
        // Create mock ConfigValue instances
        ConfigValue cv1 = Mockito.mock(ConfigValue.class);
        ConfigValue cv2 = Mockito.mock(ConfigValue.class);
        ConfigValue cv3 = Mockito.mock(ConfigValue.class);

        // Backing map that the view will wrap
        Map<String, ConfigValue> backing = new HashMap<>();
        backing.put("first", cv1);
        backing.put("second", cv2);

        // Create the view
        ConfigValueMapStringView view = new ConfigValueMapStringView(backing);

        // Initial collection from values()
        Collection<ConfigValue> values = view.values();

        // Verify that the collection contains exactly the two values we put in
        assertThat(values, Matchers.containsInAnyOrder(cv1, cv2));
        assertEquals(2, values.size());

        // Modify the backing map after the view has been created
        backing.put("third", cv3);

        // The collection view should reflect the change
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
