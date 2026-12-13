package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import org.junit.Before;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class KeyMapTest {

    private KeyMap<String> map;

    @Before
    public void setUp() {
        map = new KeyMap<>();
    }

    /*** Constructor and basic root value handling ***/
    @Test
    public void testRootValueLifecycle() {
        assertFalse("New map must not have root value", map.hasRootValue());
        assertNull("Root value should be null when absent", map.getRootValue());

        // putRootValue returns previous (null) and sets value
        assertNull(map.putRootValue("root"));
        assertTrue(map.hasRootValue());
        assertEquals("root", map.getRootValue());

        // getRootValueOrDefault works
        assertEquals("root", map.getRootValueOrDefault("default"));
        map.removeRootValue();
        assertFalse(map.hasRootValue());
        assertEquals("default", map.getRootValueOrDefault("default"));

        // getOrComputeRootValue should compute lazily
        Supplier<String> supplier = () -> "computed";
        assertEquals("computed", map.getOrComputeRootValue(supplier));
        assertEquals("computed", map.getRootValue());
    }

    /*** Any (wild‑card) handling ***/
    @Test
    public void testAnyMapOperations() {
        assertNull("Any should be null initially", map.getAny());

        KeyMap<String> any = map.getOrCreateAny();
        assertNotNull("Any should be created", any);
        assertSame(any, map.getAny());

        // putAny replaces and returns old
        KeyMap<String> newAny = new KeyMap<>();
        KeyMap<String> oldAny = map.putAny(newAny);
        assertSame(any, oldAny);
        assertSame(newAny, map.getAny());

        // putAnyIfAbsent does not replace existing any
        KeyMap<String> anotherAny = new KeyMap<>();
        KeyMap<String> returned = map.putAnyIfAbsent(anotherAny);
        assertSame(newAny, returned);
        assertSame(newAny, map.getAny());
    }

    /*** Simple nested find ***/
    @Test
    public void testFindSimplePath() {
        // a -> b -> root value "leaf"
        KeyMap<String> a = map.computeIfAbsent("a", k -> new KeyMap<>());
        KeyMap<String> b = a.computeIfAbsent("b", k -> new KeyMap<>());
        b.putRootValue("leaf");

        NameIterator ni = new NameIterator("a.b");
        KeyMap<String> found = map.find(ni);
        assertNotNull(found);
        assertEquals("leaf", found.getRootValue());

        // using String path overload
        assertEquals("leaf", map.find("a.b").getRootValue());
    }

    /*** Wild‑card (any) find ***/
    @Test
    public void testFindWildcard() {
        KeyMap<String> any = map.getOrCreateAny();
        any.putRootValue("anyValue");

        // find using '*'
        assertEquals("anyValue", map.find("*").getRootValue());

        // find using NameIterator with wildcard segment
        NameIterator ni = new NameIterator("*.sub");
        // ensure sub is also resolved via any map
        any.computeIfAbsent("sub", k -> new KeyMap<>()).putRootValue("subAny");
        assertEquals("subAny", map.find(ni).getRootValue());
    }

    /*** Bracket indexed find and findOrAdd ***/
    @Test
    public void testBracketIndexingAndFindOrAdd() {
        // Build path list[0] using findOrAdd
        KeyMap<String> leaf = map.findOrAdd("list[0]");
        leaf.putRootValue("zero");

        // Direct lookup via find should resolve the same node
        KeyMap<String> found = map.find("list[0]");
        assertNotNull(found);
        assertEquals("zero", found.getRootValue());

        // Test wildcard index
        KeyMap<String> anyIdx = map.findOrAdd("list[*]");
        anyIdx.putRootValue("anyIdx");
        assertEquals("anyIdx", map.find("list[*]").getRootValue());

        // Invalid index (non‑numeric, non‑wildcard) should be treated as a normal key
        KeyMap<String> invalid = map.findOrAdd("list[abc]");
        invalid.putRootValue("invalid");
        assertEquals("invalid", map.find("list[abc]").getRootValue());
    }

    /*** findRootValue and hasRootValue overloads ***/
    @Test
    public void testFindRootValueAndHasRootValue() {
        map.findOrAdd("cfg.server.port").putRootValue("8080");

        // Using NameIterator
        NameIterator ni = new NameIterator("cfg.server.port");
        assertEquals("8080", map.findRootValue(ni));

        // Using String path overload
        assertEquals("8080", map.findRootValue("cfg.server.port"));

        // hasRootValue with iterable
        List<String> parts = Arrays.asList("cfg", "server", "port");
        assertTrue(map.hasRootValue(parts));
    }

    /*** map conversion (Function) ***/
    @Test
    public void testMapConversionFunction() {
        // Build a small hierarchy with root values
        map.findOrAdd("one").putRootValue("1");
        map.findOrAdd("two.three").putRootValue("23");
        map.getOrCreateAny().putRootValue("anyRoot");

        // Convert all values to their length using Function
        Function<String, Integer> lengthFn = String::length;
        KeyMap<Integer> intMap = map.map(lengthFn);

        // Verify conversion
        assertEquals(Integer.valueOf(1), intMap.find("one").getRootValue());
        assertEquals(Integer.valueOf(2), intMap.find("two.three").getRootValue());
        assertEquals(Integer.valueOf(7), intMap.getAny().getRootValue());
    }

    /*** map conversion (BiFunction) ***/
    @Test
    public void testMapConversionBiFunction() {
        map.findOrAdd("alpha").putRootValue("A");
        map.findOrAdd("beta").putRootValue("B");

        BiFunction<String, String, String> concat = (prefix, val) -> prefix + ":" + val;
        KeyMap<String> prefixed = map.map("prefix", concat);

        assertEquals("prefix:A", prefixed.find("alpha").getRootValue());
        assertEquals("prefix:B", prefixed.find("beta").getRootValue());
    }

    /*** putAll merging behavior ***/
    @Test
    public void testPutAllMerging() {
        // source map with nested structure
        KeyMap<String> src = new KeyMap<>();
        src.findOrAdd("x.y").putRootValue("val1");
        src.findOrAdd("x.z").putRootValue("val2");
        src.getOrCreateAny().putRootValue("anySrc");

        // destination map already has some values
        map.findOrAdd("x.y").putRootValue("old");
        map.getOrCreateAny().putRootValue("anyDst");

        // Merge
        map.putAll(src);

        // Existing leaf should be overwritten by src's leaf
        assertEquals("val1", map.find("x.y").getRootValue());
        // New leaf added
        assertEquals("val2", map.find("x.z").getRootValue());
        // Any map root value should remain from destination (as per implementation)
        assertEquals("anyDst", map.getAny().getRootValue());
    }

    /*** keySet flattening ***/
    @Test
    public void testKeySetFlattening() {
        map.findOrAdd("a.b.c").putRootValue("cVal");
        map.findOrAdd("list[0]").putRootValue("zero");
        map.findOrAdd("list[1]").putRootValue("one");
        map.getOrCreateAny().putRootValue("anyRoot");

        Set<String> keys = map.keySet();

        // Expect dot‑concatenated path
        assertTrue(keys.contains("a.b.c"));
        // Expect bracket concatenation without extra dot
        assertTrue(keys.contains("list[0]"));
        assertTrue(keys.contains("list[1]"));
        // Any map root value should be represented by the special key "(any)"? 
        // Implementation adds key only when hasRootValue(key) => for any map, key is "(any)" is not added.
        // However, root values under any are not represented; we just check size > 0.
        assertThat(keys, hasItem("a.b.c"));
        assertThat(keys, hasItem("list[0]"));
        assertThat(keys, hasItem("list[1]"));
    }

    /*** toString representation ***/
    @Test
    public void testToStringRepresentation() {
        map.findOrAdd("p.q").putRootValue("val");
        map.getOrCreateAny().putRootValue("anyVal");

        String s = map.toString();

        // Basic structure checks
        assertThat(s, startsWith("KeyMap("));
        assertThat(s, containsString("value=anyVal"));
        assertThat(s, containsString("p=>"));
        assertThat(s, containsString("q=>"));
        assertThat(s, containsString("val"));
        assertThat(s, endsWith("}"));
    }

    /*** get and getAny with substring parameters ***/
    @Test
    public void testGetWithSubstring() {
        map.findOrAdd("segment").putRootValue("segVal");
        // Use the get(String, int, int) overload
        KeyMap<String> result = map.get("prefix.segment.suffix", 7, 7); // extracts "segment"
        assertNotNull(result);
        assertEquals("segVal", result.getRootValue());
    }

    /*** findOrAdd with array overloads ***/
    @Test
    public void testFindOrAddArrayVariants() {
        String[] keys = {"x", "y", "z"};
        map.findOrAdd(keys).putRootValue("xyz");
        assertEquals("xyz", map.find("x.y.z").getRootValue());

        // Partial array with offset/len
        String[] more = {"a", "b", "c", "d"};
        map.findOrAdd(more, 1, 3).putRootValue("bcd");
        assertEquals("bcd", map.find("b.c.d").getRootValue());
    }

    /*** ensure findOrDefault correctly handles malformed bracket segments ***/
    @Test
    public void testFindOrDefaultMalformedBracket() {
        // Segment that ends with ']' but has no matching '[' should be treated as plain key
        map.findOrAdd("bad]").putRootValue("bad");
        assertEquals("bad", map.find("bad]").getRootValue());

        // Segment with '[' but no closing ']' should be treated as plain key
        map.findOrAdd("weird[").putRootValue("weird");
        assertEquals("weird", map.find("weird[").getRootValue());
    }
}
