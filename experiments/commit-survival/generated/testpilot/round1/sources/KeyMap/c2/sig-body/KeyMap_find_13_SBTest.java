package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class KeyMap_find_13_SBTest {

    @Test
    public void testFind() {
        // A concrete subclass that overrides the two‑argument find method.
        // The overridden method will be used by the one‑argument find(NameIterator)
        // implementation we are testing.
        class TestKeyMap extends KeyMap<String> {
            @Override
            KeyMap<String> find(NameIterator ni, StringBuilder sb) {
                // The one‑argument find should create a brand‑new StringBuilder,
                // therefore it must be empty when we receive it.
                assertEquals("StringBuilder passed to the two‑arg find must be empty",
                             0, sb.length());

                // Mutate the builder to prove that the same instance is used
                // inside the call (not that it matters for the test, just a sanity check).
                sb.append("used");

                // Return a distinct object so the test can verify the delegation.
                return this;
            }
        }

        // Create the test map and a mock NameIterator (its behaviour is irrelevant for this test).
        TestKeyMap map = new TestKeyMap();
        NameIterator mockNi = Mockito.mock(NameIterator.class);

        // Invoke the method under test.
        KeyMap<String> result = map.find(mockNi);

        // The result must be the same instance that the overridden two‑arg method returned.
        assertSame("find(NameIterator) should delegate to find(NameIterator, StringBuilder) and return its result",
                   map, result);
    }
}
