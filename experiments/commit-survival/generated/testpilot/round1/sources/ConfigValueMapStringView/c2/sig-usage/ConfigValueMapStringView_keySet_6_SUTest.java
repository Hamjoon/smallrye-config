package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigValueMapStringView#keySet()}.
 */
public class ConfigValueMapStringView_keySet_6_SUTest {

    @Test
    public void testKeySet() {
        // ----- arrange -------------------------------------------------------
        // Create a backing map of ConfigValue objects
        Map<String, ConfigValue> backingMap = new HashMap<>();

        // Mock two ConfigValue instances
        ConfigValue cvA = Mockito.mock(ConfigValue.class);
        Mockito.when(cvA.getValue()).thenReturn("valueA");
        ConfigValue cvB = Mockito.mock(ConfigValue.class);
        Mockito.when(cvB.getValue()).thenReturn("valueB");

        // Populate the backing map
        backingMap.put("a", cvA);
        backingMap.put("b", cvB);

        // Create the view that presents the values as Strings
        ConfigValueMapStringView view = new ConfigValueMapStringView(backingMap);

        // ----- act -----------------------------------------------------------
        Set<String> keySet = view.keySet();

        // ----- assert --------------------------------------------------------
        // The key set must contain exactly the keys we put in the backing map
        assertThat(keySet, Matchers.containsInAnyOrder("a", "b"));
        assertEquals(2, keySet.size());

        // The key set should be a live view – changes to the backing map are reflected
        backingMap.remove("a");
        assertFalse(keySet.contains("a"));
        assertTrue(keySet.contains("b"));
        assertEquals(1, keySet.size());

        // Adding a new entry to the backing map must also be visible through the key set
        ConfigValue cvC = Mockito.mock(ConfigValue.class);
        Mockito.when(cvC.getValue()).thenReturn("valueC");
        backingMap.put("c", cvC);
        assertTrue(keySet.contains("c"));
        assertEquals(2, keySet.size());
    }
}
