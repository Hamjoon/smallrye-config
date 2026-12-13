package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link KeyMap#find(NameIterator)}.
 */
public class KeyMap_find_13_SBTest {

    @Test
    public void testFind() throws Exception {
        // -----------------------------------------------------------------
        // Build a simple hierarchy:
        // root
        //  └─ "foo" -> child (holds value "val")
        // -----------------------------------------------------------------
        KeyMap<String> root = new KeyMap<>();

        // child map that will hold the value
        KeyMap<String> child = new KeyMap<>();

        // ---- set the private 'value' field of the child to "val" ----
        Field valueField = KeyMap.class.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(child, "val");

        // ---- insert the child into the root's private 'children' map ----
        Field childrenField = KeyMap.class.getDeclaredField("children");
        childrenField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, KeyMap<String>> children = (Map<String, KeyMap<String>>) childrenField.get(root);
        children.put("foo", child);

        // -----------------------------------------------------------------
        // 1) Positive case – the iterator points to an existing key ("foo")
        // -----------------------------------------------------------------
        NameIterator fooIter = Mockito.mock(NameIterator.class);
        // hasNext() will be true for the first call, then false
        Mockito.when(fooIter.hasNext()).thenReturn(true, false);
        // next() advances the iterator – it returns void, so we just let it do nothing
        Mockito.doNothing().when(fooIter).next();
        // getName() (or name()) returns the current segment; we stub it to "foo"
        Mockito.when(fooIter.getName()).thenReturn("foo");

        KeyMap<String> found = root.find(fooIter);
        assertNotNull("find should return a non‑null map for an existing key", found);
        assertEquals("The value stored in the found map must match the inserted value",
                "val", valueField.get(found));

        // -----------------------------------------------------------------
        // 2) Negative case – the iterator points to a non‑existing key ("bar")
        // -----------------------------------------------------------------
        NameIterator barIter = Mockito.mock(NameIterator.class);
        Mockito.when(barIter.hasNext()).thenReturn(true, false);
        Mockito.doNothing().when(barIter).next();
        Mockito.when(barIter.getName()).thenReturn("bar");

        KeyMap<String> notFound = root.find(barIter);
        assertNull("find should return null for a non‑existing key", notFound);
    }
}
