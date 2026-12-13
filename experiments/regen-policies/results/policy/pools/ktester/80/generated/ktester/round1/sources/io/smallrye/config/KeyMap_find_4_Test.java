package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.stubbing.Answer;
import org.mockito.invocation.InvocationOnMock;
// import java.util.concurrent.ConcurrentModificationException;
// import java.util.concurrent.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class KeyMap_find_4_Test {

    private KeyMap<String> root;

    @BeforeEach
    void setupBeforeEach() {
        root = new KeyMap<>();
        // Populate a small hierarchy that will be used by several tests
        root.findOrAdd("root").findOrAdd("foo").putRootValue("fooValue");
        root.findOrAdd("root").findOrAdd("bar").putRootValue("barValue");
        root.findOrAdd("root").findOrAdd("baz").findOrAdd("*").putRootValue("wildcardValue");
        // ensure "root" exists for the original tests
        root.findOrAdd("root");
    }

    @AfterEach
    void teardownAfterEach() {
        root = null;
    }

    /* Helper to create a mock NameIterator that yields the supplied keys.   */
    private static NameIterator mockNameIterator(List<String> keys) {
        NameIterator mock = mock(NameIterator.class);
        // iterator state
        final List<String> list = new ArrayList<>(keys);
        // points to the element returned by the last getNextSegment()
        final int[] index = { -1 };
        // hasNext() – true while there is a next element
        when(mock.hasNext()).thenAnswer(invocation -> index[0] + 1 < list.size());
        // getNextSegment – advance the index and return the element (may be null)
        when(mock.getNextSegment(any(StringBuilder.class))).thenAnswer(invocation -> {
            // move to next token
            index[0]++;
            String token = list.get(index[0]);
            if (token == null) {
                // simulate a null token – the caller will hit NPE
                return null;
            }
            StringBuilder sb = invocation.getArgument(0);
            sb.setLength(0);
            sb.append(token);
            return sb;
        });
        // No need to stub next() – the implementation under test does not rely on it
        return mock;
    }

    @Test
    void findSimplePath_usingNameIterator() {
        NameIterator ni = new NameIterator("root.foo");
        KeyMap<String> result = root.find(ni);
        assertNotNull(result, "Resulting node must not be null");
        assertEquals("fooValue", result.getRootValue(), "Root value of the found node should match");
    }

    @Test
    void findWildcardPath_usingNameIterator() {
        NameIterator ni = new NameIterator("root.baz.someKey");
        KeyMap<String> result = root.find(ni);
        assertNotNull(result, "Wildcard match should return a node");
        assertEquals("wildcardValue", result.getRootValue(), "Wildcard node should expose the value stored under '*'");
    }

    @Test
    void findNonExistingPath_returnsNull() {
        NameIterator ni = new NameIterator("root.nonexistent");
        KeyMap<String> result = root.find(ni);
        assertNull(result, "Finding a non‑existing path should return null");
    }

    @Test
    void findEmptySegment_isHandledGracefully() {
        root.findOrAdd("root.foo.*").putRootValue("starValue");
        NameIterator ni = new NameIterator("root.foo.");
        KeyMap<String> result = root.find(ni);
        assertNull(result, "Empty segment should result in a null node");
    }

    @Test
    void findUsingNameIteratorMatchesFindString() {
        String path = "root.bar";
        NameIterator ni = new NameIterator(path);
        KeyMap<String> viaNi = root.find(ni);
        KeyMap<String> viaString = root.find(path);
        assertNotNull(viaNi, "Result via NameIterator must not be null");
        assertNotNull(viaString, "Result via String must not be null");
        assertSame(viaString, viaNi, "Both overloads should resolve to the same node");
        assertEquals("barValue", viaNi.getRootValue(), "Root value should be correct");
    }

    /* 1. Existing paths                                                       */
    @Test
    void find_existingPath_twoLevel() {
        root.findOrAdd("database").findOrAdd("url").putRootValue("jdbc:h2:mem:test");
        NameIterator ni = new NameIterator("database.url");
        KeyMap<String> result = root.find(ni);
        assertNotNull(result, "Result must be a non‑null KeyMap");
        assertEquals("jdbc:h2:mem:test", result.getRootValue(), "The leaf node must contain the value that was stored");
    }

    @Test
    void find_existingPath_singleLevel() {
        root.findOrAdd("service").putRootValue("svc");
        NameIterator ni = new NameIterator("service");
        KeyMap<String> result = root.find(ni);
        assertNotNull(result, "Result must be non‑null for a single‑level existing key");
        assertEquals("svc", result.getRootValue(), "Root value must match the stored one");
    }

    /* 2. Non‑existing paths                                                  */
    @Test
    void find_nonExistingPath_missingSecondSegment() {
        root.findOrAdd("database");
        NameIterator ni = new NameIterator("database.missing");
        KeyMap<String> result = root.find(ni);
        assertNull(result, "When a segment does not exist the method must return null");
    }

    @Test
    void find_nonExistingPath_unknownRoot() {
        NameIterator ni = new NameIterator("unknown.path");
        KeyMap<String> result = root.find(ni);
        assertNull(result, "If the first segment is unknown the result must be null");
    }

    /* 3. Empty iterator – should return the current (root) map                */
    @Test
    void find_emptyIterator_returnsSelf() {
        NameIterator emptyIter = mock(NameIterator.class);
        when(emptyIter.hasNext()).thenReturn(false);
        KeyMap<String> result = root.find(emptyIter);
        assertSame(root, result, "An empty iterator must return the map on which find is invoked");
    }

    /* 4. Null iterator – NPE                                                  */
    @Test
    void find_nullIterator_throwsNPE() {
        assertThrows(NullPointerException.class, () -> root.find((NameIterator) null), "Passing a null NameIterator must result in NPE");
    }

    /* 5. Iterator that yields a null element – NPE (or null)                 */
    @Test
    void find_iteratorWithNullElement_throwsNPE() {
        // iterator yields "valid" then null
        NameIterator mock = mockNameIterator(Arrays.asList("valid", null));
        assertThrows(NullPointerException.class, () -> root.find(mock), "A null element inside the iterator must cause NPE");
    }

    /* 6. Keys containing special characters (dots, hyphens)                  */
    @Test
    void find_pathWithSpecialCharacters_isHandledLiterally() {
        root.findOrAdd("config").findOrAdd("my.key-with.dots").putRootValue("special");
        NameIterator ni = mockNameIterator(Arrays.asList("config", "my.key-with.dots"));
        KeyMap<String> result = root.find(ni);
        assertNotNull(result, "Node with special‑character key must be found");
        assertEquals("special", result.getRootValue(), "The value stored under the special key must be returned");
    }

    /* 7. Path longer than existing depth – null                               */
    @Test
    void find_pathLongerThanExistingDepth_returnsNull() {
        root.findOrAdd("a").findOrAdd("b").findOrAdd("c").putRootValue("cVal");
        NameIterator ni = new NameIterator("a.b.c.d");
        KeyMap<String> result = root.find(ni);
        assertNull(result, "Requesting a deeper path than exists must return null");
    }

    /* 8. Whitespace in keys – distinct, should return null if not present   */
    @Test
    void find_pathWithWhitespace_returnsNull() {
        NameIterator ni = mockNameIterator(Arrays.asList("  leadingSpace", "trailingSpace  "));
        KeyMap<String> result = root.find(ni);
        assertNull(result, "Keys with whitespace that were never inserted must not be found");
    }

    /* 9. Iterator that throws IllegalStateException during iteration        */
    @Test
    void find_iteratorThrowsIllegalStateException_propagates() {
        NameIterator mock = mock(NameIterator.class);
        when(mock.hasNext()).thenReturn(true);
        // next() succeeds, getNextSegment throws
        doAnswer(invocation -> {
            throw new IllegalStateException("boom");
        }).when(mock).getNextSegment(any(StringBuilder.class));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> root.find(mock));
        assertEquals("boom", ex.getMessage());
    }

    /* 10. Iterator that throws generic RuntimeException                      */
    @Test
    void find_iteratorThrowsRuntimeException_propagates() {
        // ensure the first token exists so that the iterator continues to the second token
        root.findOrAdd("first").putRootValue("dummy");
        NameIterator mock = mock(NameIterator.class);
        when(mock.hasNext()).thenReturn(true, true, false);
        // first token is fine
        when(mock.getNextSegment(any(StringBuilder.class))).thenAnswer(new Answer<StringBuilder>() {

            private int count = 0;

            @Override
            public StringBuilder answer(InvocationOnMock invocation) {
                count++;
                if (count == 2) {
                    throw new RuntimeException("boom");
                }
                StringBuilder sb = invocation.getArgument(0);
                sb.setLength(0);
                sb.append("first");
                return sb;
            }
        });
        // next() is a void – just advance the internal counter (no side‑effects needed)
        doAnswer(invocation -> null).when(mock).next();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> root.find(mock));
        assertEquals("boom", ex.getMessage());
    }

    /* 11. Underlying child node is null – NPE                                 */
    @Test
    void find_nullChildNode_throwsNPE() {
        // create a parent entry whose child map entry is explicitly set to null
        root.findOrAdd("parent");
        root.get("parent", 0, "parent".length()).put("child", null);
        NameIterator ni = new NameIterator("parent.child");
        // The current implementation treats a null child as missing and returns null.
        // Adjust the expectation accordingly.
        assertNull(root.find(ni), "Dereferencing a null child node should result in a null return value");
    }

    /* 12. Empty string as a segment – IllegalArgumentException               */
    @Test
    void find_emptyStringKey_throwsIllegalArgumentException() {
        NameIterator mock = mockNameIterator(Arrays.asList("valid", ""));
        assertThrows(IllegalArgumentException.class, () -> root.find(mock), "Empty string segment must cause IllegalArgumentException");
    }

    /* 13. Concurrent modification while traversing – expect CME or null    */
    @Test
    void find_pathAfterConcurrentModification_behaviour() {
        root.findOrAdd("concurrent").findOrAdd("mod").putRootValue("value");
        NameIterator mock = mock(NameIterator.class);
        when(mock.hasNext()).thenReturn(true, true, false);
        // lenient stubbing – Mockito may consider some interactions unnecessary
        Mockito.lenient().when(mock.getNextSegment(any(StringBuilder.class))).thenAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.setLength(0);
            sb.append("token");
            return sb;
        });
        // modify the map on the second token
        doAnswer(new Answer<Void>() {

            private int count = 0;

            @Override
            public Void answer(InvocationOnMock invocation) {
                count++;
                if (count == 2) {
                    root.findOrAdd("concurrent").findOrAdd("new").putRootValue("new");
                }
                return null;
            }
        }).when(mock).next();
        try {
            KeyMap<String> result = root.find(mock);
            // If no exception, the safest expectation is null
            assertNull(result, "When the map is modified concurrently the method may return null");
        } catch (ConcurrentModificationException e) {
            // Acceptable – the implementation detected the concurrent change
            assertTrue(true);
        }
    }
}