package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_putAny_Test {

    private KeyMap<String> root;

    private KeyMap<String> anyMap1;

    private KeyMap<String> anyMap2;

    @BeforeEach
    void setupBeforeEach() {
        root = new KeyMap<>();
        anyMap1 = new KeyMap<>();
        anyMap2 = new KeyMap<>();
        root = new KeyMap<>();
        anyMap1 = new KeyMap<>();
        anyMap2 = new KeyMap<>();
    }

    @Test
    void putAnyWhenNoExistingAny_ShouldReturnNullAndStoreAny() {
        // given
        assertNull(root.getAny(), "Root should not have an any map initially");
        // when
        KeyMap<String> previous = root.putAny(anyMap1);
        // then
        assertNull(previous, "Previous any should be null when none was set");
        assertSame(anyMap1, root.getAny(), "The any map should now be the one we put");
    }

    @Test
    void putAnyWhenExistingAny_ShouldReturnOldAnyAndReplaceIt() {
        // given
        root.putAny(anyMap1);
        assertSame(anyMap1, root.getAny(), "Pre‑condition: anyMap1 is stored");
        // when
        KeyMap<String> previous = root.putAny(anyMap2);
        // then
        assertSame(anyMap1, previous, "putAny should return the previously stored any map");
        assertSame(anyMap2, root.getAny(), "The any map should be replaced with anyMap2");
    }

    @Test
    void putAnyWithNullArgument_ShouldClearAnyAndReturnOld() {
        // given
        root.putAny(anyMap1);
        assertNotNull(root.getAny());
        // when
        KeyMap<String> previous = root.putAny(null);
        // then
        assertSame(anyMap1, previous, "Returned value should be the previously stored any map");
        assertNull(root.getAny(), "After putting null, the any map should be cleared");
    }

    @Test
    void putAnySelfReference_ShouldAllowSelfReferenceWithoutInfiniteLoop() {
        // given
        assertNull(root.getAny());
        // when
        KeyMap<String> previous = root.putAny(root);
        // then
        assertNull(previous, "There was no previous any map");
        assertSame(root, root.getAny(), "Root should now reference itself as its any map");
        // The self‑reference must not cause a StackOverflow when accessed repeatedly.
        assertSame(root, root.getAny().getAny(), "Self‑reference should be stable across calls");
    }

    @Test
    void putAnyStoresFunctionalMap_ShouldBeRetrievableViaFind() {
        // given
        anyMap1.findOrAdd("level1").findOrAdd("level2").putRootValue("deepValue");
        // when
        root.putAny(anyMap1);
        // then
        // The stored any map should behave like a normal KeyMap.
        KeyMap<String> retrievedAny = root.getAny();
        assertNotNull(retrievedAny, "Any map should be present");
        assertEquals("deepValue", retrievedAny.findRootValue("level1.level2"), "Values inside the any map must be accessible");
    }

    /* --------------------------------------------------------------------- *
     *  putAny_nullWhenAlreadyNull
     * --------------------------------------------------------------------- */
    @Test
    void putAnyNullWhenAlreadyNull_ShouldReturnNullAndLeaveAnyNull() {
        // pre‑condition: root has no any map
        assertNull(root.getAny(), "Any should be null before the call");
        // act
        KeyMap<String> previous = root.putAny(null);
        // assert
        assertNull(previous, "Returned value must be null when there was no previous any");
        assertNull(root.getAny(), "Any should remain null after putting null");
    }

    /* --------------------------------------------------------------------- *
     *  putAny_sameAsCurrentAny
     * --------------------------------------------------------------------- */
    @Test
    void putAnySameAsCurrentAny_ShouldReturnSameInstanceAndNotChangeReference() {
        // store anyMap1 first
        root.putAny(anyMap1);
        assertSame(anyMap1, root.getAny(), "Setup: anyMap1 must be stored");
        // act: put the exact same instance again
        KeyMap<String> previous = root.putAny(anyMap1);
        // assert
        assertSame(anyMap1, previous, "The method should return the previously stored instance");
        assertSame(anyMap1, root.getAny(), "The any reference must stay unchanged");
    }

    /* --------------------------------------------------------------------- *
     *  putAny_preservesExistingEntries
     * --------------------------------------------------------------------- */
    @Test
    void putAnyPreservesExistingRegularEntries() {
        // populate root with regular entries (these are NOT the 'any' map)
        KeyMap<String> child1 = new KeyMap<>();
        KeyMap<String> child2 = new KeyMap<>();
        root.put("key1", child1);
        root.put("key2", child2);
        int sizeBefore = root.size();
        assertEquals(2, sizeBefore, "Root should contain two regular entries before putAny");
        // act
        KeyMap<String> previous = root.putAny(anyMap1);
        // assert
        assertNull(previous, "Previous any was null");
        assertSame(anyMap1, root.getAny(), "Any map must be stored");
        assertEquals(sizeBefore, root.size(), "Map size must stay the same");
        assertSame(child1, root.get("key1"), "Entry 'key1' must be unchanged");
        assertSame(child2, root.get("key2"), "Entry 'key2' must be unchanged");
    }

    /* --------------------------------------------------------------------- *
     *  putAny_nestedAnyUnchanged
     * --------------------------------------------------------------------- */
    @Test
    void putAnyNestedAnyUnchanged_ShouldNotAffectInnerAnyOfSuppliedMap() {
        // create an outer any that itself contains an inner any
        KeyMap<String> outerAny = new KeyMap<>();
        KeyMap<String> innerAny = new KeyMap<>();
        // set inner any on outerAny
        outerAny.putAny(innerAny);
        // sanity checks
        assertSame(innerAny, outerAny.getAny(), "Outer any should hold inner any before test");
        // act: store outerAny as the any map of root
        KeyMap<String> previous = root.putAny(outerAny);
        // assert
        assertNull(previous, "Root had no previous any, so null should be returned");
        assertSame(outerAny, root.getAny(), "Root's any must be the outerAny we supplied");
        // The inner any must remain untouched
        assertSame(innerAny, outerAny.getAny(), "The inner any of the supplied outerAny must stay unchanged after putAny");
    }

    /* --------------------------------------------------------------------- *
     *  putAny_returnValueWhenBothNull
     * --------------------------------------------------------------------- */
    @Test
    void putAnyBothNull_ShouldReturnNullAndLeaveAnyNull() {
        // Both current any and argument are null (same as putAnyNullWhenAlreadyNull)
        assertNull(root.getAny(), "Pre‑condition: any is null");
        KeyMap<String> previous = root.putAny(null);
        assertNull(previous, "When both old and new any are null, method must return null");
        assertNull(root.getAny(), "Any must remain null");
    }
}