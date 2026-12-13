package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

class SmallRyeConfigBuilder_withSecretKeys_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
        builder = null;
    }

    /**
     * Provides a stream of arguments for normal (non‑exception) scenarios.
     * Each argument consists of:
     *   - the input array passed to {@code withSecretKeys}
     *   - the expected content of the private {@code secretKeys} set after the call
     */
    private static Stream<Arguments> secretKeysProvider() {
        // 1. Two distinct keys
        Set<String> set1 = new HashSet<>(Arrays.asList("apiKey", "dbPassword"));
        // 2. Duplicate keys – set should contain only one entry
        Set<String> set2 = new HashSet<>(Collections.singletonList("duplicateKey"));
        // 3. Empty array – set stays empty
        Set<String> set3 = Collections.emptySet();
        // 4. Array with null and empty string – HashSet permits a single null
        Set<String> set4 = new HashSet<>(Arrays.asList("validKey", "", null));
        // 5. Single key
        Set<String> set5 = new HashSet<>(Collections.singletonList("singleKey"));
        // 6. First call with two keys
        Set<String> set6 = new HashSet<>(Arrays.asList("a", "b"));
        // 7. Second call adds new key and duplicate of existing one
        Set<String> set7 = new HashSet<>(Arrays.asList("a", "b", "c"));
        // 8. Keys with whitespace / control characters / symbols
        Set<String> set8 = new HashSet<>(Arrays.asList(" key ", "\t", "\n", "!@#$%^&*()"));
        // 9. Large set of 1000 distinct keys
        Set<String> set9 = new HashSet<>();
        String[] largeArray = new String[1000];
        for (int i = 0; i < 1000; i++) {
            String key = "key" + i;
            largeArray[i] = key;
            set9.add(key);
        }
        // 10. Array consisting solely of null values – only one null kept
        Set<String> set10 = new HashSet<>(Collections.singletonList(null));
        // 11. Case‑sensitive keys
        Set<String> set11 = new HashSet<>(Arrays.asList("Key", "key"));
        // 12. Mutability test – we will reuse the same array later
        Set<String> set12 = new HashSet<>(Collections.singletonList("temp"));
        return Stream.of(Arguments.of(new String[] { "apiKey", "dbPassword" }, set1), Arguments.of(new String[] { "duplicateKey", "duplicateKey" }, set2), Arguments.of(new String[] {}, set3), Arguments.of(new String[] { "validKey", "", null }, set4), Arguments.of(new String[] { "singleKey" }, set5), Arguments.of(new String[] { "a", "b" }, set6), // The second invocation will be handled in a dedicated test method (see below)
        Arguments.of(new String[] { " key ", "\t", "\n", "!@#$%^&*()" }, set8), Arguments.of(largeArray, set9), Arguments.of(new String[] { null, null }, set10), Arguments.of(new String[] { "Key", "key" }, set11), Arguments.of(new String[] { "temp" }, set12));
    }

    @Test
    void withSecretKeysReturnsSameBuilderInstance() {
        SmallRyeConfigBuilder returned = builder.withSecretKeys("key1", "key2");
        assertSame(builder, returned, "withSecretKeys should return the same builder instance for fluent usage");
    }

    @Test
    void withSecretKeysAcceptsEmptyArray() {
        // Should not throw and should return the same instance
        SmallRyeConfigBuilder returned = builder.withSecretKeys();
        assertSame(builder, returned, "Calling withSecretKeys with no arguments must return the same builder");
    }

    @Test
    void withSecretKeysHandlesDuplicateKeysGracefully() {
        // Adding duplicate keys should not cause any exception; the internal set will deduplicate them.
        // We verify that the method can be called repeatedly without error.
        builder.withSecretKeys("dup", "dup");
        SmallRyeConfigBuilder returned = builder.withSecretKeys("dup");
        assertSame(builder, returned, "Method should remain chainable even when duplicate keys are supplied");
    }

    @Test
    void withSecretKeysThrowsNPEWhenArrayIsNull() {
        assertThrows(NullPointerException.class, () -> builder.withSecretKeys((String[]) null), "Passing a null array should result in NullPointerException as Stream.of(null) throws NPE");
    }

    @ParameterizedTest(name = "withSecretKeys adds expected elements: {0}")
    @MethodSource("secretKeysProvider")
    void withSecretKeysAddsExpectedElements(String[] keys, Set<String> expected) throws Exception {
        // Act
        SmallRyeConfigBuilder returned = builder.withSecretKeys(keys);
        // Assert fluent return
        assertSame(builder, returned, "withSecretKeys should return the same builder instance");
        // Access the private field via reflection
        Field secretKeysField = SmallRyeConfigBuilder.class.getDeclaredField("secretKeys");
        secretKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> actual = (Set<String>) secretKeysField.get(builder);
        // Verify content (order is irrelevant)
        assertEquals(expected, actual, () -> "Expected secretKeys set to be " + expected + " but was " + actual);
    }

    /**
     * Specific test for the scenario where {@code withSecretKeys} is called twice,
     * ensuring that the internal set accumulates values and deduplicates correctly.
     */
    @Test
    void withSecretKeysAccumulatesAcrossCalls() throws Exception {
        // First invocation
        builder.withSecretKeys("a", "b");
        // Second invocation (adds a new key and a duplicate)
        builder.withSecretKeys("b", "c");
        // Expected set after both calls
        Set<String> expected = new HashSet<>(Arrays.asList("a", "b", "c"));
        // Reflective access to the private set
        Field secretKeysField = SmallRyeConfigBuilder.class.getDeclaredField("secretKeys");
        secretKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> actual = (Set<String>) secretKeysField.get(builder);
        assertEquals(expected, actual, () -> "After two calls the secretKeys set should be " + expected + " but was " + actual);
    }

    /**
     * Verifies that the builder copies the supplied array – later modifications to the
     * original array must not affect the internal {@code secretKeys} set.
     */
    @Test
    void withSecretKeysIsImmutableToCallerArrayChanges() throws Exception {
        // Prepare a mutable array
        String[] mutable = new String[] { "temp" };
        builder.withSecretKeys(mutable);
        // Mutate the original array after the call
        mutable[0] = "changed";
        // Expected set should still contain the original value only
        Set<String> expected = new HashSet<>(Collections.singletonList("temp"));
        // Reflective access
        Field secretKeysField = SmallRyeConfigBuilder.class.getDeclaredField("secretKeys");
        secretKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> actual = (Set<String>) secretKeysField.get(builder);
        assertEquals(expected, actual, () -> "The secretKeys set should not be affected by later changes to the original array");
    }
}
