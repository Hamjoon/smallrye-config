package io.smallrye.config;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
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
 *
 * The original test tried to subclass {@code ConfigValueMapStringView}, but the class is
 * {@code final} and its constructor requires three arguments.  This fixed version creates a
 * real instance using the public constructor and then injects a custom backing map via reflection.
 * The injected map is a {@link LinkedHashMap} so that iteration order is predictable.
 */
public class ConfigValueMapStringView_values_8_SBTest {

    @Test
    public void testValues() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create two mock ConfigValue instances
        ConfigValue v1 = Mockito.mock(ConfigValue.class);
        ConfigValue v2 = Mockito.mock(ConfigValue.class);

        // back the view with a LinkedHashMap to have a predictable iteration order
        Map<String, ConfigValue> backing = new LinkedHashMap<>();
        backing.put("first", v1);
        backing.put("second", v2);

        // create a view instance – the constructor arguments are not relevant for this test
        ConfigValueMapStringView view = new ConfigValueMapStringView(
                /* raw map */ new LinkedHashMap<String, String>(),
                /* prefix */ "",
                /* ordinal */ 0);

        // inject our custom backing map into the private field that stores the entries
        // (the field name in the current SmallRye Config implementation is "map")
        Field mapField = ConfigValueMapStringView.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(view, backing);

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
