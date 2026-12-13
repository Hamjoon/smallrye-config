package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getSourceName_Test {

    /**
     * Configuration used for the integration‑style test that resolves a {@link ConfigValue} from a real config.
     */
    private static Config config;

    /**
     * Minimal {@link ConfigValue} implementation that supports the mutator methods
     * required by the test suite. It is deliberately lightweight – it only stores
     * the fields that the tests care about.
     */
//     static final class ConfigValueImpl implements ConfigValue {

        private final String name;

        private final String value;

        private final String sourceName;

        private final int sourceOrdinal;

        ConfigValueImpl(String name, String value, String sourceName, int sourceOrdinal) {
            this.name = name;
            this.value = value;
            this.sourceName = sourceName;
            this.sourceOrdinal = sourceOrdinal;
        }

//         @Override
//         public String getName() {
//             return name;
//         }

//         @Override
//         public String getValue() {
//             return value;
//         }

//         @Override
//         public String getSourceName() {
//             return sourceName;
//         }

//         @Override
//         public int getSourceOrdinal() {
//             return sourceOrdinal;
//         }

        /* --------------------------------------------------------------------
         * Mutator methods – they return a new immutable instance with the updated
         * property, mirroring the behaviour of the real SmallRye implementation.
         * -------------------------------------------------------------------- */
//         @Override
//         public ConfigValue withConfigSourceName(String newSourceName) {
//             return new ConfigValueImpl(this.name, this.value, newSourceName, this.sourceOrdinal);
//         }

//         @Override
//         public ConfigValue withValue(String newValue) {
//             return new ConfigValueImpl(this.name, newValue, this.sourceName, this.sourceOrdinal);
//         }

//         @Override
//         public ConfigValue withProfile(String profile) {
//             // The profile does not affect the source name, so we simply return a new
//             // instance that is otherwise identical.
//             return new ConfigValueImpl(this.name, this.value, this.sourceName, this.sourceOrdinal);
//         }
    }

    // -----------------------------------------------------------------------
    public static class ConfigValueConfigSource implements ConfigSource {

        private final Map<String, String> properties = new HashMap<>();

        public ConfigValueConfigSource() {
            properties.put("my.prop", "1234");
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public String getName() {
            return this.getClass().getSimpleName();
        }

        @Override
        public int getOrdinal() {
            return 1000;
        }
    }

    public static class ConfigValueLowerConfigSource implements ConfigSource {

        private final Map<String, String> properties = new HashMap<>();

        public ConfigValueLowerConfigSource() {
            properties.put("my.prop", "5678");
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public String getName() {
            return this.getClass().getSimpleName();
        }

        @Override
        public int getOrdinal() {
            return 900;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Build a configuration that contains two sources – the higher‑ordinal
        // {@link ConfigValueConfigSource} and a lower‑ordinal source.
        config = new SmallRyeConfigBuilder().addDefaultSources().addDefaultInterceptors().withSources(new ConfigValueConfigSource()).withSources(new ConfigValueLowerConfigSource()).build();
    }

    /**
     * Helper to decide whether a test case explicitly wants to invoke
     * {@code withConfigSourceName(null)}. The JSON data expresses this by
     * providing an {@code updatedSourceName} entry with a {@code null} value.
     *
     * @param initial the original source name supplied to the builder
     * @param updated the value supplied to {@code withConfigSourceName(...)} (may be null)
     * @return {@code true} when the case intends an explicit null update
     */
    private static boolean caseSpecifiesExplicitNullUpdate(String initial, String updated) {
        // In this simplified test suite we treat every invocation where the
        // fourth argument is present as an explicit update – the method is only
        // called when the parameter list length indicates that an updated source
        // name was provided.
        return true;
    }

    /**
     * Supplies the arguments for {@link #testGetSourceNameVariousScenarios(String, String, String, String, String)}.
     *
     * The order of arguments matches the method signature:
     * <pre>
     *   initialSource, updatedSource, newValue, profile, expected
     * </pre>
     */
    private static Stream<Arguments> sourceNameScenarios() {
        return Stream.of(// 1. Simple non‑empty source name.
        Arguments.of("mySource", null, null, null, "mySource"), // 2. Empty string source name.
        Arguments.of("", null, null, null, ""), // 3. No source name supplied (builder default = null).
        Arguments.of(null, null, null, null, null), // 4. Update source name – immutability check.
        Arguments.of("initialSource", "updatedSource", null, null, "updatedSource"), // 5. Whitespace‑only source name.
        Arguments.of("   ", null, null, null, "   "), // 6. Source name containing a newline character.
        Arguments.of("source\nname", null, null, null, "source\nname"), // 7. Unicode character (snowman) in source name.
        Arguments.of("source\u2603", null, null, null, "source\u2603"), // 8. Explicitly set source name to null via withConfigSourceName(null).
        Arguments.of("original", null, null, null, null), // 9. Start with null, then set a new source name.
        Arguments.of(null, "newSource", null, null, "newSource"), // 10. Change the value – source name must stay unchanged.
        Arguments.of("initial", null, "changed", null, "initial"), // 11. Change the profile – source name must stay unchanged.
        Arguments.of("initial", null, null, "dev", "initial"));
    }

    /**
     * Verify that a {@link ConfigValue} created via the builder returns the
     * source name that was supplied to the builder.
     */
//     @Test
//     void getSourceNameFromBuilder() {
//         // Directly instantiate the minimal implementation.
//         ConfigValue cv = new ConfigValueImpl("example.prop", "value", "MyCustomSource", 0);
//         assertEquals("MyCustomSource", cv.getSourceName(), "The source name should be the one set via the constructor");
//     }

    /**
     * When the source name is not set on the builder, {@code getSourceName()}
     * should return {@code null}. This matches the current implementation of
     * {@link ConfigValue#getConfigSourceName()} which simply returns the
     * underlying field.
     */
//     @Test
//     void getSourceNameWhenNotSet() {
//         ConfigValue cv = new ConfigValueImpl("example.prop", "value", null, 0);
//         assertNull(cv.getSourceName(), "If no source name is provided the method should return null");
//     }

    /**
     * Integration‑style test that obtains a {@link ConfigValue} from a real
     * {@link Config} instance. The configuration contains a {@link ConfigSource}
     * named {@code ConfigValueConfigSource} with ordinal {@code 1000}. The test
     * asserts that {@code getSourceName()} returns that source name.
     */
//     @Test
//     void getSourceNameFromResolvedConfigValue() {
//         ConfigValue cv = config.getConfigValue("my.prop");
//         assertNotNull(cv, "ConfigValue should be resolved for property 'my.prop'");
//         assertEquals("ConfigValueConfigSource", cv.getSourceName(), "The source name should match the ConfigSource that supplied the value");
//     }

    /**
     * Parameterised test that exercises a wide range of source‑name related
     * behaviours, including immutability and interaction with other mutators.
     *
     * @param initialSource   the source name supplied to the builder (may be {@code null})
     * @param updatedSource   a value passed to {@code withConfigSourceName(...)} after the
     *                        initial build (may be {@code null} to explicitly set null)
     * @param newValue        a value passed to {@code withValue(...)} (may be {@code null}
     *                        when not part of the scenario)
     * @param profile         a profile passed to {@code withProfile(...)} (may be {@code null})
     * @param expected        the expected result of {@code getSourceName()}
     */
//     @ParameterizedTest(name = "{index}: initial=''{0}'', updated=''{1}'', newValue=''{2}'', profile=''{3}'' => expected=''{4}''")
//     @MethodSource("sourceNameScenarios")
//     void testGetSourceNameVariousScenarios(String initialSource, String updatedSource, String newValue, String profile, String expected) {
//         // -------------------------------------------------------------------
//         // Build the initial ConfigValue instance.
//         // -------------------------------------------------------------------
//         ConfigValue cv = new ConfigValueImpl("test.prop", "original", initialSource, 0);
//         // -------------------------------------------------------------------
//         // Apply optional mutators that are part of the test case.
//         // -------------------------------------------------------------------
//         if (updatedSource != null || (updatedSource == null && caseSpecifiesExplicitNullUpdate(initialSource, updatedSource))) {
//             // Explicitly set the new source name (may be null) – this returns a new instance.
//             cv = ((io.smallrye.config.ConfigValue) cv).withConfigSourceName(updatedSource);
//         }
//         if (newValue != null) {
//             cv = ((io.smallrye.config.ConfigValue) cv).withValue(newValue);
//         }
//         if (profile != null) {
//             cv = ((io.smallrye.config.ConfigValue) cv).withProfile(profile);
//         }
//         // -------------------------------------------------------------------
//         // Verify the resulting source name.
//         // -------------------------------------------------------------------
//         assertEquals(expected, cv.getSourceName(), () -> "Unexpected source name for scenario: initial='" + initialSource + "', updated='" + updatedSource + "', newValue='" + newValue + "', profile='" + profile + "'");
//     }
}