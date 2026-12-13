package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class KeyMap_hasRootValue_3_Test {

    /**
     * The map that will be used in every test case.
     */
    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh map for each test guarantees isolation.
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure the next test starts with a clean slate.
        map = null;
    }

    /**
     * Supplies arguments for {@link #hasRootValue_nameIterator_cases(String, boolean, boolean, boolean, String)}.
     *
     * The columns are:
     * <ol>
     *   <li>Path string given to {@link NameIterator}</li>
     *   <li>Whether the leaf node should exist in the map</li>
     *   <li>Whether the leaf node should have a root value</li>
     *   <li>Expected boolean result</li>
     *   <li>Human‑readable description (used as test name)</li>
     * </ol>
     */
    private static Stream<Arguments> provideHasRootValueNameIteratorCases() {
        return Stream.of(// 1. empty path – map is empty, find returns null → false
        Arguments.of("", false, false, false, "Empty path – map contains nothing"), // 2. missing path – map is empty, find returns null → false
        Arguments.of("missing", false, false, false, "Missing top‑level key"), // 3. leaf exists but without root value → false
        Arguments.of("leaf", true, false, false, "Leaf node present without root value"), // 4. leaf exists with root value → true
        Arguments.of("leaf", true, true, true, "Leaf node present with root value"), // 5. multi‑level path, deepest node has root value → true
        Arguments.of("parent.child.grandchild", true, true, true, "Deep hierarchy with root value at deepest node"), // 6. multi‑level path, deepest node lacks root value → false
        Arguments.of("parent.child.grandchild", true, false, false, "Deep hierarchy without root value at deepest node"));
    }

    @Test
    void hasRootValue_returnsTrueWhenRootValueExists() {
        // arrange – build a simple hierarchy with concrete root values
        map.findOrAdd("root").findOrAdd("foo").putRootValue("fooVal");
        map.findOrAdd("root").findOrAdd("bar").putRootValue("barVal");
        // act & assert
        assertTrue(map.hasRootValue(new NameIterator("root.foo")), "hasRootValue should be true for an existing leaf");
        assertTrue(map.hasRootValue(new NameIterator("root.bar")), "hasRootValue should be true for another existing leaf");
    }

    @Test
    void hasRootValue_returnsFalseWhenNoRootValue() {
        // arrange – only create intermediate nodes, no leaf value
        map.findOrAdd("root").findOrAdd("missing");
        // act & assert
        assertFalse(map.hasRootValue(new NameIterator("root.missing")), "hasRootValue must be false when the node exists but has no root value");
        assertFalse(map.hasRootValue(new NameIterator("root.unknown")), "hasRootValue must be false for a completely unknown path");
    }

    @Test
    void hasRootValue_worksWithWildcardSegments() {
        // arrange – a wildcard node that supplies a value for any child
        map.findOrAdd("map.key.*").putRootValue("wildValue");
        // act & assert – the wildcard should make every sub‑path report true
        assertTrue(map.hasRootValue(new NameIterator("map.key.one")));
        assertTrue(map.hasRootValue(new NameIterator("map.key.one[1]")));
        assertTrue(map.hasRootValue(new NameIterator("map.key.one.two.three")));
    }

    @Test
    void hasRootValue_returnsFalseForEmptySegment() {
        // arrange – a normal leaf with a value
        map.findOrAdd("root.foo.*").putRootValue("value");
        // act & assert – an empty segment after the dot is considered invalid,
        // therefore the method must return false.
        assertFalse(map.hasRootValue(new NameIterator("root.foo.")), "Empty segment should not be treated as a valid leaf");
    }

    /**
     * Parameterised test that covers the exhaustive list of scenarios
     * described in the JSON test matrix.
     *
     * @param path            the string passed to {@link NameIterator}
     * @param leafExists      whether the leaf node for {@code path} should be created
     * @param leafHasRootVal  whether the leaf node should contain a root value
     * @param expectedResult the expected boolean result of {@code hasRootValue}
     * @param description     a short description (used only for readability)
     */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("provideHasRootValueNameIteratorCases")
    void hasRootValue_nameIterator_cases(String path, boolean leafExists, boolean leafHasRootVal, boolean expectedResult, String description) {
        // ----------- arrange -------------------------------------------------
        if (leafExists && !path.isEmpty()) {
            // Build the hierarchy required for the test case.
            String[] parts = path.split("\\.");
            KeyMap<String> cur = map;
            for (String part : parts) {
                cur = cur.findOrAdd(part);
            }
            if (leafHasRootVal) {
                cur.putRootValue("someValue");
            }
        }
        // ----------- act ----------------------------------------------------
        boolean actual = map.hasRootValue(new NameIterator(path));
        // ----------- assert -------------------------------------------------
        assertEquals(expectedResult, actual, () -> "hasRootValue(\"" + path + "\") expected " + expectedResult + " but got " + actual);
    }

    @Test
    void hasRootValue_throwsNPEWhenNameIteratorIsNull() {
        // act & assert
        assertThrows(NullPointerException.class, () -> map.hasRootValue((NameIterator) null), "Passing a null NameIterator should result in NullPointerException");
    }
}
