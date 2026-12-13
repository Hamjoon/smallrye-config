package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link KeyMap#getAny()}.
 *
 * The original test failed because {@code KeyMap} is a generic type whose {@code put}
 * method expects a value of type {@code KeyMap<V>}, not a plain {@code V}.  To keep the
 * test simple and focused on the behaviour of {@code getAny()}, we use the raw type
 * of {@code KeyMap}.  This bypasses the generic type checking while still exercising
 * the runtime semantics of the class.
 */
public class KeyMap_getAny_2_STest {

    @Test
    public void testGetAny() {
        // When the map is empty, getAny() should return null
        KeyMap emptyMap = new KeyMap();               // raw type to avoid generic constraints
        assertNull("getAny() on an empty KeyMap must return null", emptyMap.getAny());

        // When the map contains entries, getAny() should return one of the stored values
        KeyMap map = new KeyMap();                    // raw type again
        map.put("first", "value1");
        map.put("second", "value2");
        map.put("third", "value3");

        // getAny() returns an Object; we cast to String for the assertion
        String anyValue = (String) map.getAny();

        assertThat("getAny() should return one of the inserted values",
                anyValue,
                Matchers.isOneOf("value1", "value2", "value3"));
    }
}
