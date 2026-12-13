package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyMap#find(Iterator)}.
 */
public class KeyMap_find_15_SBTest {

    @Test
    public void testFind() throws Exception {
        // --------------------------------------------------------------------
        // 1. Empty iterator – should return the same instance.
        // --------------------------------------------------------------------
        KeyMap<Object> root = new KeyMap<>();
        assertSame("find with empty iterator must return the original map",
                root, root.find(Collections.emptyIterator()));

        // --------------------------------------------------------------------
        // 2. Iterator whose first segment is an empty string – must return null.
        // --------------------------------------------------------------------
        Iterator<String> emptySegment = Arrays.asList("").iterator();
        assertNull("find with an empty segment must return null", root.find(emptySegment));

        // --------------------------------------------------------------------
        // 3. Wild‑card segment (“*”) – should return the private `any` child.
        // --------------------------------------------------------------------
        KeyMap<Object> anyChild = new KeyMap<>();
        // set the private field `any` via reflection
        Field anyField = KeyMap.class.getDeclaredField("any");
        anyField.setAccessible(true);
        anyField.set(root, anyChild);

        Iterator<String> wildcard = Arrays.asList("*").iterator();
        assertSame("find with wildcard must return the `any` child",
                anyChild, root.find(wildcard));

        // --------------------------------------------------------------------
        // 4. Normal segment – should delegate to getOrDefault and continue recursion.
        // --------------------------------------------------------------------
        KeyMap<Object> fooChild = new KeyMap<>();
        KeyMap<Object> spyRoot = Mockito.spy(new KeyMap<>());

        // stub getOrDefault to return `fooChild` when the key is "foo"
        Mockito.doReturn(fooChild).when(spyRoot).getOrDefault(Mockito.eq("foo"), Mockito.any());

        // ensure the `any` field is null so the wildcard path is not taken
        Field anyFieldSpy = KeyMap.class.getDeclaredField("any");
        anyFieldSpy.setAccessible(true);
        anyFieldSpy.set(spyRoot, null);

        Iterator<String> fooIter = Arrays.asList("foo").iterator();
        assertSame("find with a normal segment must return the mapped child",
                fooChild, spyRoot.find(fooIter));
    }
}
