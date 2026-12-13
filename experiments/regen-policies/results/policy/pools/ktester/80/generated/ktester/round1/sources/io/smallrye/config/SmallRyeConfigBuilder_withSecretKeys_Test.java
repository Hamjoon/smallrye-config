package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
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
     * Helper that uses reflection to read the private {@code secretKeys} field.
     */
    private static Set<String> getSecretKeys(SmallRyeConfigBuilder b) {
        try {
            Field f = SmallRyeConfigBuilder.class.getDeclaredField("secretKeys");
            f.setAccessible(true);
            // The field is a Set<String>
            @SuppressWarnings("unchecked")
            Set<String> set = (Set<String>) f.get(b);
            return set == null ? Collections.emptySet() : set;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to access secretKeys field via reflection", e);
        }
    }

    /**
     * Supplies test data for {@link #testWithSecretKeysAddsAndDeduplicates}.
     * Each argument consists of:
     *   - the var‑args array passed to {@code withSecretKeys}
     *   - the expected content of the internal {@code secretKeys} set after the call
     */
    private static Stream<Arguments> provideKeysForAddition() {
        return Stream.of(// Normal, non‑empty array – order is irrelevant
        Arguments.of(new String[] { "db.password", "api.key" }, new HashSet<>(Arrays.asList("db.password", "api.key"))), // Duplicate keys – Set should eliminate the duplicate
        Arguments.of(new String[] { "token", "token", "session.id" }, new HashSet<>(Arrays.asList("token", "session.id"))));
    }

    @Test
    @DisplayName("withSecretKeys returns the same builder instance (fluent API)")
    void testWithSecretKeysReturnsBuilder() {
        SmallRyeConfigBuilder returned = builder.withSecretKeys("key1", "key2");
        assertSame(builder, returned, "withSecretKeys should return the same builder instance for chaining");
    }

    @Test
    @DisplayName("withSecretKeys can be called multiple times and still returns the same instance")
    void testWithSecretKeysMultipleCallsChain() {
        SmallRyeConfigBuilder afterFirst = builder.withSecretKeys("first");
        SmallRyeConfigBuilder afterSecond = afterFirst.withSecretKeys("second", "third");
        assertSame(builder, afterFirst, "First call should return the original builder");
        assertSame(builder, afterSecond, "Second call should also return the original builder");
    }

    @Test
    @DisplayName("withSecretKeys throws NullPointerException when null array is passed")
    void testWithSecretKeysNullArray() {
        assertThrows(NullPointerException.class, () -> builder.withSecretKeys((String[]) null), "Passing a null array should result in NullPointerException");
    }

    @Test
    @DisplayName("withSecretKeys accepts empty array without altering builder")
    void testWithSecretKeysEmptyArray() {
        SmallRyeConfigBuilder returned = builder.withSecretKeys();
        assertSame(builder, returned, "Empty call should still return the same builder instance");
        // No exception means the method handled the empty input gracefully
    }

    /**
     * Parameterized test that verifies normal addition of keys and deduplication.
     */
    @ParameterizedTest(name = "[{index}] keys={0}")
    @MethodSource("provideKeysForAddition")
    @DisplayName("withSecretKeys adds supplied keys and deduplicates duplicates")
    void testWithSecretKeysAddsAndDeduplicates(String[] inputKeys, Set<String> expectedSet) {
        // Act
        builder.withSecretKeys(inputKeys);
        // Assert
        Set<String> actual = getSecretKeys(builder);
        assertEquals(expectedSet, actual, () -> "Expected secretKeys set to be " + expectedSet + " but was " + actual);
    }

    @Test
    @DisplayName("withSecretKeys called with an empty array leaves the secretKeys set unchanged")
    void testWithSecretKeysEmptyArrayDoesNotModifySet() {
        // Pre‑condition: the set is empty
        assertTrue(getSecretKeys(builder).isEmpty(), "Pre‑condition failed: secretKeys should start empty");
        // Act
        // empty var‑args
        builder.withSecretKeys();
        // Assert – still empty
        assertTrue(getSecretKeys(builder).isEmpty(), "Calling withSecretKeys with an empty array should not modify the secretKeys set");
    }

    @Test
    @DisplayName("Fluent chaining after adding a key preserves previously added secret keys")
    void testFluentChainingAfterAddingKey() {
        // Add a secret key and immediately chain another builder method
        builder.withSecretKeys("key1").withDefaultValue("some.prop", "someValue");
        // Verify that the secret key is still present
        Set<String> secretKeys = getSecretKeys(builder);
        assertEquals(Set.of("key1"), secretKeys, "Secret key added before chaining must still be present after further builder calls");
    }
}