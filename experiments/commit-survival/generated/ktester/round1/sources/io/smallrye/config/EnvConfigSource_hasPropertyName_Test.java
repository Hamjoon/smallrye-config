package io.smallrye.config;

import org.junit.jupiter.api.*;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EnvConfigSource_hasPropertyName_Test {

    private EnvConfigSource envConfigSource;

    @BeforeEach
    void setupBeforeEach() {
        /*
         * Initialise the EnvConfigSource with a deterministic set of environment‑like
         * properties. The constructor {@code EnvConfigSource(Map<String,String>,int)}
         * creates the internal {@code EnvVars} instance that the method under test
         * (hasPropertyName) relies on.
         */
        envConfigSource = new EnvConfigSource(Map.of("SMALLRYE_MP_CONFIG_PROP", "someValue", "ANOTHER_PROP", "anotherValue", "LOWER_CASE_PROP", "lower"), 300);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse
        envConfigSource = null;
    }

    private static Stream<Arguments> basicCases() {
        return Stream.of(// exact match
        Arguments.of("APP_PORT", true), // dotted form maps to underscore
        Arguments.of("app.port", true), // not present
        Arguments.of("NON_EXISTENT", false), // empty string
        Arguments.of("", false));
    }

    private static Stream<Arguments> additionalCases() {
        return Stream.of(// case‑insensitive
        Arguments.of("app_port", true), // hyphen → underscore
        Arguments.of("APP-PORT", true), // dollar sign → underscore
        Arguments.of("APP$PORT", true), // dot → underscore
        Arguments.of("APP.PORT", true), // numeric key
        Arguments.of("12345", true), // different suffix
        Arguments.of("APP_PORT1", false), // whitespace not trimmed
        Arguments.of("   APP_PORT   ", false), // double underscore
        Arguments.of("APP__PORT", false), // leading underscore
        Arguments.of("_APP_PORT", false));
    }

    @Test
    void hasPropertyName_exactMatch_returnsTrue() {
        assertTrue(envConfigSource.hasPropertyName("SMALLRYE_MP_CONFIG_PROP"), "Exact environment variable name should be recognised");
    }

    @Test
    void hasPropertyName_unknownProperty_returnsFalse() {
        assertFalse(envConfigSource.hasPropertyName("NON_EXISTENT_PROP"), "A property that was not supplied must not be reported as present");
    }

    @Test
    void hasPropertyName_caseInsensitiveMatch_returnsTrue() {
        // EnvName normalises case, therefore a lower‑case lookup should succeed
        assertTrue(envConfigSource.hasPropertyName("smallrye_mp_config_prop"), "Lookup should be case‑insensitive");
    }

    @Test
    void hasPropertyName_dottedNotationMatch_returnsTrue() {
        // The implementation also supports dotted property names (underscores ↔ dots)
        assertTrue(envConfigSource.hasPropertyName("smallrye.mp.config.prop"), "Dotted notation should map to the underlying environment variable");
    }

    @Test
    void hasPropertyName_mixedNotationMatch_returnsTrue() {
        // Hyphens are also treated as non‑alphanumeric and are mapped to underscores
        assertTrue(envConfigSource.hasPropertyName("smallrye-mp-config-prop"), "Hyphenated notation should be recognised as matching the env variable");
    }

    @Test
    void hasPropertyName_otherExistingProperty_returnsTrue() {
        assertTrue(envConfigSource.hasPropertyName("ANOTHER_PROP"));
        assertTrue(envConfigSource.hasPropertyName("another_prop"));
        assertTrue(envConfigSource.hasPropertyName("another.prop"));
    }

    /* --------------------------------------------------------------
     *  Parameterized tests – group: EnvConfigSource.hasPropertyName
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: hasPropertyName({0}) ⇒ {1}")
    @MethodSource("basicCases")
    void hasPropertyName_basicScenarios(String propertyName, boolean expected) {
        // Environment map contains only the entries required for this group
        EnvConfigSource source = new EnvConfigSource(Map.of("APP_PORT", "8080", "12345", "numeric"), 300);
        assertEquals(expected, source.hasPropertyName(propertyName), () -> "Unexpected result for propertyName='" + propertyName + "'");
    }

    @Test
    void hasPropertyName_nullArgument_throwsNPE() {
        EnvConfigSource source = new EnvConfigSource(Map.of("APP_PORT", "8080"), 300);
        assertThrows(NullPointerException.class, () -> source.hasPropertyName(null), "Passing null should raise NPE");
    }

    /* --------------------------------------------------------------
     *  Parameterized tests – group: EnvConfigSource.hasPropertyName - additional
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: hasPropertyName({0}) ⇒ {1}")
    @MethodSource("additionalCases")
    void hasPropertyName_additionalScenarios(String propertyName, boolean expected) {
        EnvConfigSource source = new EnvConfigSource(Map.of("APP_PORT", "8080", "APP.PORT", "dotValue", "APP$PORT", "dollarValue", "APP-PORT", "dashValue", "12345", "numeric"), 300);
        assertEquals(expected, source.hasPropertyName(propertyName), () -> "Unexpected result for propertyName='" + propertyName + "'");
    }

    @Test
    void hasPropertyName_dottedKeyMatchesUnderscoreForm() {
        // Map contains only the dotted key; the underscore form must still be recognised.
        EnvConfigSource source = new EnvConfigSource(Map.of("APP.PORT", "dotValue"), 300);
        assertTrue(source.hasPropertyName("APP_PORT"), "Underscore form should match a dotted environment variable");
    }

    /* --------------------------------------------------------------
     *  Edge case – envVars field is null
     * -------------------------------------------------------------- */
    @Test
    void hasPropertyName_nullEnvVars_throwsNPE() throws Exception {
        // Build a normal instance first
        EnvConfigSource source = new EnvConfigSource(Map.of("ANY", "value"), 300);
        // Use reflection to nullify the private final field 'envVars'
        Field envVarsField = EnvConfigSource.class.getDeclaredField("envVars");
        envVarsField.setAccessible(true);
        envVarsField.set(source, null);
        // The call must now throw NPE because envVars is null
        assertThrows(NullPointerException.class, () -> source.hasPropertyName("ANY"), "When envVars is null, hasPropertyName should throw NPE");
    }
}
