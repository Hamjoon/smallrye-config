import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.ConcurrentModificationException;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_toString_2_Test {

    /**
     * The map that will be used in the individual test cases.
     */
//     private KeyMap<String> map;

    class MutatingRoot {

        @Override
        public String toString() {
            map.put("newKey", map.findOrAdd("newKey").putRootValue("newValue"));
            return "MUTATING_ROOT";
        }
    }

    /**
     * Helper class used in one of the tests – its {@code toString()} mutates the
     * map while {@code KeyMap.toString()} is iterating over it.
     */
//     class MutatingRoot {

        @Override
        public String toString() {
            // add a new entry during iteration
            map.put("newKey", map.findOrAdd("newKey").putRootValue("newValue"));
            return "MUTATING_ROOT";
        }
    }

//     class MutatingRoot {

        @Override
        public String toString() {
            map.put("newKey", map.findOrAdd("newKey").putRootValue("newValue"));
            return "MUTATING_ROOT";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map before each test so that tests are completely isolated.
//         map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC when many tests are run.
        map = null;
    }

    /**
     * Provides a stream of additional test scenarios.
     *
     * <p>Each argument consists of:
     * <ul>
     *   <li>a description (used only for the test name)</li>
     *   <li>a map of key → value to be inserted (the value {@code "ANY"} signals that the entry must be registered as an {@code any} node)</li>
     *   <li>the expected string representation</li>
     * </ul>
     */
    private static Stream<Arguments> additionalScenarioProvider() {
        return Stream.of(Arguments.of("Root and child entry, alphabetical order", Map.of("root", "ROOT", "child", "CHILD"), "{child=CHILD, root=ROOT}"), Arguments.of("Any node together with a regular child", Map.of("any", "ANY", "x", "X"), "{any=ANY, x=X}"), Arguments.of("Empty string as a key", Map.of("", "EMPTY"), "{=EMPTY}"), Arguments.of("Three‑level nested map with root values at each level", Map.of("parent", null, "parent.child", null, "parent.child.grand", null, "parent.root", "P_ROOT", "parent.child.root", "C_ROOT", "parent.child.grand.root", "G_ROOT"), "{parent={child={root=C_ROOT, grand={root=G_ROOT}}, root=P_ROOT}}"), Arguments.of("Child map containing only an any node", Map.of("parent.any", "ANY_CHILD"), "{parent={any=ANY_CHILD}}"), Arguments.of("Null key with explicit null value together with a child", Map.of("child", "CHILD", "null", "null"), "{child=CHILD, null=null}"), Arguments.of("Two‑level nesting where the leaf map contains an any node", Map.of("a.b.any", "ANY_LEAF"), "{a={b={any=ANY_LEAF}}}"), Arguments.of("Child map with no root value and no further children", Map.of("parent", null), "{parent={}}"));
    }

    @Test
    void emptyMapToString() {
        // given – map is already empty from @BeforeEach
        // when
        String result = map.toString();
        // then
        assertEquals("{}", result, "toString() of an empty KeyMap should be {}");
    }

    @Test
    void simpleNestedMapToString() {
        // given
        map.findOrAdd("root").findOrAdd("foo").putRootValue("bar");
        map.findOrAdd("root").findOrAdd("baz").putRootValue("qux");
        // when
        String result = map.toString();
        // then – verify presence of keys/values
        assertAll(() -> assertTrue(result.contains("root"), "Result should contain the top‑level key \"root\""), () -> assertTrue(result.contains("foo"), "Result should contain the nested key \"foo\""), () -> assertTrue(result.contains("baz"), "Result should contain the nested key \"baz\""), () -> assertTrue(result.contains("bar"), "Result should contain the value \"bar\""), () -> assertTrue(result.contains("qux"), "Result should contain the value \"qux\""));
    }

//     @Test
//     void mapWithWildcardAndAnyToString() {
//         // given
//         KeyMap<String> wildcard = map.findOrAdd("map.key.*");
//         wildcard.putRootValue("wild");
//         // the any node is a reference to the same wildcard node
//         map.findOrAdd("map.key.*").putAny(wildcard);
//         // when
//         String result = map.toString();
//         // then
//         assertAll(() -> assertTrue(result.contains("map.key.*"), "Result should contain the wildcard key"), () -> assertTrue(result.contains("wild"), "Result should contain the value associated with the wildcard"));
//     }

    @Test
    void mapWithListNotationToString() {
        // given
        map.findOrAdd("list[0]").putRootValue("first");
        map.findOrAdd("list[0].foo").putRootValue("second");
        // when
        String result = map.toString();
        // then
        assertAll(() -> assertTrue(result.contains("list[0]"), "Result should contain the list index key"), () -> assertTrue(result.contains("list[0].foo"), "Result should contain the nested list key"), () -> assertTrue(result.contains("first"), "Result should contain the first value"), () -> assertTrue(result.contains("second"), "Result should contain the second value"));
    }

    @Test
    void rootValueOnly() {
        // given
        map.putRootValue("ROOT_VALUE");
        // when
        String result = map.toString();
        // then
        assertEquals("{root=ROOT_VALUE}", result);
    }

    @Test
    void singleChildViaFindOrAdd() {
        // given
        map.findOrAdd("child").putRootValue("CHILD_VALUE");
        // when
        String result = map.toString();
        // then
        assertEquals("{child=CHILD_VALUE}", result);
    }

    @Test
    void nestedParentChild() {
        // given
        map.findOrAdd("parent").findOrAdd("child").putRootValue("GRAND_CHILD_VALUE");
        // when
        String result = map.toString();
        // then
        assertEquals("{parent={child=GRAND_CHILD_VALUE}}", result);
    }

    @Test
    void multipleSiblingsAndNestedMap() {
        // given
        map.findOrAdd("a").putRootValue("VAL_A");
        map.findOrAdd("b").findOrAdd("c").putRootValue("VAL_C");
        map.findOrAdd("b").findOrAdd("d").putRootValue("VAL_D");
        // when
        String result = map.toString();
        // then – alphabetical order
        assertEquals("{a=VAL_A, b={c=VAL_C, d=VAL_D}}", result);
    }

//     @Test
//     void anyNodeRepresentation() {
//         // given
//         KeyMap<String> any = map.findOrAdd("any");
//         any.putRootValue("ANY_VALUE");
//         // registers the special "any" node
//         map.putAny(any);
//         // when
//         String result = map.toString();
//         // then
//         assertEquals("{any=ANY_VALUE}", result);
//     }

    @Test
    void explicitNullRootValue() {
        // given – store a root value under a null key (HashMap permits null keys)
        map.put(null, map.findOrAdd(null).putRootValue("ROOT_NULL"));
        // when
        String result = map.toString();
        // then
        assertEquals("{null=ROOT_NULL}", result);
    }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("additionalScenarioProvider")
//     void additionalScenarios(String description, Map<String, String> setup, String expected) {
//         // given – build the map according to the supplied setup
//         setup.forEach((k, v) -> {
//             if ("ANY".equals(v)) {
//                 // special handling for the "any" node
//                 KeyMap<String> any = map.findOrAdd(k);
//                 any.putRootValue("ANY");
//                 map.putAny(any);
//             } else if ("EMPTY".equals(v)) {
//                 map.findOrAdd(k).putRootValue("EMPTY");
//             } else if ("ROOT_NULL".equals(v)) {
//                 // null key with a value
//                 map.put(k, map.findOrAdd(k).putRootValue("ROOT_NULL"));
//             } else {
//                 map.findOrAdd(k).putRootValue(v);
//             }
//         });
//         // when
//         String result = map.toString();
//         // then
//         assertEquals(expected, result, description);
//     }

    @Test
    void selfReferentialMapCausesStackOverflowError() {
        // given: a map that contains itself as a child
        map.put("self", map);
        // when / then
        assertThrows(StackOverflowError.class, () -> map.toString(), "A self‑referential map should cause StackOverflowError during toString()");
    }

    @Test
    void rootValueMutatesMapDuringToString_causesConcurrentModificationException() {
        // given: a root value whose toString adds a new entry to the same map
        class MutatingRoot {

            @Override
            public String toString() {
                map.put("newKey", map.findOrAdd("newKey").putRootValue("newValue"));
                return "MUTATING_ROOT";
            }
        }
        map.putRootValue(new MutatingRoot());
        // when / then
        assertThrows(ConcurrentModificationException.class, () -> map.toString(), "Mutating the map while toString iterates should raise ConcurrentModificationException");
    }

    @Test
    void nullChildMapCausesNullPointerException() {
        // given: a child entry whose value is explicitly null
        map.put("nullChild", null);
        // when / then
        assertThrows(NullPointerException.class, () -> map.toString(), "A null child map should cause NullPointerException during toString()");
    }

//     @Test
//     void veryDeepNestingCausesStackOverflowError() {
//         // given: a chain of 20 000 nested KeyMap objects
//         KeyMap<String> current = map;
//         final int depth = 20_000;
//         for (int i = 0; i < depth; i++) {
//             current = current.findOrAdd("level" + i);
//         }
//         // put a leaf value so that the recursion actually needs to unwind
//         current.putRootValue("LEAF");
//         // when / then
//         assertThrows(StackOverflowError.class, () -> map.toString(), "Very deep nesting should overflow the stack in the recursive toString implementation");
//     }
}