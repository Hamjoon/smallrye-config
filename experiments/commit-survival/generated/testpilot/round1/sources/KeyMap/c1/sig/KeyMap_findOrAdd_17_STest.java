package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_17_STest {

    @Test
    public void testFindOrAdd() {
        // Create a root KeyMap instance
        KeyMap<String> root = new KeyMap<>();

        // Add a nested key "foo.bar"
        KeyMap<String> fooBar = root.findOrAdd("foo.bar");
        assertNotNull("findOrAdd should never return null for a new path", fooBar);

        // Re‑request the same path – should return the exact same instance (idempotent)
        KeyMap<String> fooBarAgain = root.findOrAdd("foo.bar");
        assertSame("Repeated findOrAdd on the same path must return the same instance",
                fooBar, fooBarAgain);

        // Add a sibling path "foo.baz" – must be a different instance
        KeyMap<String> fooBaz = root.findOrAdd("foo.baz");
        assertNotNull(fooBaz);
        assertNotSame("Different leaf paths must yield different KeyMap instances", fooBar, fooBaz);

        // Verify that the intermediate node "foo" is shared
        KeyMap<String> foo = root.findOrAdd("foo");
        assertNotNull(foo);
        // The child obtained via the intermediate node must be the same as the one obtained directly
        KeyMap<String> barViaFoo = foo.findOrAdd("bar");
        assertSame("The child map obtained via the intermediate node must be the same as the direct lookup",
                fooBar, barViaFoo);

        // Also verify that the sibling can be reached via the same intermediate node
        KeyMap<String> bazViaFoo = foo.findOrAdd("baz");
        assertSame("Sibling child map must be reachable via the same intermediate node",
                fooBaz, bazViaFoo);
    }
}
