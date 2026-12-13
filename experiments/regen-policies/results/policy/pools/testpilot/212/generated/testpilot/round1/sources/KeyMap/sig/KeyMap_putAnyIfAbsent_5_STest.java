package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class KeyMap_putAnyIfAbsent_5_STest {

    @Test
    public void testPutAnyIfAbsent() {
        // Prepare the target map with two entries
        KeyMap<String> target = new KeyMap<>();
        target.put("a", "1");
        target.put("b", "2");

        // Prepare the source map with one overlapping key ("b") and one new key ("c")
        KeyMap<String> source = new KeyMap<>();
        source.put("b", "22"); // overlapping key – should NOT overwrite target's value
        source.put("c", "3");  // new key – should be added to target

        // Invoke the method under test
        KeyMap<String> returned = target.putAnyIfAbsent(source);

        // 1. The returned map must be the same instance that was passed in
        assertSame("putAnyIfAbsent should return the supplied map", source, returned);

        // 2. Existing entries in the target must remain unchanged
        assertEquals("Existing value for key 'a' should stay unchanged", "1", target.get("a"));
        assertEquals("Existing value for key 'b' should stay unchanged", "2", target.get("b"));

        // 3. New entries from the source must be added to the target
        assertEquals("New key from source should be added", "3", target.get("c"));

        // 4. The size of the target map should reflect only the unique keys
        assertThat("Target map should contain exactly three entries", target.size(), is(3));

        // 5. The source map must remain unchanged after the operation
        assertEquals("Source map should retain its original value for 'b'", "22", source.get("b"));
        assertEquals("Source map should retain its original value for 'c'", "3", source.get("c"));
        assertThat("Source map size should remain two", source.size(), is(2));
    }
}
