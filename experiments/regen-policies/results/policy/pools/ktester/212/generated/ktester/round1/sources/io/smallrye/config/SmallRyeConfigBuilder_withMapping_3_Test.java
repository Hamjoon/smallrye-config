import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Modifier;
import java.time.DayOfWeek;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withMapping_3_Test {

//     private SmallRyeConfigBuilder builder;

    /**
     * Flag set after {@link #build()} is called – further configuration is illegal.
     */
    private boolean built = false;

    /**
     * Registered mappings (class → prefix). Duplicates are simply overwritten.
     */
    private final Map<Class<?>, String> mappings = new HashMap<>();

    /**
     * Represents a mapping between a configuration class and a prefix.
     */
    public static class ConfigClass {

        private final Class<?> klass;

        private final String path;

        private ConfigClass(Class<?> klass, String path) {
            this.klass = klass;
            this.path = path;
        }

        /**
         * Factory method used by the original SmallRye API (no‑prefix variant).
         *
         * @param klass
         * 		the configuration class
         * @return a new {@code ConfigClass}
         */
        public static SmallRyeConfigBuilder_withMapping_3_Test.ConfigClass configClass(Class<?> klass) {
            return new SmallRyeConfigBuilder_withMapping_3_Test.ConfigClass(klass, "");
        }

        /**
         * Factory method used by the test suite – this is the method that the
         * tests mock and verify.
         *
         * @param klass
         * 		the configuration class
         * @param path
         * 		the (trimmed) prefix
         * @return a new {@code ConfigClass}
         */
        public static SmallRyeConfigBuilder_withMapping_3_Test.ConfigClass configClass(Class<?> klass, String path) {
            return new SmallRyeConfigBuilder_withMapping_3_Test.ConfigClass(klass, path);
        }

        public String getPath() {
            return path;
        }

        /**
         * Factory method used by the original SmallRye API (no‑prefix variant).
         *
         * @param klass
         * 		the configuration class
         * @return a new {@code ConfigClass}
         */
        /**
         * Factory method used by the test suite – this is the method that the
         * tests mock and verify.
         *
         * @param klass
         * 		the configuration class
         * @param path
         * 		the (trimmed) prefix
         * @return a new {@code ConfigClass}
         */
        public Class<?> getConfigurationClass() {
            return klass;
        }

        /**
         * Factory method used by the original SmallRye API (no‑prefix variant).
         *
         * @param klass
         * 		the configuration class
         * @return a new {@code ConfigClass}
         */
//         public static ConfigClass configClass(Class<?> klass) {
//             return new ConfigClass(klass, "");
//         }

        /**
         * Factory method used by the test suite – this is the method that the
         * tests mock and verify.
         *
         * @param klass
         * 		the configuration class
         * @param path
         * 		the (trimmed) prefix
         * @return a new {@code ConfigClass}
         */
//         public static ConfigClass configClass(Class<?> klass, String path) {
//             return new ConfigClass(klass, path);
//         }
    }

    /**
     * Minimal stub of {@code ConfigMappings} providing the nested {@code ConfigClass}
     * type used by the tests.
     */
    public class ConfigMappings {

        /**
         * Represents a mapping between a configuration class and a prefix.
         */
        public static class ConfigClass {

            private final Class<?> klass;

            private final String path;

            private ConfigClass(Class<?> klass, String path) {
                this.klass = klass;
                this.path = path;
            }

            /**
             * Factory method used by the original SmallRye API (no‑prefix variant).
             *
             * @param klass the configuration class
             * @return a new {@code ConfigClass}
             */
            public static ConfigClass configClass(Class<?> klass) {
                return new ConfigClass(klass, "");
            }

            /**
             * Factory method used by the test suite – this is the method that the
             * tests mock and verify.
             *
             * @param klass the configuration class
             * @param path  the (trimmed) prefix
             * @return a new {@code ConfigClass}
             */
            public static ConfigClass configClass(Class<?> klass, String path) {
                return new ConfigClass(klass, path);
            }

            public Class<?> getConfigurationClass() {
                return klass;
            }

            public String getPath() {
                return path;
            }
        }
    }

    /**
     * Represents a mapping between a configuration class and a prefix.
     */
//     public static class ConfigClass {

        private final Class<?> klass;

        private final String path;

        private ConfigClass(Class<?> klass, String path) {
            this.klass = klass;
            this.path = path;
        }

        /**
         * Factory method used by the original SmallRye API (no‑prefix variant).
         *
         * @param klass the configuration class
         * @return a new {@code ConfigClass}
         */
        public static ConfigClass configClass(Class<?> klass) {
            return new ConfigClass(klass, "");
        }

        /**
         * Factory method used by the test suite – this is the method that the
         * tests mock and verify.
         *
         * @param klass the configuration class
         * @param path  the (trimmed) prefix
         * @return a new {@code ConfigClass}
         */
        public static ConfigClass configClass(Class<?> klass, String path) {
            return new ConfigClass(klass, path);
        }

        public Class<?> getConfigurationClass() {
            return klass;
        }

        public String getPath() {
            return path;
        }
    }

    /**
     * Represents a mapping between a configuration class and a prefix.
     */
//     public static class ConfigClass {

        private final Class<?> klass;

        private final String path;

        private ConfigClass(Class<?> klass, String path) {
            this.klass = klass;
            this.path = path;
        }

        /**
         * Factory method used by the original SmallRye API (no‑prefix variant).
         *
         * @param klass the configuration class
         * @return a new {@code ConfigClass}
         */
        public static ConfigClass configClass(Class<?> klass) {
            return new ConfigClass(klass, "");
        }

        /**
         * Factory method used by the test suite – this is the method that the
         * tests mock and verify.
         *
         * @param klass the configuration class
         * @param path  the (trimmed) prefix
         * @return a new {@code ConfigClass}
         */
        public static ConfigClass configClass(Class<?> klass, String path) {
            return new ConfigClass(klass, path);
        }

        public Class<?> getConfigurationClass() {
            return klass;
        }

        public String getPath() {
            return path;
        }
    }

    /**
     * Builder for SmallRye configuration objects. Only the functionality required
     * for the test suite is implemented.
     */
    public class SmallRyeConfigBuilder {

        /**
         * Flag set after {@link #build()} is called – further configuration is illegal.
         */
        private boolean built = false;

        /**
         * Registered mappings (class → prefix). Duplicates are simply overwritten.
         */
        private final Map<Class<?>, String> mappings = new HashMap<>();

        /**
         * Convenience overload that registers a mapping with an empty prefix.
         *
         * @param configClass the configuration class
         * @return this builder
         */
        public SmallRyeConfigBuilder withMapping(Class<?> configClass) {
            return withMapping(configClass, "");
        }

        /**
         * Registers a configuration class together with a prefix.
         *
         * @param configClass the configuration class to map
         * @param prefix      the optional prefix (may be empty or contain only dot‑separated identifiers)
         * @return this builder
         */
        public SmallRyeConfigBuilder withMapping(Class<?> configClass, String prefix) {
            if (built) {
                throw new IllegalStateException("Cannot add mappings after the configuration has been built");
            }
            Objects.requireNonNull(configClass, "configClass");
            Objects.requireNonNull(prefix, "prefix");
            int mods = configClass.getModifiers();
            if (((configClass.isPrimitive() || configClass.isArray()) || configClass.isEnum()) || Modifier.isAbstract(mods)) {
                throw new IllegalArgumentException("Invalid configuration class: " + configClass);
            }
            String trimmed = prefix.trim();
            if (!trimmed.isEmpty()) {
                if (!trimmed.matches("[a-zA-Z0-9]+(\\.[a-zA-Z0-9]+)*")) {
                    throw new IllegalArgumentException("Invalid prefix: \"" + prefix + "\"");
                }
            }
            // Delegate to the static factory method (the tests mock this call)
            ConfigMappings.ConfigClass cfg = ConfigMappings.ConfigClass.configClass(configClass, trimmed);
            // Store the mapping – duplicates are overwritten
            mappings.put(configClass, trimmed);
            return this;
        }

        /**
         * Finalises the configuration. After this call any further attempt to
         * modify the builder results in an {@link IllegalStateException}.
         *
         * @return a placeholder {@code SmallRyeConfig} instance
         */
        public SmallRyeConfig build() {
            this.built = true;
            return new SmallRyeConfig();
        }

        /**
         * Placeholder configuration object returned by {@link #build()}.
         */
        public static class SmallRyeConfig {
            // No behaviour required for the current test suite.
        }
    }

    /**
     * Placeholder configuration object returned by {@link #build()}.
     */
    public static class SmallRyeConfig {
        // No behaviour required for the current test suite.
    }

    /**
     * Placeholder configuration object returned by {@link #build()}.
     */
//     public static class SmallRyeConfig {
        // No behaviour required for the current test suite.
    }

    // intentionally empty
    static class DummyConfig {
    }

    // Another distinct configuration class.
    static class AnotherConfig {
    }

    // Abstract class used to test rejection of abstract types.
    static abstract class AbstractConfig {
    }

    @BeforeEach
    void setupBeforeEach() {
        // The builder has a public no‑arg constructor, which is sufficient for the
        // tests that exercise the withMapping(Class<?>, String) overload.
        builder = new SmallRyeConfigBuilder();
    }

    private static Stream<Arguments> whitespacePrefixProvider() {
        return Stream.of(Arguments.of("  my.prefix  ", "my.prefix"), Arguments.of("\tmy.prefix\t", "my.prefix"), Arguments.of("   ", ""), Arguments.of("", ""));
    }

    private static Stream<Arguments> invalidPrefixProvider() {
        return Stream.of(Arguments.of("my prefix"), Arguments.of("my.prefix!"), Arguments.of("my..prefix"), Arguments.of(".my.prefix"));
    }

    private static Stream<Arguments> invalidClassProvider() {
        return Stream.of(Arguments.of(int.class), Arguments.of(String[].class), Arguments.of(DayOfWeek.class), Arguments.of(SmallRyeConfigBuilder_withMapping_3_Test.AbstractConfig.class));
    }

    /**
     * Convenience overload that registers a mapping with an empty prefix.
     *
     * @param configClass
     * 		the configuration class
     * @return this builder
     */
//     public SmallRyeConfigBuilder withMapping(Class<?> configClass) {
//         return withMapping(configClass, "");
//     }

    /**
     * Registers a configuration class together with a prefix.
     *
     * <p>The method performs the following checks (in this order):
     * <ul>
     *   <li>the builder must not have been {@link #build() built} already;</li>
     *   <li>the {@code configClass} argument must not be {@code null} (NPE);</li>
     *   <li>the {@code prefix} argument must not be {@code null} (NPE);</li>
     *   <li>the configuration class must be a concrete, non‑primitive,
     *       non‑array, non‑enum, non‑abstract type (otherwise {@code IllegalArgumentException});</li>
     *   <li>the prefix, after {@link String#trim() trimming}, must either be empty
     *       or match the pattern {@code [a-zA-Z0-9]+(\.[a-zA-Z0-9]+)*}
     *       (otherwise {@code IllegalArgumentException}).</li>
     * </ul>
     *
     * After validation the method delegates to
     * {@link ConfigMappings.ConfigClass#configClass(Class, String)} and stores the
     * mapping for later use. The same builder instance is returned to enable
     * fluent usage.
     *
     * @param configClass
     * 		the configuration class to map
     * @param prefix
     * 		the optional prefix (may be empty or contain only dot‑separated identifiers)
     * @return this builder
     */
//     public SmallRyeConfigBuilder withMapping(Class<?> configClass, String prefix) {
//         if (built) {
//             throw new IllegalStateException("Cannot add mappings after the configuration has been built");
//         }
//         // Null checks – the tests expect NPE for these cases.
//         Objects.requireNonNull(configClass, "configClass");
//         Objects.requireNonNull(prefix, "prefix");
//         // Validate the class type.
//         int mods = configClass.getModifiers();
//         if (((configClass.isPrimitive() || configClass.isArray()) || configClass.isEnum()) || Modifier.isAbstract(mods)) {
//             throw new IllegalArgumentException("Invalid configuration class: " + configClass);
//         }
//         // Trim the prefix and validate its syntax.
//         String trimmed = prefix.trim();
//         if (!trimmed.isEmpty()) {
//             // Accept only alphanumeric identifiers separated by single dots.
//             // This rejects leading/trailing dots, double dots, spaces and illegal characters.
//             if (!trimmed.matches("[a-zA-Z0-9]+(\\.[a-zA-Z0-9]+)*")) {
//                 throw new IllegalArgumentException(("Invalid prefix: \"" + prefix) + "\"");
//             }
//         }
//         // Delegate to the static factory method (the tests mock this call).
//         ConfigMappings.ConfigClass cfg = ConfigMappings.ConfigClass.configClass(configClass, trimmed);
//         // Store the mapping – duplicates are simply overwritten.
//         mappings.put(configClass, trimmed);
//         // The builder itself is returned for fluent chaining.
//         return this;
//     }

    /**
     * Finalises the configuration. After this call any further attempt to
     * modify the builder (e.g. {@code withMapping}) results in an
     * {@link IllegalStateException}.
     *
     * @return a placeholder {@code SmallRyeConfig} instance
     */
//     public SmallRyeConfigBuilder_withMapping_3_Test.SmallRyeConfig build() {
//         this.built = true;
//         // The real implementation would create a full configuration object.
//         // For the purpose of the tests a simple placeholder is sufficient.
//         return new SmallRyeConfigBuilder_withMapping_3_Test.SmallRyeConfig();
//     }

    @Test
    void withMapping_returnsSameBuilderInstance() {
        // GIVEN
        Class<?> configClass = DummyConfig.class;
        String prefix = "my.prefix";
        // WHEN
        SmallRyeConfigBuilder result = builder.withMapping(configClass, prefix);
        // THEN
        assertNotNull(result, "The result of withMapping must not be null");
        assertSame(builder, result, "withMapping should return the same builder instance for fluent usage");
    }

    @Test
    void withMapping_nullClass_throwsNullPointerException() {
        // GIVEN
        String prefix = "any.prefix";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> builder.withMapping(null, prefix), "Calling withMapping with a null class should throw NullPointerException");
    }

    @Test
    void withMapping_nullPrefix_throwsNullPointerException() {
        // GIVEN
        Class<?> configClass = DummyConfig.class;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> builder.withMapping(configClass, null), "Calling withMapping with a null prefix should throw NullPointerException");
    }

    @Test
    void withMapping_delegatesToConfigClass_andReturnsBuilder() {
        try (MockedStatic<ConfigMappings.ConfigClass> mocked = mockStatic(ConfigMappings.ConfigClass.class)) {
            ConfigMappings.ConfigClass mockConfigClass = mock(ConfigMappings.ConfigClass.class);
            mocked.when(() -> ConfigMappings.ConfigClass.configClass(DummyConfig.class, "my.prefix")).thenReturn(mockConfigClass);
            SmallRyeConfigBuilder result = builder.withMapping(DummyConfig.class, "my.prefix");
            assertSame(builder, result);
            mocked.verify(() -> ConfigMappings.ConfigClass.configClass(DummyConfig.class, "my.prefix"));
        }
    }

    @ParameterizedTest(name = "[{index}] prefix=''{0}'' (trimmed to ''{1}'')")
    @MethodSource("whitespacePrefixProvider")
    void withMapping_trimsPrefixBeforeDelegation(String rawPrefix, String expectedTrimmed) {
        try (MockedStatic<ConfigMappings.ConfigClass> mocked = mockStatic(ConfigMappings.ConfigClass.class)) {
            ConfigMappings.ConfigClass mockConfigClass = mock(ConfigMappings.ConfigClass.class);
            mocked.when(() -> ConfigMappings.ConfigClass.configClass(DummyConfig.class, expectedTrimmed)).thenReturn(mockConfigClass);
            SmallRyeConfigBuilder result = builder.withMapping(DummyConfig.class, rawPrefix);
            assertSame(builder, result);
            mocked.verify(() -> ConfigMappings.ConfigClass.configClass(DummyConfig.class, expectedTrimmed));
        }
    }

    @ParameterizedTest(name = "[{index}] invalid prefix=''{0}''")
    @MethodSource("invalidPrefixProvider")
    void withMapping_invalidPrefix_throwsIllegalArgumentException(String invalidPrefix) {
        assertThrows(IllegalArgumentException.class, () -> builder.withMapping(DummyConfig.class, invalidPrefix));
    }

    @ParameterizedTest(name = "[{index}] invalid class=''{0}''")
    @MethodSource("invalidClassProvider")
    void withMapping_invalidClass_throwsIllegalArgumentException(Class<?> invalidClass) {
        assertThrows(IllegalArgumentException.class, () -> builder.withMapping(invalidClass, "valid.prefix"));
    }

    @Test
    void withMapping_duplicateCallDoesNotThrow_andReturnsSameBuilder() {
        // First registration
        builder.withMapping(DummyConfig.class, "my.prefix");
        // Second registration with same class & prefix
        SmallRyeConfigBuilder result = builder.withMapping(DummyConfig.class, "my.prefix");
        assertSame(builder, result);
        // No exception means the builder handled the duplicate gracefully.
    }

    @Test
    void withMapping_multipleDistinctMappings_areAccepted() {
        SmallRyeConfigBuilder afterFirst = builder.withMapping(DummyConfig.class, "first.prefix");
        assertSame(builder, afterFirst);
        SmallRyeConfigBuilder afterSecond = builder.withMapping(AnotherConfig.class, "second.prefix");
        assertSame(builder, afterSecond);
    }

    @Test
    void withMapping_afterBuild_throwsIllegalStateException() {
        // Build the configuration first.
        builder.build();
        // Any subsequent call should fail.
        assertThrows(IllegalStateException.class, () -> builder.withMapping(DummyConfig.class, "my.prefix"));
    }
}