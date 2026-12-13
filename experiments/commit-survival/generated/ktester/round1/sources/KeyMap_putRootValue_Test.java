package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class KeyMap_putRootValue_Test {

    private KeyMap<String> rootMap;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh, empty KeyMap instance.
        rootMap = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference – helps the GC in long test suites.
        rootMap = null;
    }

    @Test
    void putRootValueReturnsNullWhenNoPreviousValue() {
        // Given: a brand‑new map with no root value (the internal sentinel NO_VALUE is used)
        assertFalse(rootMap.hasRootValue(), "Pre‑condition: map should not have a root value");
        // When: we put a root value for the first time
        String previous = rootMap.putRootValue("first");
        // Then: the method must return null and the value must be stored
        assertNull(previous, "First call should return null because there was no previous value");
        assertTrue(rootMap.hasRootValue(), "Map should now report having a root value");
        assertEquals("first", rootMap.getRootValue(), "Stored root value must match the one we put");
    }

    @Test
    void putRootValueReplacesExistingValueAndReturnsOldOne() {
        // Given: a map that already contains a root value
        rootMap.putRootValue("old");
        assertEquals("old", rootMap.getRootValue());
        // When: we replace it with a new value
        String returned = rootMap.putRootValue("new");
        // Then: the returned value is the previous one and the new value is stored
        assertEquals("old", returned, "Method should return the previous root value");
        assertEquals("new", rootMap.getRootValue(), "New root value must be stored");
    }

    @Test
    void putRootValueWorksOnNestedKeyMaps() {
        // Given: a hierarchy root -> child -> grandchild
        KeyMap<String> child = rootMap.findOrAdd("parent");
        KeyMap<String> grandChild = child.findOrAdd("child");
        // When: we set a root value on the grand‑child map
        String old = grandChild.putRootValue("leaf");
        // Then: old is null (first assignment) and the value can be retrieved via findRootValue
        assertNull(old);
        assertEquals("leaf", grandChild.getRootValue());
        assertEquals("leaf", rootMap.findRootValue("parent.child"));
    }

    @Test
    void putRootValueDoesNotAffectSiblingBranches() {
        // Given: two independent branches under the same root
        KeyMap<String> branchA = rootMap.findOrAdd("a");
        KeyMap<String> branchB = rootMap.findOrAdd("b");
        // When: we set a root value only on branch A
        branchA.putRootValue("valueA");
        // Then: branch B must still have no root value
        assertTrue(branchA.hasRootValue());
        assertFalse(branchB.hasRootValue());
        assertNull(branchB.getRootValue());
    }

    @Test
    void putRootValueHandlesNullInputGracefully() {
        // Given: a map without a root value
        assertFalse(rootMap.hasRootValue());
        // When: we store a null as the root value
        String returned = rootMap.putRootValue(null);
        // Then: the method returns null (no previous value) and the map now reports a root value
        // (null is a legitimate stored value – the sentinel NO_VALUE is replaced)
        assertNull(returned);
        assertTrue(rootMap.hasRootValue(), "Map should consider a null as an explicit root value");
        assertNull(rootMap.getRootValue(), "Stored root value should be null");
    }

    @Test
    void putRootValue_SequentialStringCases() {
        // Group: putRootValue (String)
        // Sequence of operations as described in the JSON spec.
        // 1) put "first" -> expect null
        String ret1 = rootMap.putRootValue("first");
        assertNull(ret1, "First insertion should return null");
        assertEquals("first", rootMap.getRootValue());
        // 2) put "second" -> expect "first"
        String ret2 = rootMap.putRootValue("second");
        assertEquals("first", ret2, "Second insertion should return previous value");
        assertEquals("second", rootMap.getRootValue());
        // 3) put null -> expect "second"
        String ret3 = rootMap.putRootValue(null);
        assertEquals("second", ret3, "Putting null should return previous non‑null value");
        assertNull(rootMap.getRootValue());
        // 4) put "third" -> expect null (previous value was null)
        String ret4 = rootMap.putRootValue("third");
        assertNull(ret4, "Putting after a null root should return null");
        assertEquals("third", rootMap.getRootValue());
        // 5) put "third" again -> expect "third"
        String ret5 = rootMap.putRootValue("third");
        assertEquals("third", ret5, "Putting same value should still return previous value");
        assertEquals("third", rootMap.getRootValue());
    }

    @Test
    void putRootValue_nullFirst() {
        // Group: putRootValue_nullFirst
        assertFalse(rootMap.hasRootValue(), "Pre‑condition: no root value");
        String ret = rootMap.putRootValue(null);
        assertNull(ret, "First null insertion should return null");
        assertTrue(rootMap.hasRootValue(), "Map should now have a null root value");
        assertNull(rootMap.getRootValue(), "Stored root value should be null");
    }

    @Test
    void putRootValue_nullAfterNull() {
        // Group: putRootValue_nullAfterNull
        // First put a null to establish the state
        rootMap.putRootValue(null);
        assertTrue(rootMap.hasRootValue(), "Map should have a null root value after first insertion");
        // Now put null again
        String ret = rootMap.putRootValue(null);
        assertNull(ret, "Putting null when current root is null should return null");
        assertTrue(rootMap.hasRootValue(), "Map should still report having a root value");
        assertNull(rootMap.getRootValue(), "Stored root value must remain null");
    }

    @Test
    void putRootValue_genericInteger() {
        // Group: putRootValue_genericInteger
        KeyMap<Integer> intMap = new KeyMap<>();
        // 1) put 10 -> expect null
        Integer r1 = intMap.putRootValue(10);
        assertNull(r1, "First integer insertion should return null");
        assertEquals(10, intMap.getRootValue());
        // 2) put 20 -> expect 10
        Integer r2 = intMap.putRootValue(20);
        assertEquals(10, r2, "Second integer insertion should return previous value 10");
        assertEquals(20, intMap.getRootValue());
        // 3) put null -> expect 20
        Integer r3 = intMap.putRootValue(null);
        assertEquals(20, r3, "Putting null after non‑null should return previous integer");
        assertNull(intMap.getRootValue());
        // 4) put null again -> expect null
        Integer r4 = intMap.putRootValue(null);
        assertNull(r4, "Putting null when current root is null should return null");
        assertNull(intMap.getRootValue());
    }

    @Test
    void putRootValue_mutableObjectReference() {
        // Group: putRootValue_mutableObjectReference
        KeyMap<List<String>> listMap = new KeyMap<>();
        // 1) put new ArrayList<>() -> expect null
        List<String> firstList = new ArrayList<>();
        List<String> r1 = listMap.putRootValue(firstList);
        assertNull(r1, "First list insertion should return null");
        assertSame(firstList, listMap.getRootValue(), "Stored list should be the same instance as inserted");
        // 2) put another new ArrayList<>() -> expect firstList
        List<String> secondList = new ArrayList<>();
        List<String> r2 = listMap.putRootValue(secondList);
        assertSame(firstList, r2, "Second insertion should return the previous list instance");
        assertSame(secondList, listMap.getRootValue(), "Stored list should now be the second instance");
    }
}
