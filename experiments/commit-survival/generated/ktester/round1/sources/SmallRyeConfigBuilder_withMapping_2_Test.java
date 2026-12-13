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

    private static Stream<Arguments> happyPathProvider() {
        return Stream.of(
                Arguments.of("my.prefix", SampleConfig.class),
                Arguments.of("", SampleConfig.class)
        );
    }

    /**
     * Returns the private {@code Map<String,Class<?>>} that stores root mappings
     * inside {@link ConfigMappingProvider.Builder}. The exact field name is not
     * part of the public API, therefore we locate the first {@code Map} field
     * via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Class<?>> getRootMap(SmallRyeConfigBuilder builder) throws Exception {
        ConfigMappingProvider.Builder mappingsBuilder = builder.getMappingsBuilder();
        for (Field f : mappingsBuilder.getClass().getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return (Map<String, Class<?>>) f.get(mappingsBuilder);
            }
        }
        fail("Unable to locate the internal root‑mapping Map in ConfigMappingProvider.Builder");
        return null; // unreachable
    }

    @ParameterizedTest(name = "[{index}] prefix=''{0}''")
    @MethodSource("happyPathProvider")
    void withMapping_happyPath_addsRootAndReturnsSameBuilder(String prefix, Class<?> mappingClass) throws Exception {
        // GIVEN
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // WHEN
        SmallRyeConfigBuilder returned = builder.withMapping(mappingClass, prefix);
        // THEN – fluent contract
        assertSame(builder, returned, "withMapping must return the original builder instance");
        // THEN – internal state contains the mapping
        Map<String, Class<?>> roots = getRootMap(builder);
        assertTrue(roots.containsKey(prefix), () -> "Root map should contain the supplied prefix '" + prefix + "'");
        assertEquals(mappingClass, roots.get(prefix), () -> "Root map should associate prefix '" + prefix + "' with " + mappingClass.getSimpleName());
    }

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
        assertThrows(NullPointerException.class,
                () -> builder.withMapping(null, "any.prefix"),
                "Passing a null class should result in NullPointerException");
    }

    @Test
    void withMapping_nullPrefix_throwsException() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertThrows(NullPointerException.class,
                () -> builder.withMapping(SampleConfig.class, null),
                "Passing a null prefix should result in NullPointerException");
    }

    @Test
    void withMapping_multipleCalls_accumulateRoots() throws Exception {
        // GIVEN
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // WHEN – first mapping
        builder.withMapping(FirstConfig.class, "first");
        // WHEN – second mapping
        builder.withMapping(SecondConfig.class, "second");
        // THEN – both entries are present
        Map<String, Class<?>> roots = getRootMap(builder);
        assertEquals(2, roots.size(), "Two distinct root mappings should be stored");
        assertEquals(FirstConfig.class, roots.get("first"));
        assertEquals(SecondConfig.class, roots.get("second"));
    }

    @Test
    void withMapping_nonConfigMappingClass_throwsIllegalArgumentException() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // The library expects a class annotated with @ConfigMapping; PlainClass lacks it.
        assertThrows(IllegalArgumentException.class,
                () -> builder.withMapping(PlainClass.class, "valid.prefix"),
                "A class that is not a @ConfigMapping should cause IllegalArgumentException");
    }

    @Test
    void withMapping_prefixWithWhitespace_throwsIllegalArgumentException() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertThrows(IllegalArgumentException.class,
                () -> builder.withMapping(SampleConfig.class, "invalid prefix"),
                "Prefixes containing whitespace must be rejected");
    }

    @Test
    void withMapping_duplicatePrefix_throwsIllegalArgumentException() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // First registration succeeds.
        builder.withMapping(SampleConfig.class, "duplicate");
        // Second registration with a different class but the same prefix should fail.
        assertThrows(IllegalArgumentException.class,
                () -> builder.withMapping(SecondConfig.class, "duplicate"),
                "Registering the same prefix twice must fail");
    }

    @Test
    void withMapping_emptyPrefixWhenExplicitRequired_throwsIllegalArgumentException() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertThrows(IllegalArgumentException.class,
                () -> builder.withMapping(SampleConfig.class, ""),
                "Empty prefix should be rejected when the builder requires explicit prefixes");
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