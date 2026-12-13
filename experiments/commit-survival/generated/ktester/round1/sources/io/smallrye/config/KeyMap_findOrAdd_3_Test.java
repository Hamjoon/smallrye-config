package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_findOrAdd_3_Test {

    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to guarantee isolation.
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up; just help GC.
        map = null;
    }

    @Test
    void findOrAddWithEmptyIteratorReturnsSameInstance() {
        Iterator<String> emptyIter = List.<String>of().iterator();
        KeyMap<String> result = map.findOrAdd(emptyIter);
        // The method should return the original map instance.
        assertSame(map, result, "Empty iterator should return the original KeyMap instance");
        // No root value should be present.
        assertNull(map.getRootValue(), "Root value must be null for a freshly created map");
    }

    @Test
    void findOrAddCreatesNestedStructureAndStoresValue() {
        // Build a path "root", "foo", "bar"
        Iterator<String> iter = List.of("root", "foo", "bar").iterator();
        KeyMap<String> leaf = map.findOrAdd(iter);
        leaf.putRootValue("finalValue");
        // Verify that the value can be retrieved via the string path API.
        assertEquals("finalValue", map.findRootValue("root.foo.bar"), "Value stored at leaf node should be reachable through findRootValue");
    }

    @Test
    void findOrAddReusesExistingPrefixAndCreatesMissingSuffix() {
        // First create a partial path "root", "foo"
        map.findOrAdd(List.of("root", "foo").iterator()).putRootValue("partial");
        // Now request a longer path that shares the prefix: "root", "foo", "bar", "baz"
        Iterator<String> longerIter = List.of("root", "foo", "bar", "baz").iterator();
        KeyMap<String> leaf = map.findOrAdd(longerIter);
        leaf.putRootValue("deepValue");
        // The original prefix must still hold its original value.
        assertEquals("partial", map.findRootValue("root.foo"), "Existing prefix must retain its previously stored value");
        // The newly created suffix must be reachable.
        assertEquals("deepValue", map.findRootValue("root.foo.bar.baz"), "Value stored at the newly created leaf must be reachable");
    }

    @Test
    void findOrAddIsIdempotentForSamePath() {
        Iterator<String> iter = List.of("a", "b", "c").iterator();
        KeyMap<String> firstCall = map.findOrAdd(iter);
        firstCall.putRootValue("once");
        // Second call with the same logical path (new iterator instance)
        Iterator<String> secondIter = List.of("a", "b", "c").iterator();
        KeyMap<String> secondCall = map.findOrAdd(secondIter);
        // Both calls must return the same node instance.
        assertSame(firstCall, secondCall, "Repeated findOrAdd with the same path should return the identical KeyMap node");
        // The stored value must be unchanged.
        assertEquals("once", map.findRootValue("a.b.c"), "Value stored after first call must still be accessible after second call");
    }

    @Test
    void findOrAddHandlesSingleSegmentIterator() {
        Iterator<String> single = List.of("singleton").iterator();
        KeyMap<String> node = map.findOrAdd(single);
        node.putRootValue("singleValue");
        assertEquals("singleValue", map.findRootValue("singleton"), "Single‑segment path must be handled correctly");
    }

    /**
     * Group: findOrAdd – single new segment
     * Expect a new child node for the segment "config" and that the root map
     * contains the corresponding entry.
     */
    @Test
    void findOrAddSingleNewSegmentCreatesChild() {
        Iterator<String> iter = List.of("config").iterator();
        KeyMap<String> child = map.findOrAdd(iter);
        // The child must be stored under the key "config" in the root map.
        assertTrue(map.containsKey("config"), "Root map should contain a key for the newly created segment");
        assertSame(child, map.get("config"), "Returned child must be the same instance stored in the map");
    }

    /**
     * Group: findOrAdd – multiple new segments
     * Expect a chain root → "server" → "http" → "port" to be created.
     */
    @Test
    void findOrAddMultipleNewSegmentsCreatesNestedChain() {
        List<String> path = List.of("server", "http", "port");
        Iterator<String> iter = path.iterator();
        KeyMap<String> leaf = map.findOrAdd(iter);
        // Verify the chain step‑by‑step using the public HashMap API.
        KeyMap<String> serverNode = map.get("server");
        assertNotNull(serverNode, "Root should contain 'server' node");
        KeyMap<String> httpNode = serverNode.get("http");
        assertNotNull(httpNode, "'server' node should contain 'http' child");
        KeyMap<String> portNode = httpNode.get("port");
        assertNotNull(portNode, "'http' node should contain 'port' child");
        // The leaf returned by findOrAdd must be the deepest node.
        assertSame(portNode, leaf, "Returned leaf must be the deepest node ('port')");
    }

    /**
     * Group: findOrAdd – existing path
     * Pre‑populate a path and ensure a second call reuses the existing leaf.
     */
    @Test
    void findOrAddExistingPathReusesLeafNode() {
        // Pre‑populate "db" → "url"
        List<String> initialPath = List.of("db", "url");
        KeyMap<String> existingLeaf = map.findOrAdd(initialPath.iterator());
        existingLeaf.putRootValue("jdbc:h2:mem:test");
        // Second call with the same path.
        Iterator<String> secondIter = List.of("db", "url").iterator();
        KeyMap<String> secondLeaf = map.findOrAdd(secondIter);
        // No new nodes should be created – the leaf must be the same instance.
        assertSame(existingLeaf, secondLeaf, "Calling findOrAdd on an existing path must return the same leaf node");
        // The value stored earlier must still be reachable.
        assertEquals("jdbc:h2:mem:test", map.findRootValue("db.url"));
    }

    /**
     * Group: findOrAdd – mixed existing and new segments
     * The map already contains "db". We add "db.pool.size" and verify that
     * "db" is reused while "pool" and "size" are newly created.
     */
    @Test
    void findOrAddMixedExistingAndNewSegmentsCreatesMissingParts() {
        // Existing prefix "db"
        map.findOrAdd(List.of("db").iterator());
        // New path that extends the existing prefix.
        List<String> newPath = List.of("db", "pool", "size");
        KeyMap<String> leaf = map.findOrAdd(newPath.iterator());
        // Verify that "db" node is the same as before.
        KeyMap<String> dbNode = map.get("db");
        assertNotNull(dbNode, "Root must still contain the existing 'db' node");
        // Verify that "pool" and "size" were created.
        KeyMap<String> poolNode = dbNode.get("pool");
        assertNotNull(poolNode, "'db' node should now contain a new 'pool' child");
        KeyMap<String> sizeNode = poolNode.get("size");
        assertNotNull(sizeNode, "'pool' node should contain a new 'size' child");
        // The leaf returned must be the deepest node.
        assertSame(sizeNode, leaf, "Returned leaf must be the node for 'size'");
    }

    /**
     * Group: findOrAdd – iterator with empty string segment
     * An empty string is a valid key; the method must create a child for it.
     */
    @Test
    void findOrAddEmptyStringSegmentCreatesChild() {
        Iterator<String> iter = List.of("").iterator();
        KeyMap<String> emptyKeyNode = map.findOrAdd(iter);
        // The root map should now contain the empty string as a key.
        assertTrue(map.containsKey(""), "Root map must contain an entry for the empty string key");
        assertSame(emptyKeyNode, map.get(""), "Returned node must be the one stored under the empty string key");
    }

    /**
     * Group: findOrAdd – null iterator
     * The method does not guard against a null argument, so a NPE is expected.
     */
    @Test
    void findOrAddNullIteratorThrowsNPE() {
        Iterator<String> nullIter = null;
        Executable call = () -> map.findOrAdd(nullIter);
        assertThrows(NullPointerException.class, call, "Passing a null iterator should result in NullPointerException");
    }

    /**
     * Group: findOrAdd – null element in iterator
     * An iterator that yields a null segment should cause a NPE when the
     * underlying map operation attempts to use the null key.
     */
    @Test
    void findOrAddIteratorWithNullElementThrowsNPE() {
        Iterator<String> iterWithNull = new Iterator<String>() {

            private boolean delivered = false;

            @Override
            public boolean hasNext() {
                return !delivered;
            }

            @Override
            public String next() {
                delivered = true;
                // null segment
                return null;
            }
        };
        Executable call = () -> map.findOrAdd(iterWithNull);
        assertThrows(NullPointerException.class, call, "Iterator that returns null should cause NullPointerException");
    }
}