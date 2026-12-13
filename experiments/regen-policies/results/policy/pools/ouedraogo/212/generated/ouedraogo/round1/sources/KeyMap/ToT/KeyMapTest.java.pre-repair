package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class KeyMapTest {

    /* ----------  Root value handling ---------- */

    @Test
    public void testRootValueLifecycle() {
        KeyMap<String> map = new KeyMap<>();
        assertFalse("Initially should not have root value", map.hasRootValue());
        assertNull("Root value should be null when absent", map.getRootValue());

        // put root value
        String old = map.putRootValue("root");
        assertNull("Old value should be null on first put", old);
        assertTrue("Now should have root value", map.hasRootValue());
        assertEquals("root", map.getRootValue());

        // getRootValueOrDefault when present
        assertEquals("root", map.getRootValueOrDefault("default"));

        // remove root value
        String removed = map.removeRootValue();
        assertEquals("root", removed);
        assertFalse("After removal should not have root value", map.hasRootValue());
        assertNull("Root value after removal should be null", map.getRootValue());

        // getOrComputeRootValue should compute when absent
        String computed = map.getOrComputeRootValue(() -> "computed");
        assertEquals("computed", computed);
        assertTrue(map.hasRootValue());
        assertEquals("computed", map.getRootValue());
    }

    /* ----------  Any (wildcard) handling ---------- */

    @Test
    public void testAnyMapOperations() {
        KeyMap<Integer> map = new KeyMap<>();
        assertNull("Any map initially null", map.getAny());

        // getOrCreateAny creates a new any map
        KeyMap<Integer> any1 = map.getOrCreateAny();
        assertNotNull(any1);
        assertSame(any1, map.getAny());

        // putAny replaces any map
        KeyMap<Integer> otherAny = new KeyMap<>();
        otherAny.putRootValue(42);
        KeyMap<Integer> oldAny = map.putAny(otherAny);
        assertSame(any1, oldAny);
        assertSame(otherAny, map.getAny());

        // putAnyIfAbsent does not replace existing any
        KeyMap<Integer> newAny = new KeyMap<>();
        KeyMap<Integer> result = map.putAnyIfAbsent(newAny);
        assertSame(otherAny, result); // old any returned
        assertSame(otherAny, map.getAny());

        // clear any and test putAnyIfAbsent adds
        map.putAny(null);
        assertNull(map.getAny());
        KeyMap<Integer> added = map.putAnyIfAbsent(newAny);
        assertNull(added);
        assertSame(newAny, map.getAny());
    }

    /* ----------  Basic get and substring get ---------- */

    @Test
    public void testGetAndSubstringGet() {
        KeyMap<String> root = new KeyMap<>();
        root.computeIfAbsent("alpha", k -> new KeyMap<>()).putRootValue("A");
        root.computeIfAbsent("beta", k -> new KeyMap<>()).putRootValue("B");

        // direct get
        KeyMap<String> alpha = root.get("alpha");
        assertNotNull(alpha);
        assertEquals("A", alpha.getRootValue());

        // substring get (offs, len)
        KeyMap<String> beta = root.get("xxbeta", 2, 4);
        assertNotNull(beta);
        assertEquals("B", beta.getRootValue());

        // non-existing key returns null
        assertNull(root.get("gamma"));
    }

    /* ----------  Find with NameIterator (simple) ---------- */

    @Test
    public void testFindSimplePath() {
        KeyMap<String> root = new KeyMap<>();
        root.computeIfAbsent("config", k -> new KeyMap<>())
                .computeIfAbsent("service", k -> new KeyMap<>())
                .putRootValue("svc");

        NameIterator ni = new NameIterator("config.service");
        KeyMap<String> result = root.find(ni);
        assertNotNull(result);
        assertEquals("svc", result.getRootValue());

        // non-existing intermediate segment
        NameIterator bad = new NameIterator("config.missing");
        assertNull(root.find(bad));
    }

    /* ----------  Find with wildcard (any) ---------- */

    @Test
    public void testFindWithWildcard() {
        KeyMap<String> root = new KeyMap<>();
        // set up any map under "settings"
        KeyMap<String> any = root.computeIfAbsent("settings", k -> new KeyMap<>())
                .getOrCreateAny();
        any.putRootValue("default");

        // find using wildcard
        NameIterator ni = new NameIterator("settings.*");
        KeyMap<String> result = root.find(ni);
        assertNotNull(result);
        assertEquals("default", result.getRootValue());

        // wildcard at root level
        root.getOrCreateAny().putRootValue("global");
        NameIterator globalNi = new NameIterator("*");
        KeyMap<String> global = root.find(globalNi);
        assertNotNull(global);
        assertEquals("global", global.getRootValue());
    }

    /* ----------  Find with indexed segments ---------- */

    @Test
    public void testFindIndexedSegments() {
        KeyMap<String> root = new KeyMap<>();
        // create structure list[0] = "zero", list[1] = "one"
        root.computeIfAbsent("list", k -> new KeyMap<>())
                .computeIfAbsent("[", k -> new KeyMap<>())
                .computeIfAbsent("0", k -> new KeyMap<>())
                .putRootValue("zero");
        root.computeIfAbsent("list", k -> new KeyMap<>())
                .computeIfAbsent("[", k -> new KeyMap<>())
                .computeIfAbsent("1", k -> new KeyMap<>())
                .putRootValue("one");

        // find specific index
        NameIterator niZero = new NameIterator("list[0]");
        assertEquals("zero", root.findRootValue(niZero));

        // find wildcard index
        NameIterator niWildcard = new NameIterator("list[*]");
        KeyMap<String> anyIndex = root.find(niWildcard);
        assertNotNull(anyIndex);
        // the any map under list[ should contain the two indexed entries
        assertTrue(anyIndex.hasRootValue()); // any map itself may not have root, but its children exist
        // verify that we can retrieve one of the entries via further traversal
        NameIterator inner = new NameIterator("0");
        assertEquals("zero", anyIndex.find(inner).getRootValue());
    }

    /* ----------  FindOrAdd creates missing nodes ---------- */

    @Test
    public void testFindOrAddCreatesStructure() {
        KeyMap<String> root = new KeyMap<>();
        // use findOrAdd to create nested path
        KeyMap<String> leaf = root.findOrAdd("a.b.c");
        assertNotNull(leaf);
        // leaf should be the map at "c"
        leaf.putRootValue("valueC");

        // verify traversal works after creation
        NameIterator ni = new NameIterator("a.b.c");
        KeyMap<String> found = root.find(ni);
        assertNotNull(found);
        assertEquals("valueC", found.getRootValue());

        // test indexed creation via findOrAdd with array
        KeyMap<String> idxLeaf = root.findOrAdd(new String[]{"list", "[", "2", "]"});
        idxLeaf.putRootValue("two");
        assertEquals("two", root.findRootValue(new NameIterator("list[2]")));
    }

    /* ----------  findRootValue and hasRootValue overloads ---------- */

    @Test
    public void testRootValueQueries() {
        KeyMap<Integer> root = new KeyMap<>();
        root.computeIfAbsent("level1", k -> new KeyMap<>())
                .computeIfAbsent("level2", k -> new KeyMap<>())
                .putRootValue(100);

        // using NameIterator
        assertTrue(root.hasRootValue(new NameIterator("level1.level2")));
        assertEquals(Integer.valueOf(100), root.findRootValue(new NameIterator("level1.level2")));

        // using Iterable<String>
        List<String> parts = Arrays.asList("level1", "level2");
        assertTrue(root.hasRootValue(parts));
        assertEquals(Integer.valueOf(100), root.findRootValue(new NameIterator("level1.level2")));
    }

    /* ----------  map conversion preserves structure ---------- */

    @Test
    public void testMapConversion() {
        KeyMap<Integer> root = new KeyMap<>();
        root.computeIfAbsent("x", k -> new KeyMap<>()).putRootValue(1);
        root.computeIfAbsent("y", k -> new KeyMap<>()).putRootValue(2);
        root.getOrCreateAny().putRootValue(99); // any map root value

        // map to String values
        KeyMap<String> mapped = root.map(i -> i * 10, (i, v) -> "val-" + (v * i));

        // verify structure
        assertEquals("val-10", mapped.computeIfAbsent("x", k -> new KeyMap<>()).getRootValue());
        assertEquals("val-40", mapped.computeIfAbsent("y", k -> new KeyMap<>()).getRootValue());
        // any map should be present
        assertNotNull(mapped.getAny());
        assertEquals("val-990", mapped.getAny().getRootValue());
    }

    /* ----------  putAll merges correctly ---------- */

    @Test
    public void testPutAllMerges() {
        KeyMap<String> src = new KeyMap<>();
        src.computeIfAbsent("common", k -> new KeyMap<>()).putRootValue("srcCommon");
        src.computeIfAbsent("uniqueSrc", k -> new KeyMap<>()).putRootValue("onlySrc");
        src.getOrCreateAny().putRootValue("anySrc");

        KeyMap<String> dst = new KeyMap<>();
        dst.computeIfAbsent("common", k -> new KeyMap<>()).putRootValue("dstCommon");
        dst.computeIfAbsent("uniqueDst", k -> new KeyMap<>()).putRootValue("onlyDst");
        dst.getOrCreateAny().putRootValue("anyDst");

        dst.putAll(src);

        // common should keep original dst value
        assertEquals("dstCommon", dst.computeIfAbsent("common", k -> new KeyMap<>()).getRootValue());

        // unique keys should be added
        assertEquals("onlySrc", dst.computeIfAbsent("uniqueSrc", k -> new KeyMap<>()).getRootValue());
        assertEquals("onlyDst", dst.computeIfAbsent("uniqueDst", k -> new KeyMap<>()).getRootValue());

        // any map root value should be from src (merged via getOrCreateAny)
        assertEquals("anySrc", dst.getAny().getRootValue());
    }

    /* ----------  keySet returns flattened dot notation ---------- */

    @Test
    public void testKeySetFlattening() {
        KeyMap<String> root = new KeyMap<>();
        root.computeIfAbsent("a", k -> new KeyMap<>())
                .computeIfAbsent("b", k -> new KeyMap<>())
                .putRootValue("val1");
        root.computeIfAbsent("a", k -> new KeyMap<>())
                .computeIfAbsent("c", k -> new KeyMap<>())
                .putRootValue("val2");
        root.computeIfAbsent("list", k -> new KeyMap<>())
                .computeIfAbsent("[", k -> new KeyMap<>())
                .computeIfAbsent("0", k -> new KeyMap<>())
                .putRootValue("zero");

        Set<String> keys = root.keySet();

        // expect flattened keys with dot separator for normal children
        assertThat(keys, hasItems("a.b", "a.c"));
        // indexed child should be concatenated without dot (as per implementation)
        assertThat(keys, hasItem("list[0]"));
    }

    /* ----------  toString representation ---------- */

    @Test
    public void testToStringRepresentation() {
        KeyMap<String> root = new KeyMap<>();
        root.putRootValue("rootVal");
        root.computeIfAbsent("child", k -> new KeyMap<>()).putRootValue("childVal");
        root.getOrCreateAny().putRootValue("anyVal");

        String str = root.toString();
        // basic checks for structure markers
        assertThat(str, containsString("KeyMap(value=rootVal)"));
        assertThat(str, containsString("child=>"));
        assertThat(str, containsString("value=childVal"));
        assertThat(str, containsString("(any)=>"));
        assertThat(str, containsString("value=anyVal"));
        // ensure braces are balanced
        assertEquals(str.charAt(0), 'K');
        assertTrue(str.endsWith("}"));
    }

    /* ----------  getOrComputeRootValue does not recompute ---------- */

    @Test
    public void testGetOrComputeRootValueIdempotent() {
        KeyMap<Integer> map = new KeyMap<>();
        Supplier<Integer> supplier = Mockito.mock(Supplier.class);
        Mockito.when(supplier.get()).thenReturn(5);

        Integer first = map.getOrComputeRootValue(supplier);
        Integer second = map.getOrComputeRootValue(supplier);

        assertEquals(Integer.valueOf(5), first);
        assertEquals(Integer.valueOf(5), second);
        // supplier should be called only once
        Mockito.verify(supplier, Mockito.times(1)).get();
    }

    /* ----------  findOrAdd with iterator and iterable overloads ---------- */

    @Test
    public void testFindOrAddIteratorAndIterable() {
        KeyMap<String> root = new KeyMap<>();
        List<String> parts = Arrays.asList("x", "y", "z");
        KeyMap<String> leaf = root.findOrAdd(parts);
        leaf.putRootValue("final");

        // verify using iterator overload
        Iterator<String> it = parts.iterator();
        KeyMap<String> found = root.find(it);
        assertNotNull(found);
        assertEquals("final", found.getRootValue());
    }
}
