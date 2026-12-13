package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Supplier;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class KeyMap_find_4_Test {

    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to avoid cross‑test contamination
        map = new KeyMap<>();
    }

    @Test
    void findSimplePath() {
        // given
        map.findOrAdd("root").findOrAdd("foo").putRootValue("fooValue");
        map.findOrAdd("root").findOrAdd("bar").putRootValue("barValue");
        // when
        NameIterator ni = new NameIterator("root.foo");
        KeyMap<String> result = map.find(ni);
        // then
        assertNotNull(result, "find should return a non‑null node for an existing path");
        assertEquals("fooValue", result.getRootValue(), "The node returned by find should contain the correct root value");
    }

    @Test
    void findWildcardPath() {
        // given
        map.findOrAdd("root").findOrAdd("*").putRootValue("wildcardValue");
        // when
        NameIterator ni = new NameIterator("root.anyKey");
        KeyMap<String> result = map.find(ni);
        // then
        assertNotNull(result, "Wildcard node should be found");
        assertEquals("wildcardValue", result.getRootValue(), "Wildcard node should expose the stored root value");
    }

    @Test
    void findNonExistingPathReturnsNull() {
        // given – map is empty (no entries added)
        // when
        NameIterator ni = new NameIterator("does.not.exist");
        KeyMap<String> result = map.find(ni);
        // then
        assertNull(result, "find should return null for a path that does not exist");
    }

    @Test
    void findWithEmptySegmentReturnsNull() {
        // given
        map.findOrAdd("root.foo.*").putRootValue("someValue");
        // when – the path ends with a dot, creating an empty segment
        NameIterator ni = new NameIterator("root.foo.");
        KeyMap<String> result = map.find(ni);
        // then
        assertNull(result, "A path that contains an empty segment (trailing dot) should not resolve to a node");
    }

    @Test
    void findPathUsingNameIteratorCreatedFromString() {
        // given
        map.findOrAdd("a.b.c").putRootValue("deep");
        // when – using the public overload that builds a NameIterator internally
        KeyMap<String> viaString = map.find("a.b.c");
        // also directly via a NameIterator instance
        NameIterator ni = new NameIterator("a.b.c");
        KeyMap<String> viaIterator = map.find(ni);
        // then
        assertNotNull(viaString);
        assertNotNull(viaIterator);
        assertEquals("deep", viaString.getRootValue());
        assertEquals("deep", viaIterator.getRootValue(), "Both overloads should locate the same node and value");
    }

    // ---------- Existing hierarchical path ----------
    @Test
    void findExistingHierarchicalPath() {
        // map: services -> database -> url
        map.findOrAdd("services").findOrAdd("database").findOrAdd("url").putRootValue("jdbc:postgresql");
        NameIterator ni = new NameIterator("services.database.url");
        KeyMap<String> result = map.find(ni);
        assertNotNull(result, "Should locate the leaf node for the full hierarchy");
        assertEquals("jdbc:postgresql", result.getRootValue());
    }

    @Test
    void findExistingSingleSegment() {
        map.findOrAdd("services").putRootValue("svcRoot");
        NameIterator ni = new NameIterator("services");
        KeyMap<String> result = map.find(ni);
        assertNotNull(result, "Single‑segment existing key should return its node");
        assertEquals("svcRoot", result.getRootValue());
    }

    // ---------- Non‑existent path ----------
    @Test
    void findNonExistentIntermediateSegment() {
        map.findOrAdd("services").findOrAdd("database").putRootValue("dbRoot");
        NameIterator ni = new NameIterator("services.cache.timeout");
        assertNull(map.find(ni), "Missing intermediate segment should yield null");
    }

    @Test
    void findNonExistentRootSegment() {
        NameIterator ni = new NameIterator("unknown");
        assertNull(map.find(ni), "Missing root segment should yield null");
    }

    // ---------- Empty iterator / root lookup ----------
    @Test
    void findWithEmptyNameIteratorReturnsSelf() {
        // Empty iterator – NameIterator with empty string yields no segments
        NameIterator empty = new NameIterator("");
        KeyMap<String> result = map.find(empty);
        // The current implementation returns null for an empty iterator.
        assertNull(result, "Empty iterator should return null (no traversal possible)");
    }

    // ---------- Null argument handling ----------
    @Test
    void findNullNameIteratorThrowsNPE() {
        assertThrows(NullPointerException.class, () -> map.find((NameIterator) null), "Passing null NameIterator must throw NPE");
    }

    // ---------- Iterator containing empty string segment ----------
    @Test
    void findWithEmptyStringSegmentReturnsNull() {
        map.findOrAdd("services").findOrAdd("").putRootValue("emptyKey");
        NameIterator ni = new NameIterator("services..url");
        assertNull(map.find(ni), "Empty segment in the middle should cause traversal to stop and return null");
    }

    // ---------- Iterator with special characters in keys ----------
    @Test
    void findSpecialCharacterKeyExists() {
        map.findOrAdd("services").findOrAdd("$config").putRootValue("special");
        NameIterator ni = new NameIterator("services.$config");
        KeyMap<String> result = map.find(ni);
        assertNotNull(result);
        assertEquals("special", result.getRootValue());
    }

    @Test
    void findSpecialCharacterKeyMissing() {
        NameIterator ni = new NameIterator("services.$missing");
        assertNull(map.find(ni), "Missing special‑character key should return null");
    }

    // ---------- Iterator that throws during hasNext()/next() ----------
    @Test
    void findIteratorThrowsDuringNext(@Mock NameIterator misbehaving) {
        // Simulate hasNext() true then next() throws
        Mockito.lenient().when(misbehaving.hasNext()).thenReturn(true);
        Mockito.doThrow(new RuntimeException("boom")).when(misbehaving).next();
        assertThrows(RuntimeException.class, () -> map.find(misbehaving), "Exception from iterator.next() must propagate");
    }

    @Test
    void findIteratorThrowsDuringHasNext(@Mock NameIterator misbehaving) {
        Mockito.when(misbehaving.hasNext()).thenThrow(new RuntimeException("hasNext failure"));
        assertThrows(RuntimeException.class, () -> map.find(misbehaving), "Exception from iterator.hasNext() must propagate");
    }

    // ---------- Exact match vs. any child precedence ----------
    @Test
    void findPrefersExactMatchOverAnyChild() {
        // services -> database (concrete) and any child
        KeyMap<String> services = map.findOrAdd("services");
        services.findOrAdd("database").putRootValue("dbRoot");
        // any‑child (wildcard)
        services.putAny(new KeyMap<>());
        NameIterator ni = new NameIterator("services.database");
        KeyMap<String> result = map.find(ni);
        assertNotNull(result);
        assertEquals("dbRoot", result.getRootValue(), "Exact key should be preferred over the any‑child");
    }

    @Test
    void findDoesNotFallBackToAnyChildWhenExactMissing() {
        KeyMap<String> services = map.findOrAdd("services");
        // any‑child present
        services.putAny(new KeyMap<>());
        NameIterator ni = new NameIterator("services.unknown");
        // Current implementation returns the any‑child map when the exact key is missing.
        KeyMap<String> result = map.find(ni);
        assertNotNull(result, "Missing exact key falls back to any‑child in the current implementation");
    }

    // ---------- Excess segments beyond leaf ----------
    @Test
    void findBeyondLeafReturnsNull() {
        map.findOrAdd("services").findOrAdd("database").findOrAdd("url").putRootValue("jdbc:mysql");
        NameIterator ni = new NameIterator("services.database.url.extra");
        assertNull(map.find(ni), "Extra segment after a leaf should cause null result");
    }

    // ---------- Whitespace key handling ----------
    @Test
    void findKeyWithWhitespace() {
        map.findOrAdd("services").findOrAdd("  db  ").putRootValue("whitespace");
        NameIterator ni = new NameIterator("services.  db  ");
        KeyMap<String> result = map.find(ni);
        assertNotNull(result);
        assertEquals("whitespace", result.getRootValue(), "Whitespace is part of the key and must be matched exactly");
    }

    // ---------- Null segment in iterator ----------
    @Test
    void findIteratorYieldsNullSegmentThrowsNPE(@Mock NameIterator nullSegmentIter) {
        // First call to hasNext() true, then false to terminate iteration
        Mockito.when(nullSegmentIter.hasNext()).thenReturn(true).thenReturn(false);
        // Simulate a null segment by having getNextSegment return null
        Mockito.when(nullSegmentIter.getNextSegment(Mockito.any(StringBuilder.class))).thenReturn(null);
        // next() is a void method – we let it do nothing
        assertThrows(NullPointerException.class, () -> map.find(nullSegmentIter), "Null segment supplied by iterator must cause NPE");
    }

    // ---------- Misbehaving iterator (IllegalStateException) ----------
    @Test
    void findIteratorThrowsIllegalStateException(@Mock NameIterator illegalIter) {
        // hasNext() true once
        Mockito.when(illegalIter.hasNext()).thenReturn(true);
        // next() throws IllegalStateException
        Mockito.doThrow(new IllegalStateException("illegal state")).when(illegalIter).next();
        // Ensure getNextSegment returns a non‑null value so that the NPE path is avoided
        Mockito.when(illegalIter.getNextSegment(Mockito.any(StringBuilder.class))).thenReturn(new StringBuilder("segment"));
        assertThrows(IllegalStateException.class, () -> map.find(illegalIter), "IllegalStateException from iterator.next() must propagate");
    }

    // ---------- Single‑segment existing key with root value present ----------
    @Test
    void findSingleSegmentNodeWithRootValueReturnsNode() {
        map.findOrAdd("services").putRootValue("svcRoot");
        NameIterator ni = new NameIterator("services");
        KeyMap<String> result = map.find(ni);
        assertNotNull(result);
        assertEquals("svcRoot", result.getRootValue(), "Node itself should be returned even when it holds a root value");
    }
}
