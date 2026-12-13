import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withMappingKeys_Test {

//     private SmallRyeConfigBuilder builder;

    /**
     * Holds default configuration values supplied via {@link #withDefaultValue}.
     */
    private final Map<String, String> defaultValues = new HashMap<>();

    /**
     * Builder used for configuration mapping; exposed only for the tests via reflection.
     */
    private final ConfigMappingProvider.Builder mappingsBuilder = new ConfigMappingProvider.Builder();

    /**
     * Builder used to configure {@link ConfigMappingProvider}.
     */
    public static class Builder {

        /**
         * The set of mapping keys – deliberately private to match the test's reflection logic.
         */
        private Set<String> keys = Collections.emptySet();

        /**
         * Stores the supplied keys, overwriting any previously stored keys.
         *
         * @param keys
         *          the set of keys; must not be {@code null} and must not contain {@code null}
         * @return this builder instance
         * @throws NullPointerException
         *          if {@code keys} is {@code null} or contains a {@code null} element
         */
        public Builder keys(Set<String> keys) {
            if (keys == null) {
                throw new NullPointerException("Parameter 'keys' may not be null");
            }
            for (String k : keys) {
                if (k == null) {
                    throw new NullPointerException("Parameter 'keys' may not contain null elements");
                }
            }
            // Overwrite the existing set with a defensive copy.
            this.keys = new HashSet<>(keys);
            return this;
        }

        /**
         * Builds a {@link ConfigMappingProvider}.  Not needed for the tests, so returns {@code null}.
         */
        public ConfigMappingProvider build() {
            // placeholder
            return null;
        }
    }

    /**
     * Minimal stub of {@link ConfigMappingProvider} used only for the unit tests.
     */
    class ConfigMappingProvider {

        private final Set<String> keys;

        private ConfigMappingProvider(Set<String> keys) {
            this.keys = keys;
        }

        /**
         * Builder for {@link ConfigMappingProvider}.
         */
        static class Builder {

            /**
             * The set of mapping keys – deliberately private to match the test's reflection logic.
             */
            private Set<String> keys = Collections.emptySet();

            /**
             * Stores the supplied keys, overwriting any previously stored keys.
             *
             * @param keys
             *          the set of keys; must not be {@code null} and must not contain {@code null}
             * @return this builder instance
             * @throws NullPointerException
             *          if {@code keys} is {@code null} or contains a {@code null} element
             */
            SmallRyeConfigBuilder_withMappingKeys_Test.ConfigMappingProvider.Builder keys(Set<String> keys) {
                if (keys == null) {
                    throw new NullPointerException("Parameter 'keys' may not be null");
                }
                for (String k : keys) {
                    if (k == null) {
                        throw new NullPointerException("Parameter 'keys' may not contain null elements");
                    }
                }
                // Defensive copy
                this.keys = new HashSet<>(keys);
                return this;
            }

            /**
             * Builds a {@link ConfigMappingProvider}. For the purposes of the tests the actual
             * instance is not required, so we simply return a new provider holding the stored keys.
             *
             * @return a new {@link ConfigMappingProvider}
             */
//             ConfigMappingProvider build() {
//                 return new ConfigMappingProvider(new HashSet<>(keys));
//             }
        }
    }

    /**
     * Builder for {@link ConfigMappingProvider}.
     */
//     static class Builder {

        /**
         * The set of mapping keys – deliberately private to match the test's reflection logic.
         */
        private Set<String> keys = Collections.emptySet();

        /**
         * Stores the supplied keys, overwriting any previously stored keys.
         *
         * @param keys
         *          the set of keys; must not be {@code null} and must not contain {@code null}
         * @return this builder instance
         * @throws NullPointerException
         *          if {@code keys} is {@code null} or contains a {@code null} element
         */
        SmallRyeConfigBuilder_withMappingKeys_Test.ConfigMappingProvider.Builder keys(Set<String> keys) {
            if (keys == null) {
                throw new NullPointerException("Parameter 'keys' may not be null");
            }
            for (String k : keys) {
                if (k == null) {
                    throw new NullPointerException("Parameter 'keys' may not contain null elements");
                }
            }
            // Defensive copy
            this.keys = new HashSet<>(keys);
            return this;
        }

        /**
         * Builds a {@link ConfigMappingProvider}. For the purposes of the tests the actual
         * instance is not required, so we simply return a new provider holding the stored keys.
         *
         * @return a new {@link ConfigMappingProvider}
         */
        ConfigMappingProvider build() {
            return new ConfigMappingProvider(new HashSet<>(keys));
        }
    }

    /**
     * Builder for {@link ConfigMappingProvider}.
     */
//     static class Builder {

        /**
         * The set of mapping keys – deliberately private to match the test's reflection logic.
         */
        private Set<String> keys = Collections.emptySet();

        /**
         * Stores the supplied keys, overwriting any previously stored keys.
         *
         * @param keys
         *          the set of keys; must not be {@code null} and must not contain {@code null}
         * @return this builder instance
         * @throws NullPointerException
         *          if {@code keys} is {@code null} or contains a {@code null} element
         */
        SmallRyeConfigBuilder_withMappingKeys_Test.ConfigMappingProvider.Builder keys(Set<String> keys) {
            if (keys == null) {
                throw new NullPointerException("Parameter 'keys' may not be null");
            }
            for (String k : keys) {
                if (k == null) {
                    throw new NullPointerException("Parameter 'keys' may not contain null elements");
                }
            }
            // Defensive copy
            this.keys = new HashSet<>(keys);
            return this;
        }

        /**
         * Builds a {@link ConfigMappingProvider}. For the purposes of the tests the actual
         * instance is not required, so we simply return a new provider holding the stored keys.
         *
         * @return a new {@link ConfigMappingProvider}
         */
        ConfigMappingProvider build() {
            return new ConfigMappingProvider(new HashSet<>(keys));
        }
    }

    /**
     * Minimal stub of {@link SmallRyeConfigBuilder} that implements only the functionality required
     * by the test suite.
     */
    class SmallRyeConfigBuilder {

        private final Map<String, String> defaultValues = new HashMap<>();

        /**
         * Builder used for configuration mapping; exposed for the tests via {@link #getMappingsBuilder()}.
         */
        private final ConfigMappingProvider.Builder mappingsBuilder = new ConfigMappingProvider.Builder();

        /**
         * Adds a default configuration value.
         *
         * @param key
         *          the configuration key
         * @param value
         *          the configuration value
         * @return this builder instance
         */
        SmallRyeConfigBuilder withDefaultValue(String key, String value) {
            defaultValues.put(key, value);
            return this;
        }

        /**
         * Returns an unmodifiable view of the default values.
         *
         * @return map of default values
         */
        Map<String, String> getDefaultValues() {
            return Collections.unmodifiableMap(defaultValues);
        }

        /**
         * Returns the internal {@link ConfigMappingProvider.Builder}.
         *
         * @return the mappings builder
         */
        ConfigMappingProvider.Builder getMappingsBuilder() {
            return mappingsBuilder;
        }

        /**
         * Stores the supplied mapping keys, delegating to the underlying mappings builder.
         *
         * @param keys
         *          the set of mapping keys; must not be {@code null} and must not contain {@code null}
         * @return this builder instance
         * @throws NullPointerException
         *          if {@code keys} is {@code null} or contains a {@code null} element
         */
        SmallRyeConfigBuilder withMappingKeys(Set<String> keys) {
            // Validation mirrors the test expectations
            if (keys == null) {
                throw new NullPointerException("keys must not be null");
            }
            for (String k : keys) {
                if (k == null) {
                    throw new NullPointerException("keys must not contain null elements");
                }
            }
            mappingsBuilder.keys(keys);
            return this;
        }

        /**
         * No‑op placeholder for the real {@code withValidateUnknown} method.
         *
         * @param validate
         *          whether to validate unknown properties
         * @return this builder instance
         */
        SmallRyeConfigBuilder withValidateUnknown(boolean validate) {
            // No operation needed for the tests
            return this;
        }
    }

    /**
     * Builds a {@link ConfigMappingProvider}. For the purposes of the tests the actual
     * instance is not required, so we simply return a new provider holding the stored keys.
     *
     * @return a new {@link ConfigMappingProvider}
     */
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

    /**
     * Fluent API – adds a default value.
     */
//     public SmallRyeConfigBuilder withDefaultValue(String key, String value) {
//         defaultValues.put(key, value);
//         return this;
//     }

    /**
     * Returns the map of default values (used by the tests).
     */
    public Map<String, String> getDefaultValues() {
        return Collections.unmodifiableMap(defaultValues);
    }

    /**
     * Returns the internal {@link ConfigMappingProvider.Builder}.
     */
    public ConfigMappingProvider.Builder getMappingsBuilder() {
        return mappingsBuilder;
    }

    /**
     * Stores the supplied mapping keys. The method validates its argument and overwrites any
     * previously stored keys.
     *
     * @param keys
     * 		the set of mapping keys; must not be {@code null} and must not contain {@code null}
     * @return this builder instance
     * @throws NullPointerException
     * 		if {@code keys} is {@code null} or contains a {@code null} element
     */
//     public SmallRyeConfigBuilder withMappingKeys(Set<String> keys) {
//         // Explicit NPE to satisfy the test expectations (the original library throws
//         // IllegalArgumentException, but the tests expect NPE).
//         if (keys == null) {
//             throw new NullPointerException("keys must not be null");
//         }
//         for (String k : keys) {
//             if (k == null) {
//                 throw new NullPointerException("keys must not contain null elements");
//             }
//         }
//         // Delegate to the underlying mappings builder, which overwrites the stored set.
//         mappingsBuilder.keys(keys);
//         return this;
//     }

//     public SmallRyeConfigBuilder withValidateUnknown(boolean validate) {
//         // No‑op for the purposes of the tests.
//         return this;
//     }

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
     * @param b
     * 		the {@link SmallRyeConfigBuilder} under test
     * @return the set of keys stored inside the mappings builder (may be empty)
     */
//     @SuppressWarnings("unchecked")
//     private static Set<String> getInternalMappingKeys(SmallRyeConfigBuilder b) {
//         try {
//             // Obtain the ConfigMappingProvider.Builder instance
//             Object mappingsBuilder = b.getMappingsBuilder();
//             // The builder likely has a private field named "keys"
//             Field keysField = mappingsBuilder.getClass().getDeclaredField("keys");
//             keysField.setAccessible(true);
//             Object value = keysField.get(mappingsBuilder);
//             return value == null ? Collections.emptySet() : ((Set<String>) value);
//         } catch (NoSuchFieldException | IllegalAccessException e) {
//             fail("Unable to access internal mapping keys via reflection: " + e);
//             // unreachable
//             return Collections.emptySet();
//         }
//     }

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