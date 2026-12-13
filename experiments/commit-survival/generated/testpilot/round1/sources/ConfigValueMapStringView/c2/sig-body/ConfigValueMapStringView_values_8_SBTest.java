package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code values()} method of {@link ConfigValueMapStringView}.
 */
public class ConfigValueMapStringView_values_8_SBTest {

    @Test
    public void testValues() {
        // ----- arrange -------------------------------------------------------
        // create two mock ConfigValue instances
        ConfigValue v1 = Mockito.mock(ConfigValue.class);
        ConfigValue v2 = Mockito.mock(ConfigValue.class);

        // back the view with a LinkedHashMap to have a predictable iteration order
        Map<String, ConfigValue> backing = new LinkedHashMap<>();
        backing.put("first", v1);
        backing.put("second", v2);

        // concrete subclass that delegates entrySet() to the backing map
        ConfigValueMapStringView view = new ConfigValueMapStringView() {
            @Override
            public Set<Entry<String, ConfigValue>> entrySet() {
                return backing.entrySet();
            }
        };

        // ----- act -----------------------------------------------------------
        Collection<ConfigValue> values = view.values();

        // ----- assert --------------------------------------------------------
        // the collection must contain exactly the two values (order is preserved)
        assertThat(values, contains(v1, v2));

        // size must be equal to the number of entries in the backing map
        assertEquals(2, values.size());

        // iterator must return the values in the same order as the map
        Iterator<ConfigValue> it = values.iterator();
        assertSame(v1, it.next());
        assertSame(v2, it.next());
        assertFalse(it.hasNext());

        // subsequent calls to values() must return the same cached collection instance
        assertSame(values, view.values());

        // modifying the backing map after the collection has been created should be reflected
        // in the collection's size (the collection delegates to entrySet() each time size() is called)
        ConfigValue v3 = Mockito.mock(ConfigValue.class);
        backing.put("third", v3);
        assertEquals(3, view.values().size());
        assertThat(view.values(), contains(v1, v2, v3));
    }
}
