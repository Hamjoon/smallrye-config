package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class KeyMap_findOrAdd_19_STest {

    @Test
    public void testFindOrAdd() {
        // Create the root map that will hold the hierarchy
        KeyMap<String> root = new KeyMap<>();

        // The key we want to insert – a two‑level key "first.second"
        String fullKey = "first.second";

        // NameIterator is the SmallRye‑Config helper that walks over the parts of a key.
        // It has a public constructor that accepts the full key string.
        NameIterator ni = new NameIterator(fullKey);

        // StringBuilder is used by the implementation to accumulate the visited parts.
        StringBuilder sb = new StringBuilder();

        // Call the method under test. It must create the intermediate maps
        // and return the deepest map (the one that would hold a value for "second").
        KeyMap<String> deepest = root.findOrAdd(ni, sb);

        // -----------------------------------------------------------------
        // Verify the returned map is not null – a map for the last segment
        // must have been created.
        // -----------------------------------------------------------------
        assertNotNull("findOrAdd should return a non‑null map for the deepest segment", deepest);

        // -----------------------------------------------------------------
        // Verify the hierarchy has been built correctly:
        //   root -> "first" -> "second"
        // -----------------------------------------------------------------
        KeyMap<String> firstLevel = root.get("first");
        assertNotNull("Root map should contain a sub‑map for the first segment", firstLevel);
        assertSame("The map returned by findOrAdd must be the same as the sub‑map for the last segment",
                deepest, firstLevel.get("second"));

        // -----------------------------------------------------------------
        // Verify that the StringBuilder now contains the full key that was
        // traversed. The implementation appends each visited segment separated
        // by a dot, so we expect exactly the original key.
        // -----------------------------------------------------------------
        assertThat("StringBuilder should contain the full key after traversal",
                sb.toString(), is(fullKey));
    }
}
