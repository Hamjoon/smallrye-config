package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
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
 */
public class ConfigValueMapStringView_entrySet_7_STest {

    @Test
    public void testEntrySet() {
        // ----- arrange -------------------------------------------------------
        // create two mock ConfigValue instances
        ConfigValue cv1 = Mockito.mock(ConfigValue.class);
        ConfigValue cv2 = Mockito.mock(ConfigValue.class);

        // populate a backing map with the mocks
        Map<String, ConfigValue> backingMap = new HashMap<>();
        backingMap.put("first", cv1);
        backingMap.put("second", cv2);

        // create the view that we are going to test
        ConfigValueMapStringView view = new ConfigValueMapStringView(backingMap);

        // ----- act -----------------------------------------------------------
        Set<Map.Entry<String, ConfigValue>> entrySet = view.entrySet();

        // ----- assert --------------------------------------------------------
        // the entry set must contain exactly the two entries we put in
        assertEquals("entrySet size must match backing map size", backingMap.size(), entrySet.size());

        // convert the entry set back into a map for easy comparison
        Map<String, ConfigValue> fromEntrySet = new HashMap<>();
        for (Map.Entry<String, ConfigValue> e : entrySet) {
            fromEntrySet.put(e.getKey(), e.getValue());
        }

        // the map built from the entry set must be equal to the original backing map
        assertEquals("entrySet must reflect the backing map contents", backingMap, fromEntrySet);

        // additionally, verify that the entries themselves are the same objects
        for (Map.Entry<String, ConfigValue> e : entrySet) {
            ConfigValue expected = backingMap.get(e.getKey());
            assertSame("ConfigValue instance for key '" + e.getKey() + "' must be the same as in the backing map",
                    expected, e.getValue());
        }

        // optional: ensure the entry set is backed – modifying an entry updates the backing map
        // (if the view supports mutable entries)
        Map.Entry<String, ConfigValue> firstEntry = entrySet.iterator().next();
        ConfigValue cv3 = Mockito.mock(ConfigValue.class);
        try {
            ConfigValue old = firstEntry.setValue(cv3);
            // if setValue succeeded, the backing map must reflect the change
            assertSame("setValue should return the previous value", backingMap.get(firstEntry.getKey()), old);
            assertSame("backing map must contain the new value after setValue",
                    cv3, backingMap.get(firstEntry.getKey()));
        } catch (UnsupportedOperationException ignored) {
            // the view may be immutable – in that case we simply acknowledge the contract
        }
    }
}
