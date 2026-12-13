package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putAll_32_STest {

    @Test
    public void testPutAll() {
        // Prepare the target map with some initial entries.
        // The value type of KeyMap is another KeyMap (nested structure) as required by the API.
        KeyMap<KeyMap<String>> target = new KeyMap<>();

        // entry "a" -> {"val":"1"}
        KeyMap<String> aLeaf = new KeyMap<>();
        aLeaf.put("val", "1");
        target.put("a", aLeaf);

        // entry "b" -> {"val":"2"}
        KeyMap<String> bLeafOriginal = new KeyMap<>();
        bLeafOriginal.put("val", "2");
        target.put("b", bLeafOriginal);

        // Prepare the source map whose entries will be merged into the target.
        KeyMap<KeyMap<String>> source = new KeyMap<>();

        // overlapping key "b" – should overwrite target's value with a new leaf map.
        KeyMap<String> bLeafNew = new KeyMap<>();
        bLeafNew.put("val", "3");
        source.put("b", bLeafNew);

        // new key "c" – should be added to target.
        KeyMap<String> cLeaf = new KeyMap<>();
        cLeaf.put("val", "4");
        source.put("c", cLeaf);

        // Perform the operation under test.
        target.putAll(source);

        // Verify that all expected entries are present in the target map.
        assertEquals("Target map should contain three entries after putAll", 3, target.size());

        // "a" should remain unchanged.
        assertSame("Value for key 'a' should remain unchanged (same leaf instance)", aLeaf, target.get("a"));
        assertEquals("Leaf value for key 'a' should be '1'", "1", target.get("a").get("val"));

        // "b" should be overwritten by the source's leaf map.
        assertSame("Overlapping key 'b' should be overwritten by source leaf instance", bLeafNew, target.get("b"));
        assertEquals("Leaf value for overwritten key 'b' should be '3'", "3", target.get("b").get("val"));

        // "c" should be added.
        assertSame("New key 'c' should be added with its leaf instance", cLeaf, target.get("c"));
        assertEquals("Leaf value for new key 'c' should be '4'", "4", target.get("c").get("val"));

        // Verify that the source map has not been altered by the operation.
        assertSame("Source map should still contain its original leaf for 'b'", bLeafNew, source.get("b"));
        assertSame("Source map should still contain its original leaf for 'c'", cLeaf, source.get("c"));
        assertEquals("Source map size should remain unchanged", 2, source.size());

        // Verify that passing a null argument results in a NullPointerException.
        try {
            target.putAll(null);
            fail("putAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
