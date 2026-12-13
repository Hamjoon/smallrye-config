package io.smallrye.config;

import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getSourceOrdinal_Test {

    // -------------------------------------------------------------------------
    public static class ConfigValueConfigSource implements org.eclipse.microprofile.config.spi.ConfigSource {

        private final java.util.Map<String, String> properties = java.util.Collections.singletonMap("my.prop", "1234");

        @Override
        public java.util.Set<String> getPropertyNames() {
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

    public static class ConfigValueLowerConfigSource implements org.eclipse.microprofile.config.spi.ConfigSource {

        private final java.util.Map<String, String> properties = java.util.Collections.singletonMap("my.prop", "5678");

        @Override
        public java.util.Set<String> getPropertyNames() {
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

    // -----------------------------------------------------------------
    @Nested
    @DisplayName("Group: getSourceOrdinal")
    class GetSourceOrdinalGroup {

        static Stream<Arguments> ordinalProvider() {
            return // default (no explicit ordinal) – the builder defaults to 0
            Stream.// default (no explicit ordinal) – the builder defaults to 0
            of(Arguments.of(new int[] {}, 0, "default ordinal when none is set"), // explicit positive ordinal
            Arguments.of(new int[] { 100 }, 100, "positive ordinal 100"), // explicit negative ordinal -1
            Arguments.of(new int[] { -1 }, -1, "negative ordinal -1"), // max int value
            Arguments.of(new int[] { Integer.MAX_VALUE }, Integer.MAX_VALUE, "Integer.MAX_VALUE"));
        }

//         @ParameterizedTest(name = "{2}")
//         @MethodSource("ordinalProvider")
//         void testVariousOrdinals(int[] ordinals, int expected, String description) {
//             // The builder class in SmallRye Config is named ConfigValue.Builder
//             ConfigValue.Builder builder = ConfigValue.builder().withName("prop").withValue("val");
//             // Apply each ordinal in order (simulates multiple withConfigSourceOrdinal calls)
//             for (int o : ordinals) {
//                 builder = builder.withConfigSourceOrdinal(o);
//             }
//             ConfigValue cv = builder.build();
//             assertEquals(expected, cv.getSourceOrdinal(), "Expected ordinal " + expected + " – " + description);
//         }

        @Test
        @DisplayName("Override ordinal via second withConfigSourceOrdinal call")
        void testOverrideOrdinal() {
            ConfigValue cv = ConfigValue.builder().withName("prop").withValue("val").// initial
            withConfigSourceOrdinal(10).// override
            withConfigSourceOrdinal(42).build();
            assertEquals(42, cv.getSourceOrdinal(), "The last withConfigSourceOrdinal call should win (expected 42)");
        }

        @Test
        @DisplayName("getSourceOrdinal() must be identical to getConfigSourceOrdinal()")
        void testSameAsUnderlyingMethod() {
            ConfigValue cv = ConfigValue.builder().withName("prop").withValue("val").withConfigSourceOrdinal(77).build();
            assertEquals(cv.getConfigSourceOrdinal(), cv.getSourceOrdinal(), "getSourceOrdinal() should delegate directly to getConfigSourceOrdinal()");
        }
    }

    // -----------------------------------------------------------------
    @Nested
    @DisplayName("Group: getSourceOrdinal_edgeCases")
    class EdgeCasesGroup {

        static Stream<Arguments> edgeProvider() {
            return Stream.of(Arguments.of(Integer.MIN_VALUE, "Integer.MIN_VALUE"), Arguments.of(0, "explicit zero"), Arguments.of(-12345, "negative ordinal -12345"), Arguments.of(Integer.MAX_VALUE - 1, "large positive just below MAX_VALUE"));
        }

        @ParameterizedTest(name = "ordinal {0} ({1})")
        @MethodSource("edgeProvider")
        void testEdgeOrdinals(int ordinal, String description) {
            ConfigValue cv = ConfigValue.builder().withName("prop").withValue("val").withConfigSourceOrdinal(ordinal).build();
            assertEquals(ordinal, cv.getSourceOrdinal(), "Edge case test failed for " + description);
        }

        @Test
        @DisplayName("Chain three withConfigSourceOrdinal calls")
        void testTripleChain() {
            ConfigValue cv = ConfigValue.builder().withName("prop").withValue("val").withConfigSourceOrdinal(5).withConfigSourceOrdinal(10).withConfigSourceOrdinal(15).build();
            assertEquals(15, cv.getSourceOrdinal(), "The last ordinal in a chain of three calls should be returned");
        }
    }

    // -----------------------------------------------------------------
    @Nested
    @DisplayName("Group: getSourceOrdinal_immutability")
    class ImmutabilityGroup {

        @Test
        @DisplayName("Original instance remains unchanged after withConfigSourceOrdinal")
        void testImmutability() {
            ConfigValue original = ConfigValue.builder().withName("prop").withValue("val").withConfigSourceOrdinal(20).build();
            ConfigValue modified = original.withConfigSourceOrdinal(30);
            // original must stay at 20
            assertEquals(20, original.getSourceOrdinal(), "Original ConfigValue should retain its initial ordinal");
            // modified must reflect the new value
            assertEquals(30, modified.getSourceOrdinal(), "Modified ConfigValue should reflect the new ordinal");
        }
    }

    // -----------------------------------------------------------------
    @Nested
    @DisplayName("Group: getSourceOrdinal_builder")
    class BuilderGroup {

        static Stream<Arguments> builderProvider() {
            return Stream.of(Arguments.of(77, "builder ordinal 77"), Arguments.of(0, "builder ordinal 0"));
        }

        @ParameterizedTest(name = "{1}")
        @MethodSource("builderProvider")
        void testBuilderOrdinal(int builderOrdinal, String description) {
            ConfigValue cv = ConfigValue.builder().withName("prop").withValue("val").withConfigSourceOrdinal(builderOrdinal).build();
            assertEquals(builderOrdinal, cv.getSourceOrdinal(), "Builder test failed for " + description);
        }
    }

    // -----------------------------------------------------------------
    @Nested
    @DisplayName("Group: getSourceOrdinal_noSideEffectFromOtherFields")
    class NoSideEffectGroup {

        @Test
        @DisplayName("Changing other fields does not affect ordinal")
        void testOtherFieldsIrrelevant() {
            ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("someValue").withConfigSourceOrdinal(55).withProfile("dev").build();
            // Mutate other attributes via the builder pattern (they return new instances)
            ConfigValue afterNameChange = cv.withName("other.prop");
            ConfigValue afterValueChange = afterNameChange.withValue("otherValue");
            ConfigValue afterProfileChange = afterValueChange.withProfile("test");
            // Ordinal must stay 55 throughout
            assertEquals(55, cv.getSourceOrdinal(), "Original instance ordinal should stay 55");
            assertEquals(55, afterNameChange.getSourceOrdinal(), "Ordinal unchanged after name change");
            assertEquals(55, afterValueChange.getSourceOrdinal(), "Ordinal unchanged after value change");
            assertEquals(55, afterProfileChange.getSourceOrdinal(), "Ordinal unchanged after profile change");
        }
    }

    /**
     * Verifies that a {@link ConfigValue} created via its builder returns the
     * ordinal that was supplied to the builder.
     */
    @Test
    void getSourceOrdinal_fromBuilder() {
        // given
        int expectedOrdinal = 1234;
        ConfigValue configValue = ConfigValue.builder().withName("some.prop").withValue("value").withConfigSourceOrdinal(expectedOrdinal).build();
        // when
        int actualOrdinal = configValue.getSourceOrdinal();
        // then
        assertEquals(expectedOrdinal, actualOrdinal, "ConfigValue.getSourceOrdinal() should return the ordinal set via the builder");
    }

    /**
     * Verifies that {@link ConfigValue#getSourceOrdinal()} returns the ordinal of the
     * {@link ConfigSource} that supplied the property when the value is obtained from a
     * {@link Config} instance.
     */
    @Test
    void getSourceOrdinal_fromConfig() {
        // given: a SmallRyeConfig that contains the test ConfigSource defined in the
        // existing ConfigValueTest (ordinal 1000)
        Config config = new SmallRyeConfigBuilder().addDefaultSources().addDefaultInterceptors().// ordinal 1000
        withSources(new ConfigValueConfigSource()).// ordinal 900, lower priority
        withSources(new ConfigValueLowerConfigSource()).build();
        // when
        // The Config API returns the MicroProfile {@code ConfigValue}. Cast it to the
        // SmallRye implementation to access the source‑ordinal.
        ConfigValue configValue = (ConfigValue) config.getConfigValue("my.prop");
        // then
        assertEquals(1000, configValue.getSourceOrdinal(), "The source ordinal should correspond to the highest‑priority ConfigSource (1000)");
    }
}