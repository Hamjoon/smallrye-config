package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_getAny_Test {

    private KeyMap<String> root;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to avoid cross‑test pollution.
        root = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference – not strictly required but makes intent explicit.
        root = null;
    }

    @Test
    void getAnyInitiallyReturnsNull() {
        assertNull(root.getAny(), "A newly created KeyMap should have no 'any' node");
    }

    @Test
    void putAnyCreatesAndReturnsAny() {
        KeyMap<String> anyNode = new KeyMap<>();
        anyNode.putRootValue("wildcard");
        // Associate the any node with the root.
        root.putAny(anyNode);
        // getAny should now return the exact instance we put.
        assertSame(anyNode, root.getAny(), "getAny should return the node that was put via putAny");
        // The root value stored in the any node must be reachable.
        assertEquals("wildcard", root.getAny().getRootValue(), "The any node should retain its root value");
    }

    @Test
    void putAnyIfAbsentDoesNotOverwriteExistingAny() {
        KeyMap<String> firstAny = new KeyMap<>();
        firstAny.putRootValue("first");
        root.putAny(firstAny);
        KeyMap<String> secondAny = new KeyMap<>();
        secondAny.putRootValue("second");
        root.putAnyIfAbsent(secondAny);
        // The original any node must remain unchanged.
        assertSame(firstAny, root.getAny(), "putAnyIfAbsent must not replace an existing any node");
        assertEquals("first", root.getAny().getRootValue(), "The original any node's value must stay intact");
    }

    @Test
    void getOrCreateAnyCreatesWhenMissing() {
        // No any node yet.
        assertNull(root.getAny());
        // This call should create a new any node and return it.
        KeyMap<String> created = root.getOrCreateAny();
        assertNotNull(created, "getOrCreateAny must return a non‑null map");
        assertSame(created, root.getAny(), "The created map must become the root's any node");
    }

    @Test
    void getOrCreateAnyReturnsExistingAny() {
        KeyMap<String> existing = new KeyMap<>();
        existing.putRootValue("existing");
        root.putAny(existing);
        // Subsequent call must return the same instance, not a new one.
        KeyMap<String> returned = root.getOrCreateAny();
        assertSame(existing, returned, "getOrCreateAny must return the already existing any node");
        assertEquals("existing", returned.getRootValue(), "The existing any node must retain its root value");
    }

    @Test
    void anyNodeBehavesLikeRegularKeyMap() {
        // Create an any node via the public API.
        KeyMap<String> any = root.getOrCreateAny();
        any.putRootValue("default");
        // Adding children under the any node should be possible.
        any.findOrAdd("sub").putRootValue("subValue");
        // Retrieval through the root's any reference must reflect those children.
        assertEquals("default", root.getAny().getRootValue(), "Root's any node should expose its own root value");
        assertEquals("subValue", root.getAny().findRootValue("sub"), "Children added to the any node must be reachable via getAny()");
    }

    @Test
    void anyNodeIsIndependentFromRootValue() {
        root.putRootValue("rootValue");
        assertEquals("rootValue", root.getRootValue());
        // Create an any node and give it a different root value.
        KeyMap<String> any = root.getOrCreateAny();
        any.putRootValue("anyValue");
        // Ensure the two values are independent.
        assertEquals("rootValue", root.getRootValue(), "Root's root value must stay unchanged after modifying any node");
        assertEquals("anyValue", root.getAny().getRootValue(), "Any node must hold its own root value");
    }

    @Test
    void putAllCopiesAnyNode() {
        // Build a source map with an any node.
        KeyMap<String> source = new KeyMap<>();
        source.getOrCreateAny().putRootValue("sourceAny");
        source.findOrAdd("a").putRootValue("A");
        // Destination map initially empty.
        KeyMap<String> dest = new KeyMap<>();
        // Perform putAll – this should copy the any node as well.
        dest.putAll(source);
        assertNotNull(dest.getAny(), "Destination map must have an any node after putAll");
        assertEquals("sourceAny", dest.getAny().getRootValue(), "The any node's root value must be copied from the source");
        assertEquals("A", dest.findRootValue("a"), "Regular entries must also be copied");
    }

    @Test
    void mapMethodUsesAnyNodeWhenPresent() {
        // Populate root with an any node containing a child.
        KeyMap<Integer> intMap = new KeyMap<>();
        intMap.getOrCreateAny().findOrAdd("num").putRootValue(42);
        intMap.putRootValue(1);
        // Convert Integer values to String using map(Function).
        KeyMap<String> stringMap = intMap.map(Object::toString);
        // The any node must also be converted.
        assertNotNull(stringMap.getAny(), "Converted map must contain an any node");
        assertEquals("42", stringMap.getAny().findRootValue("num"), "Values inside the any node must be converted as well");
    }

    /**
     * {@code putAny} overwrites a previously set {@code any} node.
     */
    @Test
    void putAnyOverwritesExistingAny() {
        // First any node.
        KeyMap<String> firstAny = new KeyMap<>();
        firstAny.putRootValue("first");
        root.putAny(firstAny);
        // Second any node – should replace the first.
        KeyMap<String> secondAny = new KeyMap<>();
        secondAny.putRootValue("second");
        root.putAny(secondAny);
        // The second node must be the one returned.
        assertSame(secondAny, root.getAny(), "putAny must overwrite an existing any node");
        assertEquals("second", root.getAny().getRootValue(), "The overwritten any node must retain its own root value");
    }
}
