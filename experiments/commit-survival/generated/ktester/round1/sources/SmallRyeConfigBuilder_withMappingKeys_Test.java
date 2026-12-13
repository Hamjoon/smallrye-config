package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withMappingKeys_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test case
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
        builder = null;
    }

    @Test
    void withMappingKeysShouldReturnSameBuilderInstance() {
        Set<String> keys = new HashSet<>();
        keys.add("my.key");
        keys.add("another.key");
        SmallRyeConfigBuilder result = builder.withMappingKeys(keys);
        // The method is fluent – it must return the same builder instance
        assertSame(builder, result, "withMappingKeys should return the same builder instance");
    }

    @Test
    void withMappingKeysAcceptsEmptySet() {
        Set<String> empty = Collections.emptySet();
        SmallRyeConfigBuilder result = builder.withMappingKeys(empty);
        // Should still return the builder itself
        assertSame(builder, result, "withMappingKeys should return the same builder for empty set");
        // Internal mapping keys must be an empty set
        Set<String> internal = getInternalMappingKeys(builder);
        assertTrue(internal.isEmpty(), "Internal mapping keys should be empty after passing empty set");
    }

    @Test
    void withMappingKeysDoesNotAlterOtherBuilderState() {
        // Set some initial state using another public method
        builder.withDefaultValue("initial.key", "initialValue");
        Set<String> keys = Set.of("key1", "key2");
        builder.withMappingKeys(keys);
        // The previously set default value must still be present
        assertEquals("initialValue", builder.getDefaultValues().get("initial.key"), "Existing configuration should remain unchanged after withMappingKeys");
    }

    /**
     * Helper that extracts the internal mapping keys from the builder's
     * {@link ConfigMappingProvider.Builder} using reflection.
     *
     * @param b the {@link SmallRyeConfigBuilder} under test
     * @return the set of keys stored inside the mappings builder (may be empty)
     */
    @SuppressWarnings("unchecked")
    private static Set<String> getInternalMappingKeys(SmallRyeConfigBuilder b) {
        try {
            // Obtain the ConfigMappingProvider.Builder instance
            Object mappingsBuilder = b.getMappingsBuilder();
            // The builder likely has a private field named "keys"
            Field keysField = mappingsBuilder.getClass().getDeclaredField("keys");
            keysField.setAccessible(true);
            Object value = keysField.get(mappingsBuilder);
            return value == null ? Collections.emptySet() : (Set<String>) value;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access internal mapping keys via reflection: " + e);
            // unreachable
            return Collections.emptySet();
        }
    }

    @Test
    void withMappingKeys_nullSet_throwsNullPointerException() {
        // Passing a null Set must result in NPE (the underlying builder validates the argument)
        assertThrows(NullPointerException.class, () -> builder.withMappingKeys(null), "withMappingKeys(null) should throw NullPointerException");
    }

    @Test
    void withMappingKeys_singletonSet_storesKey() {
        Set<String> singleton = Set.of("my.mapping.key");
        SmallRyeConfigBuilder result = builder.withMappingKeys(singleton);
        assertSame(builder, result, "withMappingKeys should return the same builder for singleton set");
        Set<String> internal = getInternalMappingKeys(builder);
        assertEquals(singleton, internal, "Internal mapping keys should contain exactly the singleton key");
    }

    @Test
    void withMappingKeys_multipleKeys_storesAllKeys() {
        Set<String> many = Set.of("key.one", "key.two", "key.three");
        SmallRyeConfigBuilder result = builder.withMappingKeys(many);
        assertSame(builder, result, "withMappingKeys should return the same builder for multiple keys");
        Set<String> internal = getInternalMappingKeys(builder);
        assertEquals(many, internal, "Internal mapping keys should contain exactly the supplied keys");
    }

    @Test
    void withMappingKeys_duplicateKeys_behaviour() {
        // Although a Set cannot contain duplicates, we simulate the situation by creating a list with duplicates
        // and converting it to a Set – the resulting Set will naturally contain only unique elements.
        List<String> listWithDup = Arrays.asList("dup.key", "dup.key", "unique.key");
        // preserves insertion order for readability
        Set<String> keys = new LinkedHashSet<>(listWithDup);
        SmallRyeConfigBuilder result = builder.withMappingKeys(keys);
        assertSame(builder, result, "withMappingKeys should return the same builder for duplicate entries");
        Set<String> internal = getInternalMappingKeys(builder);
        Set<String> expected = Set.of("dup.key", "unique.key");
        assertEquals(expected, internal, "Internal mapping keys should contain only unique keys");
    }

    @Test
    void withMappingKeys_chainability_overwritesPreviousKeys() {
        Set<String> first = Set.of("first.key");
        Set<String> second = Set.of("second.key", "another.key");
        // First call
        SmallRyeConfigBuilder r1 = builder.withMappingKeys(first);
        assertSame(builder, r1, "First call should return the same builder");
        // Second call – should overwrite the previous set
        SmallRyeConfigBuilder r2 = builder.withMappingKeys(second);
        assertSame(builder, r2, "Second call should also return the same builder");
        Set<String> internal = getInternalMappingKeys(builder);
        assertEquals(second, internal, "After second call, internal mapping keys must equal the second set");
    }

    @Test
    void withMappingKeys_setWithNullElement_throwsNullPointerException() {
        // Build a Set that contains a null element
        Set<String> setWithNull = new HashSet<>();
        setWithNull.add(null);
        setWithNull.add("valid.key");
        assertThrows(NullPointerException.class, () -> builder.withMappingKeys(setWithNull), "withMappingKeys should throw NullPointerException when the set contains a null element");
    }
}
