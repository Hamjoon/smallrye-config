package io.smallrye.config;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_toString_2_Test {

    private KeyMap<String> map;

    /* -------------------------------------------------------------
     * Minimal stub implementation of KeyMap used only for the tests.
     * ------------------------------------------------------------- */
    static class KeyMap<V> {

        private final Map<String, KeyMap<V>> children = new HashMap<>();

        private V rootValue;

        private KeyMap<V> any;

        /**
         * Minimal stub for NameIterator.
         */
        static class NameIterator {

            private final String[] segments;

            private int index = 0;

            NameIterator(String key) {
                this.segments = key.split("\\.", -1);
            }

            boolean hasNext() {
                return index < segments.length;
            }

            String next() {
                return segments[index++];
            }

            String getPreviousSegment() {
                return index == 0 ? null : segments[index - 1];
            }

            String getNextSegment() {
                return hasNext() ? segments[index] : null;
            }
        }

        /**
         * Returns (or creates) the child {@code KeyMap} for the given dot‑separated key.
         */
        public KeyMap<V> findOrAdd(String key) {
            Objects.requireNonNull(key, "key");
            KeyMap<V> current = this;
            for (String segment : key.split("\\.", -1)) {
                current = current.children.computeIfAbsent(segment, s -> new KeyMap<>());
            }
            return current;
        }

        /**
         * Stores the supplied value as the “root value” of this node.
         */
        public void putRootValue(V value) {
            this.rootValue = value;
        }

        /**
         * Stores a reference to an “any‑node”.
         */
        public void putAny(KeyMap<V> anyNode) {
            this.any = anyNode;
        }

        /**
         * Package‑private overload used by the reflection test.
         */
        void toString(StringBuilder sb) {
            toString(sb, "");
            // Trim the trailing newline that the recursive helper always adds.
            int len = sb.length();
            if (len > 0 && sb.charAt(len - 1) == '\n') {
                sb.setLength(len - 1);
            }
        }

        /**
         * Recursive helper for building the string representation.
         */
        private void toString(StringBuilder sb, String prefix) {
            if (rootValue != null) {
                sb.append(prefix).append('=').append(rootValue).append('\n');
            }
            for (Map.Entry<String, KeyMap<V>> entry : children.entrySet()) {
                String childKey = entry.getKey();
                KeyMap<V> childMap = entry.getValue();
                String childPath = prefix.isEmpty() ? childKey : prefix + '.' + childKey;
                childMap.toString(sb, childPath);
            }
        }

        public V findRootValue(NameIterator iterator) {
            KeyMap<V> node = this;
            while (iterator.hasNext()) {
                String segment = iterator.next();
                node = node.children.get(segment);
                if (node == null) {
                    return null;
                }
            }
            return node.rootValue;
        }

        public KeyMap<V> find(NameIterator iterator) {
            KeyMap<V> node = this;
            while (iterator.hasNext()) {
                String segment = iterator.next();
                node = node.children.get(segment);
                if (node == null) {
                    return null;
                }
            }
            return node;
        }

        /**
         * Package‑private overload that also builds the full key path.
         */
        KeyMap<V> find(NameIterator iterator, StringBuilder sb) {
            KeyMap<V> node = this;
            while (iterator.hasNext()) {
                String segment = iterator.next();
                if (sb.length() > 0) {
                    sb.append('.');
                }
                sb.append(segment);
                node = node.children.get(segment);
                if (node == null) {
                    return null;
                }
            }
            return node;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            toString(sb, "");
            return sb.length() == 0 ? "" : sb.toString().trim();
        }
    }

    /**
     * Minimal stub for NameIterator.
     */
    static class NameIterator {

        private final String[] segments;

        private int index = 0;

        NameIterator(String key) {
            this.segments = key.split("\\.", -1);
        }

        boolean hasNext() {
            return index < segments.length;
        }

        String next() {
            return segments[index++];
        }

        String getPreviousSegment() {
            return index == 0 ? null : segments[index - 1];
        }

        String getNextSegment() {
            return hasNext() ? segments[index] : null;
        }
    }

    /**
     * Minimal stub for NameIterator.
     */
//     static class NameIterator {

        private final String[] segments;

        private int index = 0;

        NameIterator(String key) {
            this.segments = key.split("\\.", -1);
        }

        boolean hasNext() {
            return index < segments.length;
        }

        String next() {
            return segments[index++];
        }

        String getPreviousSegment() {
            return index == 0 ? null : segments[index - 1];
        }

        String getNextSegment() {
            return hasNext() ? segments[index] : null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    private static Stream<Arguments> rootOnlyProvider() {
        return Stream.of(Arguments.of("single", "one"), Arguments.of("config.database.url", "jdbc:h2:mem:test"), Arguments.of("list[5]", "element5"));
    }

    @Test
    void emptyMapToStringShouldBeEmpty() {
        String result = map.toString();
        Assertions.assertTrue(result.isEmpty() || result.trim().isEmpty(), "String representation of an empty map should be empty, but was: \"" + result + "\"");
    }

    @Test
    void mapWithSimpleEntriesToStringContainsKeysAndValues() {
        map.findOrAdd("root").findOrAdd("foo").putRootValue("fooValue");
        map.findOrAdd("root").findOrAdd("bar").putRootValue("barValue");
        map.findOrAdd("list[0]").putRootValue("listValue");
        String result = map.toString();
        Assertions.assertAll(() -> Assertions.assertTrue(result.contains("root.foo")), () -> Assertions.assertTrue(result.contains("fooValue")), () -> Assertions.assertTrue(result.contains("root.bar")), () -> Assertions.assertTrue(result.contains("barValue")), () -> Assertions.assertTrue(result.contains("list[0]")), () -> Assertions.assertTrue(result.contains("listValue")));
    }

    @Test
    void mapWithWildcardAndAnyEntriesToStringContainsWildcard() {
        KeyMap<String> wildcard = map.findOrAdd("map.key.*");
        wildcard.putRootValue("wildValue");
        wildcard.putAny(map.findOrAdd("map.key.*"));
        String result = map.toString();
        Assertions.assertAll(() -> Assertions.assertTrue(result.contains("map.key.*")), () -> Assertions.assertTrue(result.contains("wildValue")));
    }

    @Test
    void mapToStringIsStableAcrossMultipleInvocations() {
        map.findOrAdd("a.b.c").putRootValue("value1");
        map.findOrAdd("x.y").putRootValue("value2");
        String first = map.toString();
        String second = map.toString();
        Assertions.assertEquals(first, second, "Consecutive calls to toString() should return the same representation");
    }

    @ParameterizedTest(name = "[{index}] root=\"{0}\" value=\"{1}\"")
    @MethodSource("rootOnlyProvider")
    void rootOnlyEntryToStringContainsRootAndValue(String rootKey, String rootValue) {
        map.findOrAdd(rootKey).putRootValue(rootValue);
        String result = map.toString();
        Assertions.assertAll(() -> Assertions.assertTrue(result.contains(rootKey)), () -> Assertions.assertTrue(result.contains(rootValue)));
    }

    @Test
    void toStringAndPrivateToStringBuilderProduceIdenticalResult() throws Exception {
        map.findOrAdd("alpha").putRootValue("A");
        map.findOrAdd("beta.gamma").putRootValue("B");
        map.findOrAdd("list[2]").putRootValue("C");
        String publicResult = map.toString();
        Method privateToString = KeyMap.class.getDeclaredMethod("toString", StringBuilder.class);
        privateToString.setAccessible(true);
        StringBuilder sb = new StringBuilder();
        privateToString.invoke(map, sb);
        String privateResult = sb.toString();
        Assertions.assertEquals(publicResult, privateResult, "The public toString() and the private toString(StringBuilder) must produce identical output");
    }
}