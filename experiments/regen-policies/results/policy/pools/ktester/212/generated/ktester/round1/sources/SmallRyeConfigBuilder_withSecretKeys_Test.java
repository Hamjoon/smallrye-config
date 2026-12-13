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
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        builder = null;
    }

    /**
     * Provides a matrix of inputs and the expected content of the internal
     * {@code secretKeys} set after a single call to {@code withSecretKeys}.
     * The description is used as the display name for each test case.
     */
    private static Stream<Arguments> secretKeysProvider() {
        return Stream.of(// basic functionality – distinct keys
        Arguments.of("Adds two distinct keys", new String[] { "api.key", "db.password" }, new HashSet<>(Arrays.asList("api.key", "db.password"))), // basic functionality – null element inside array
        Arguments.of("Accepts a null element together with a non‑null key", new String[] { null, "token" }, new HashSet<>(Arrays.asList((String) null, "token"))), // duplicate handling – duplicate strings
        Arguments.of("Deduplicates identical keys", new String[] { "api.key", "api.key" }, new HashSet<>(Collections.singletonList("api.key"))), // duplicate handling – duplicate nulls
        Arguments.of("Deduplicates multiple null entries", new String[] { null, null }, new HashSet<>(Collections.singletonList((String) null))), // case sensitivity – keys differing only by case are distinct
        Arguments.of("Treats case‑different keys as distinct", new String[] { "Key", "key" }, new HashSet<>(Arrays.asList("Key", "key"))), // mixed duplicates and nulls
        Arguments.of("Mixed duplicates and nulls are collapsed to unique entries", new String[] { "alpha", null, "alpha", "beta", null }, new HashSet<>(Arrays.asList("alpha", "beta", null))));
    }

    @Test
    void withSecretKeysShouldReturnSameBuilderInstance() {
        SmallRyeConfigBuilder returned = builder.withSecretKeys("my.secret", "another.secret");
        assertSame(builder, returned, "withSecretKeys should return the same builder instance for fluent usage");
    }

    @Test
    void withSecretKeysShouldHandleNullArgumentByThrowingNPE() {
        assertThrows(NullPointerException.class, () -> builder.withSecretKeys((String[]) null), "Passing a null array to withSecretKeys must result in NullPointerException");
    }

    @Test
    void withSecretKeysShouldAcceptEmptyArrayWithoutChangingState() {
        // Capture the builder before the call
        SmallRyeConfigBuilder before = builder;
        // Call with an empty array
        SmallRyeConfigBuilder after = builder.withSecretKeys();
        // The same instance should be returned
        assertSame(before, after, "Calling withSecretKeys with no arguments must return the same builder");
        // Build the config to ensure no unexpected exceptions are thrown
        assertDoesNotThrow(() -> builder.build(), "Building a config after calling withSecretKeys with no arguments should not throw");
    }

    /* --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private Set<String> getSecretKeysSet(SmallRyeConfigBuilder b) throws Exception {
        Field f = SmallRyeConfigBuilder.class.getDeclaredField("secretKeys");
        f.setAccessible(true);
        return (Set<String>) f.get(b);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("secretKeysProvider")
    void withSecretKeysShouldPopulateSetCorrectly(String description, String[] keys, Set<String> expected) throws Exception {
        // Act
        SmallRyeConfigBuilder returned = builder.withSecretKeys(keys);
        assertSame(builder, returned, "Method must return the same builder instance for fluent usage");
        // Assert internal state
        Set<String> actual = getSecretKeysSet(builder);
        assertEquals(expected, actual, "Secret keys set does not match expected content for case: " + description);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void withSecretKeysCumulativeAddition() throws Exception {
        // First call
        builder.withSecretKeys("first", "second");
        // Second call adds a duplicate and a new key
        builder.withSecretKeys("second", "third");
        Set<String> expected = new HashSet<>(Arrays.asList("first", "second", "third"));
        Set<String> actual = getSecretKeysSet(builder);
        assertEquals(expected, actual, "Secret keys should be cumulative without duplicates after multiple calls");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void withSecretKeysLargeInput() throws Exception {
        // Build an array of 100 distinct keys: k0 .. k99
        String[] manyKeys = new String[100];
        Set<String> expected = new HashSet<>(100);
        for (int i = 0; i < 100; i++) {
            manyKeys[i] = "k" + i;
            expected.add(manyKeys[i]);
        }
        SmallRyeConfigBuilder returned = builder.withSecretKeys(manyKeys);
        assertSame(builder, returned, "Builder instance must be returned even for large input");
        Set<String> actual = getSecretKeysSet(builder);
        assertEquals(expected, actual, "All 100 keys should be present in the secretKeys set");
    }
}
