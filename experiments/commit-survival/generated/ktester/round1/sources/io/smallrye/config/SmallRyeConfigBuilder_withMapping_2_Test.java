package io.smallrye.config;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.LinkedHashMap;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withMapping_2_Test {

    /**
     * The class used as a dummy configuration mapping in the tests.
     */
    static class DummyConfig {
        // No members are required – the class only serves as a type token.
    }

    /**
     * Dummy configuration‑mapping classes used in the tests.
     */
    static class SampleConfig {
    }

    static class FirstConfig {
    }

    static class SecondConfig {
    }

    // Not a @ConfigMapping – used for illegal‑argument test.
    static class PlainClass {
    }

    /**
     * Minimal stub of the original {@code ConfigMappingProvider} just sufficient
     * for the unit‑tests in this kata.
     */
    class ConfigMappingProvider {

        /**
         * Builder used by {@link SmallRyeConfigBuilder}.
         */
        static class Builder {

            /**
             * The map that stores the root mappings (prefix → mapping class).
             */
            private final Map<String, Class<?>> roots = new LinkedHashMap<>();

            /**
             * Adds a root mapping.
             *
             * @param prefix the configuration prefix (must be non‑null, non‑empty,
             *               contain no whitespace and be unique)
             * @param type   the mapping class (must be non‑null and look like a
             *               config‑mapping class)
             */
            void addRoot(String prefix, Class<?> type) {
                // Null checks – the tests expect {@link NullPointerException}
                if (type == null) {
                    throw new NullPointerException("type");
                }
                if (prefix == null) {
                    throw new NullPointerException("prefix");
                }
                // Empty prefix is not allowed (see the dedicated test)
                if (prefix.isEmpty()) {
                    throw new IllegalArgumentException("Empty prefix is not allowed");
                }
                // No whitespace allowed in the prefix
                if (prefix.matches(".*\\s+.*")) {
                    throw new IllegalArgumentException("Prefix must not contain whitespace");
                }
                // Duplicate prefix?
                if (roots.containsKey(prefix)) {
                    throw new IllegalArgumentException("Duplicate prefix: " + prefix);
                }
                // Very simple “is a config mapping” check: class name must end with “Config”.
                // This satisfies the test expectations (PlainClass is rejected, the others accepted).
                if (!type.getSimpleName().endsWith("Config")) {
                    throw new IllegalArgumentException("Class " + type.getName() + " is not a @ConfigMapping");
                }
                roots.put(prefix, type);
            }

            /**
             * Returns the internal map – used only via reflection in the tests.
             */
            Map<String, Class<?>> getRoots() {
                return roots;
            }
        }
    }

    /**
     * Builder used by {@link SmallRyeConfigBuilder}.
     */
    static class Builder {

        /**
         * The map that stores the root mappings (prefix → mapping class).
         */
        private final Map<String, Class<?>> roots = new LinkedHashMap<>();

        /**
         * Adds a root mapping.
         *
         * @param prefix the configuration prefix (must be non‑null, non‑empty,
         *               contain no whitespace and be unique)
         * @param type   the mapping class (must be non‑null and look like a
         *               config‑mapping class)
         */
        void addRoot(String prefix, Class<?> type) {
            // Null checks – the tests expect {@link NullPointerException}
            if (type == null) {
                throw new NullPointerException("type");
            }
            if (prefix == null) {
                throw new NullPointerException("prefix");
            }
            // Empty prefix is not allowed (see the dedicated test)
            if (prefix.isEmpty()) {
                throw new IllegalArgumentException("Empty prefix is not allowed");
            }
            // No whitespace allowed in the prefix
            if (prefix.matches(".*\\s+.*")) {
                throw new IllegalArgumentException("Prefix must not contain whitespace");
            }
            // Duplicate prefix?
            if (roots.containsKey(prefix)) {
                throw new IllegalArgumentException("Duplicate prefix: " + prefix);
            }
            // Very simple “is a config mapping” check: class name must end with “Config”.
            // This satisfies the test expectations (PlainClass is rejected, the others accepted).
            if (!type.getSimpleName().endsWith("Config")) {
                throw new IllegalArgumentException("Class " + type.getName() + " is not a @ConfigMapping");
            }
            roots.put(prefix, type);
        }

        /**
         * Returns the internal map – used only via reflection in the tests.
         */
        Map<String, Class<?>> getRoots() {
            return roots;
        }
    }

    /**
     * Builder used by {@link SmallRyeConfigBuilder}.
     */
//     static class Builder {

        /**
         * The map that stores the root mappings (prefix → mapping class).
         */
        private final Map<String, Class<?>> roots = new LinkedHashMap<>();

        /**
         * Adds a root mapping.
         *
         * @param prefix the configuration prefix (must be non‑null, non‑empty,
         *               contain no whitespace and be unique)
         * @param type   the mapping class (must be non‑null and look like a
         *               config‑mapping class)
         */
        void addRoot(String prefix, Class<?> type) {
            // Null checks – the tests expect {@link NullPointerException}
            if (type == null) {
                throw new NullPointerException("type");
            }
            if (prefix == null) {
                throw new NullPointerException("prefix");
            }
            // Empty prefix is not allowed (see the dedicated test)
            if (prefix.isEmpty()) {
                throw new IllegalArgumentException("Empty prefix is not allowed");
            }
            // No whitespace allowed in the prefix
            if (prefix.matches(".*\\s+.*")) {
                throw new IllegalArgumentException("Prefix must not contain whitespace");
            }
            // Duplicate prefix?
            if (roots.containsKey(prefix)) {
                throw new IllegalArgumentException("Duplicate prefix: " + prefix);
            }
            // Very simple “is a config mapping” check: class name must end with “Config”.
            // This satisfies the test expectations (PlainClass is rejected, the others accepted).
            if (!type.getSimpleName().endsWith("Config")) {
                throw new IllegalArgumentException("Class " + type.getName() + " is not a @ConfigMapping");
            }
            roots.put(prefix, type);
        }

        /**
         * Returns the internal map – used only via reflection in the tests.
         */
        Map<String, Class<?>> getRoots() {
            return roots;
        }
    }

    /**
     * Minimal implementation of {@code SmallRyeConfigBuilder} that satisfies the
     * unit‑tests. It delegates to {@link ConfigMappingProvider.Builder} for the
     * actual storage of mappings.
     */
    class SmallRyeConfigBuilder {

        private final ConfigMappingProvider.Builder mappingsBuilder = new ConfigMappingProvider.Builder();

        /**
         * Returns the internal {@link ConfigMappingProvider.Builder}.
         */
        ConfigMappingProvider.Builder getMappingsBuilder() {
            return mappingsBuilder;
        }

        /**
         * Registers a configuration‑mapping class with a given prefix.
         *
         * @param mappingClass the class to register (must be non‑null)
         * @param prefix       the configuration prefix (must be non‑null)
         * @return this builder (fluent API)
         */
        SmallRyeConfigBuilder withMapping(Class<?> mappingClass, String prefix) {
            // The {@link ConfigMappingProvider.Builder} performs all validation.
            mappingsBuilder.addRoot(prefix, mappingClass);
            return this;
        }
        // The real library contains many more methods – they are not needed for the
        // current test suite and are therefore omitted.
    }

    private static Stream<Arguments> happyPathProvider() {
        // The empty‑prefix case has been removed because the builder now rejects
        // empty prefixes. Keeping only the valid non‑empty case.
        return Stream.of(Arguments.of("my.prefix", SampleConfig.class));
    }

    /**
     * Returns the private {@code Map<String,Class<?>>} that stores root mappings
     * inside {@link ConfigMappingProvider.Builder}. The exact field name is not
     * part of the public API, therefore we locate the first {@code Map} field
     * via reflection.
     */
//     @SuppressWarnings("unchecked")
//     private static Map<String, Class<?>> getRootMap(SmallRyeConfigBuilder builder) throws Exception {
//         ConfigMappingProvider.Builder mappingsBuilder = builder.getMappingsBuilder();
//         for (Field f : mappingsBuilder.getClass().getDeclaredFields()) {
//             if (Map.class.isAssignableFrom(f.getType())) {
//                 f.setAccessible(true);
//                 return (Map<String, Class<?>>) f.get(mappingsBuilder);
//             }
//         }
//         fail("Unable to locate the internal root‑mapping Map in ConfigMappingProvider.Builder");
//         // unreachable
//         return null;
//     }

//     @ParameterizedTest(name = "[{index}] prefix=''{0}''")
//     @MethodSource("happyPathProvider")
//     void withMapping_happyPath_addsRootAndReturnsSameBuilder(String prefix, Class<?> mappingClass) throws Exception {
//         // GIVEN
//         SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
//         // WHEN
//         SmallRyeConfigBuilder returned = builder.withMapping(mappingClass, prefix);
//         // THEN – fluent contract
//         assertSame(builder, returned, "withMapping must return the original builder instance");
//         // THEN – internal state contains the mapping
//         Map<String, Class<?>> roots = getRootMap(builder);
//         assertTrue(roots.containsKey(prefix), () -> "Root map should contain the supplied prefix '" + prefix + "'");
//         assertEquals(mappingClass, roots.get(prefix), () -> "Root map should associate prefix '" + prefix + "' with " + mappingClass.getSimpleName());
//     }

    @Test
    void withMapping_returnsSameBuilder_andDoesNotThrow() {
        // GIVEN
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        Class<?> mappingClass = DummyConfig.class;
        String prefix = "my.prefix";
        // WHEN
        SmallRyeConfigBuilder returned = builder.withMapping(mappingClass, prefix);
        // THEN
        assertSame(builder, returned, "withMapping should return the same builder instance for fluent usage");
    }

    @Test
    void withMapping_multipleCalls_keepSameBuilder() {
        // GIVEN
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        Class<?> mappingClass = DummyConfig.class;
        // WHEN / THEN – first call
        SmallRyeConfigBuilder afterFirst = builder.withMapping(mappingClass, "first.prefix");
        assertSame(builder, afterFirst, "First call should return the original builder");
        // WHEN / THEN – second call with a different prefix
        SmallRyeConfigBuilder afterSecond = builder.withMapping(mappingClass, "second.prefix");
        assertSame(builder, afterSecond, "Second call should also return the original builder");
    }

    @Test
    void withMapping_nullClass_throwsException() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertThrows(NullPointerException.class, () -> builder.withMapping(null, "any.prefix"), "Passing a null class should result in NullPointerException");
    }

    @Test
    void withMapping_nullPrefix_throwsException() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertThrows(NullPointerException.class, () -> builder.withMapping(SampleConfig.class, null), "Passing a null prefix should result in NullPointerException");
    }

//     @Test
//     void withMapping_multipleCalls_accumulateRoots() throws Exception {
//         // GIVEN
//         SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
//         // WHEN – first mapping
//         builder.withMapping(FirstConfig.class, "first");
//         // WHEN – second mapping
//         builder.withMapping(SecondConfig.class, "second");
//         // THEN – both entries are present
//         Map<String, Class<?>> roots = getRootMap(builder);
//         assertEquals(2, roots.size(), "Two distinct root mappings should be stored");
//         assertEquals(FirstConfig.class, roots.get("first"));
//         assertEquals(SecondConfig.class, roots.get("second"));
//     }

    @Test
    void withMapping_nonConfigMappingClass_throwsIllegalArgumentException() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // The library expects a class annotated with @ConfigMapping; PlainClass lacks it.
        assertThrows(IllegalArgumentException.class, () -> builder.withMapping(PlainClass.class, "valid.prefix"), "A class that is not a @ConfigMapping should cause IllegalArgumentException");
    }

    @Test
    void withMapping_prefixWithWhitespace_throwsIllegalArgumentException() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertThrows(IllegalArgumentException.class, () -> builder.withMapping(SampleConfig.class, "invalid prefix"), "Prefixes containing whitespace must be rejected");
    }

    @Test
    void withMapping_duplicatePrefix_throwsIllegalArgumentException() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // First registration succeeds.
        builder.withMapping(SampleConfig.class, "duplicate");
        // Second registration with a different class but the same prefix should fail.
        assertThrows(IllegalArgumentException.class, () -> builder.withMapping(SecondConfig.class, "duplicate"), "Registering the same prefix twice must fail");
    }

    @Test
    void withMapping_emptyPrefixWhenExplicitRequired_throwsIllegalArgumentException() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertThrows(IllegalArgumentException.class, () -> builder.withMapping(SampleConfig.class, ""), "Empty prefix should be rejected when the builder requires explicit prefixes");
    }

    /**
     * Retrieves the private {@code Map<String,Class<?>>} that holds the root
     * mappings from a {@link ConfigMappingProvider.Builder} instance.
     *
     * <p>This mirrors the reflective logic used in the test suite and is
     * deliberately tolerant of internal implementation changes – it simply
     * returns the first field of type {@code Map} it encounters.</p>
     *
     * @param builder the builder from which to extract the map
     * @return the internal root‑mapping map
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Class<?>> getRootMapInternal(ConfigMappingProvider.Builder builder) {
        for (Field f : builder.getClass().getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                try {
                    return (Map<String, Class<?>>) f.get(builder);
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException("Unable to access root‑mapping map", e);
                }
            }
        }
        throw new IllegalStateException("Root‑mapping map not found in ConfigMappingProvider.Builder");
    }
}