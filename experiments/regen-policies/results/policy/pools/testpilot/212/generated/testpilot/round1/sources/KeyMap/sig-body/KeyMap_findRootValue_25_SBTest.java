package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link KeyMap#findRootValue(NameIterator)}.
 */
public class KeyMap_findRootValue_25_SBTest {

    @Test
    public void testFindRootValue() {
        // --------------------------------------------------------------------
        // Scenario 1 – the internal {@code find} method returns a non‑null
        // KeyMap whose {@code getRootValue()} returns a known value.
        // --------------------------------------------------------------------
        KeyMap<String> mapReturningRoot = new KeyMap<String>() {
            @Override
            public String getRootValue() {
                return "expectedRoot";
            }

            // The real implementation of {@code find} is not relevant for this
            // test – we simply return {@code this} to simulate a successful
            // lookup.
            @Override
            protected KeyMap<String> find(NameIterator ni, StringBuilder sb) {
                return this;
            }
        };

        // A dummy NameIterator – the overridden {@code find} does not use it.
        NameIterator dummyIterator = Mockito.mock(NameIterator.class);

        assertEquals("expectedRoot", mapReturningRoot.findRootValue(dummyIterator));

        // --------------------------------------------------------------------
        // Scenario 2 – the internal {@code find} method returns {@code null},
        // which should cause {@code findRootValue} to return {@code null}.
        // --------------------------------------------------------------------
        KeyMap<String> mapReturningNull = new KeyMap<String>() {
            @Override
            public String getRootValue() {
                // This should never be called.
                return "shouldNotBeReturned";
            }

            @Override
            protected KeyMap<String> find(NameIterator ni, StringBuilder sb) {
                return null;
            }
        };

        assertNull(mapReturningNull.findRootValue(dummyIterator));
    }
}
