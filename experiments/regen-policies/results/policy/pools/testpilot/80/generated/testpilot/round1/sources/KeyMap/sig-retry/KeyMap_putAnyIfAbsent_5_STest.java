package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

public class KeyMap_putAnyIfAbsent_5_STest {

    @Test
    public void testPutAnyIfAbsent() {
        // Arrange: create a target map with some entries
        KeyMap<Integer> target = new KeyMap<>();
        target.putAll(Map.of(
                "a", 1,
                "b", 2
        ));

        // Arrange: create a source map (any) with overlapping and new keys
        KeyMap<Integer> any = new KeyMap<>();
        any.putAll(Map.of(
                "b", 20, // same key as target but different value
                "c", 3   // new key
        ));

        // Act: invoke putAnyIfAbsent
        KeyMap<Integer> returned = target.putAnyIfAbsent(any);

        // Assert: the method returns the same instance that was passed in
        assertSame("Returned map should be the same instance as the argument", any, returned);

        // Assert: existing keys in target remain unchanged
        assertEquals("Value for key 'a' should remain unchanged", Integer.valueOf(1), target.get("a"));
        assertEquals("Value for key 'b' should remain unchanged (original value kept)", Integer.valueOf(2), target.get("b"));

        // Assert: new key from any is added to target
        assertEquals("New key 'c' should be added with its value", Integer.valueOf(3), target.get("c"));

        // Assert: the source map (any) is not modified by the operation
        assertEquals("Source map should still contain its original value for 'b'", Integer.valueOf(20), any.get("b"));
        assertEquals("Source map should still contain its original value for 'c'", Integer.valueOf(3), any.get("c"));
        assertEquals("Source map should have exactly two entries", 2, any.size());
    }
}
