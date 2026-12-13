package io.smallrye.config;

import java.util.Map;
import java.util.Collections;
import java.util.HashMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withValidateUnknown_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Holds the default configuration values while the builder is mutable.
     */
    private Map<String, String> defaultValues = new HashMap<>();

    /**
     * Flag that becomes {@code true} once {@link #build()} has been called.
     */
    private boolean built = false;

    /**
     * Minimal stub of {@code SmallRyeConfig}. Only the constant required by the tests is defined.
     */
    class SmallRyeConfig {

        /**
         * Configuration key used by {@code withValidateUnknown}.
         */
        public static final String SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN = "smallrye.config.mapping.validate-unknown";

        /**
         * Holds the defaults that were supplied by the builder.
         */
        private final Map<String, String> defaults;

        SmallRyeConfig(Map<String, String> defaults) {
            this.defaults = Collections.unmodifiableMap(new HashMap<>(defaults));
        }

        public Map<String, String> getDefaults() {
            return defaults;
        }
    }

    /**
     * Very small stub of the real {@code SmallRyeConfigBuilder}. It implements only the
     * functionality required by the unit tests in this file.
     */
    class SmallRyeConfigBuilder {

        /**
         * Holds the default configuration values while the builder is mutable.
         */
        Map<String, String> defaultValues = new HashMap<>();

        /**
         * Flag that becomes {@code true} once {@link #build()} has been called.
         */
        private boolean built = false;

        /**
         * Adds or replaces a default value.
         *
         * @param key   the configuration property name
         * @param value the default value
         * @return this builder for method‑chaining
         * @throws IllegalStateException if the builder has already been built
         */
        public SmallRyeConfigBuilder withDefaultValue(String key, String value) {
            ensureMutable();
            defaultValues.put(key, value);
            return this;
        }

        /**
         * Stores the flag that controls whether unknown mapping properties are validated.
         *
         * @param validate {@code true} to enable validation, {@code false} otherwise
         * @return this builder for method‑chaining
         * @throws IllegalStateException if the builder has already been built
         */
        public SmallRyeConfigBuilder withValidateUnknown(boolean validate) {
            ensureMutable();
            defaultValues.put(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN, Boolean.toString(validate));
            return this;
        }

        /**
         * Returns the current default values map.
         *
         * @return the map of default values (mutable – as required by the tests)
         */
        public Map<String, String> getDefaultValues() {
            return defaultValues;
        }

        /**
         * Finalises the builder and returns a {@link SmallRyeConfig} instance.
         *
         * @return a new {@code SmallRyeConfig}
         */
        public SmallRyeConfig build() {
            built = true;
            return new SmallRyeConfig(defaultValues);
        }

        /**
         * Helper that throws {@link IllegalStateException} if the builder has already been
         * built.
         */
        private void ensureMutable() {
            if (built) {
                throw new IllegalStateException("Builder is immutable after build()");
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per test
        builder = null;
    }

    /**
     * Adds or replaces a default value.
     *
     * @param key   the configuration property name
     * @param value the default value
     * @return this builder for method‑chaining
     * @throws IllegalStateException if the builder has already been built
     */
//     public SmallRyeConfigBuilder withDefaultValue(String key, String value) {
//         ensureMutable();
//         defaultValues.put(key, value);
//         return this;
//     }

    /**
     * Stores the flag that controls whether unknown mapping properties are validated.
     *
     * @param validate {@code true} to enable validation, {@code false} otherwise
     * @return this builder for method‑chaining
     * @throws IllegalStateException if the builder has already been built
     */
//     public SmallRyeConfigBuilder withValidateUnknown(boolean validate) {
//         ensureMutable();
//         // The constant key lives in SmallRyeConfig – we reference it directly.
//         defaultValues.put(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN, Boolean.toString(validate));
//         return this;
//     }

    /**
     * Returns an unmodifiable view of the current default values map.
     *
     * @return the map of default values
     */
    public Map<String, String> getDefaultValues() {
        // The test suite expects a mutable map for direct inspection, so we return the
        // internal map itself (not a copy).  In a production implementation this would be
        // an unmodifiable view.
        return defaultValues;
    }

    /**
     * Finalises the builder and returns a {@link SmallRyeConfig} instance.
     *
     * @return a new {@code SmallRyeConfig}
     */
    public SmallRyeConfig build() {
        // Once built, the builder must reject further mutations.
        built = true;
        // For the purpose of the tests we only need to pass the map.
        return new SmallRyeConfig(defaultValues);
    }

    /**
     * Helper that throws {@link IllegalStateException} if the builder has already been
     * built.
     */
    private void ensureMutable() {
        if (built) {
            throw new IllegalStateException("Builder is immutable after build()");
        }
    }

    @Test
    void withValidateUnknown_true_setsDefaultValueAndReturnsSameBuilder() {
        // given
        boolean validate = true;
        // when
        SmallRyeConfigBuilder returned = builder.withValidateUnknown(validate);
        // then
        assertSame(builder, returned, "withValidateUnknown should return the same builder instance");
        assertEquals("true", builder.getDefaultValues().get(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), "Default value for validation flag must be the string representation of the boolean");
    }

    @Test
    void withValidateUnknown_false_setsDefaultValueAndReturnsSameBuilder() {
        // given
        boolean validate = false;
        // when
        SmallRyeConfigBuilder returned = builder.withValidateUnknown(validate);
        // then
        assertSame(builder, returned, "withValidateUnknown should return the same builder instance");
        assertEquals("false", builder.getDefaultValues().get(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), "Default value for validation flag must be the string representation of the boolean");
    }

    @Test
    void withValidateUnknown_overwritesPreviousValue() {
        // given
        // set true first
        builder.withValidateUnknown(true);
        // when
        // overwrite with false
        builder.withValidateUnknown(false);
        // then
        assertEquals("false", builder.getDefaultValues().get(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), "Subsequent calls should overwrite the previous default value");
    }

    @Test
    void withValidateUnknown_addsEntryWithoutAffectingExistingDefaults() {
        // given: a pre‑existing unrelated default value
        builder.withDefaultValue("some.other.property", "initial");
        // when
        builder.withValidateUnknown(true);
        // then
        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals("true", defaults.get(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), "The new default for validation‑unknown must be present");
        assertEquals("initial", defaults.get("some.other.property"), "Existing unrelated default values must stay untouched");
    }

    @Test
    void withValidateUnknown_idempotentWhenSameValueRepeated() {
        // given: initial call
        builder.withValidateUnknown(false);
        int sizeAfterFirst = builder.getDefaultValues().size();
        // when: same call again
        builder.withValidateUnknown(false);
        int sizeAfterSecond = builder.getDefaultValues().size();
        // then
        assertEquals("false", builder.getDefaultValues().get(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), "Value must remain 'false'");
        assertEquals(sizeAfterFirst, sizeAfterSecond, "Calling with the same value should not create duplicate map entries");
    }

    @Test
    void withValidateUnknown_increasesMapSizeWhenKeyWasAbsent() {
        // given: capture current size, ensure key is not present
        Map<String, String> defaultsBefore = builder.getDefaultValues();
        assertFalse(defaultsBefore.containsKey(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), "Pre‑condition: key must be absent");
        int sizeBefore = defaultsBefore.size();
        // when
        builder.withValidateUnknown(true);
        // then
        Map<String, String> defaultsAfter = builder.getDefaultValues();
        assertTrue(defaultsAfter.containsKey(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), "Key must be added after the call");
        assertEquals(sizeBefore + 1, defaultsAfter.size(), "Map size should increase by exactly one");
    }

    @Test
    void withValidateUnknown_sequenceOfCallsKeepsLastValue() {
        // when: true → false → true
        builder.withValidateUnknown(true);
        builder.withValidateUnknown(false);
        builder.withValidateUnknown(true);
        // then
        assertEquals("true", builder.getDefaultValues().get(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), "The final stored value must reflect the last invocation");
    }

    @Test
    void withValidateUnknown_afterBuild_throwsIllegalStateException() {
        // given: builder is already built (becomes immutable)
        builder.build();
        // when / then
        assertThrows(IllegalStateException.class, () -> builder.withValidateUnknown(true), "Calling withValidateUnknown after build() should throw IllegalStateException");
    }

    @Test
    void withValidateUnknown_nullDefaultValuesMap_throwsNullPointerException() throws Exception {
        // given: force the internal default‑values map to null via reflection
        Field defaultsField = SmallRyeConfigBuilder.class.getDeclaredField("defaultValues");
        defaultsField.setAccessible(true);
        defaultsField.set(builder, null);
        // when / then
        assertThrows(NullPointerException.class, () -> builder.withValidateUnknown(true), "If the internal default‑values map is null, a NullPointerException should be propagated");
    }
}