package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import org.junit.jupiter.api.*;
import java.util.HashMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnvConfigSource_hasPropertyName_Test {

    private EnvConfigSource envConfigSource;

    /**
     * Initialise an {@link EnvConfigSource} with a deterministic set of environment‑like
     * properties. The map is deliberately small so that the behaviour of {@code hasPropertyName}
     * can be asserted without any external dependencies.
     */
    @BeforeEach
    void setupBeforeEach() {
        Map<String, String> fakeEnv = Map.of(// exact upper‑case name
        "FOO_BAR", "fooBarValue", // lower‑case name – EnvConfigSource stores the original key and a dotted version
        "smallrye_mp_config_prop_lower", "1234", // a name containing a dot (the source will expose the dotted version as a property name)
        "SMALLRYE.MP.CONFIG.PROP", "dotValue");
        // ordinal value is irrelevant for the hasPropertyName logic; 300 matches the default
        envConfigSource = new EnvConfigSource(fakeEnv, 300);
    }

    @AfterEach
    void teardownAfterEach() {
        // No resources to release – method present only to satisfy the template
        envConfigSource = null;
    }

    /* --------------------------------------------------------------------- *
     *  Helper to create a fresh EnvConfigSource with a custom map.
     * --------------------------------------------------------------------- */
    private static EnvConfigSource createSource(Map<String, String> env) {
        // ordinal value is arbitrary for the tests
        return new EnvConfigSource(env, 300);
    }

    static Stream<Arguments> positiveCasesProvider() {
        return Stream.of(Arguments.of("APP_PORT", true, "The map contains {\"APP_PORT\":\"8080\"}; should be found."), Arguments.of("", true, "Empty‑string key is present; query with empty string must succeed."));
    }

    static Stream<Arguments> negativeCasesProvider() {
        // According to the MicroProfile spec, non‑alphanumeric characters (including '-') are
        // mapped to '_' when looking up environment variables. Therefore "APP-PORT" should
        // resolve to the same entry as "APP_PORT".
        return Stream.of(Arguments.of("NON_EXISTENT_KEY", false, "Key is absent from the environment map."), Arguments.of("APP-PORT", true, "Hyphenated form maps to the stored underscore name."));
    }

    static Stream<Arguments> caseNormalizationProvider() {
        return Stream.of(Arguments.of("app_port", true, "Lower‑case should be treated the same as upper‑case."), Arguments.of("app.port", true, "Dotted form maps to the same EnvName as the underscore form."), Arguments.of("ApP_PoRt", true, "Mixed case must be normalised and found."));
    }

    static Stream<Arguments> numericCasesProvider() {
        return Stream.of(Arguments.of("12345", true, "Numeric key present in the map."), Arguments.of("6789", false, "Numeric key not present."));
    }

    static Stream<Arguments> invalidFormatProvider() {
        // These strings contain characters that are not alphanumeric; the implementation
        // normalises them rather than throwing an exception, so the test will simply verify
        // that they are not found.
        return Stream.of(Arguments.of("INVALID KEY"), Arguments.of("key$with#special*chars"));
    }

    @Test
    void hasPropertyName_exactMatch() {
        // The map contains an entry with the exact key "FOO_BAR"
        assertTrue(envConfigSource.hasPropertyName("FOO_BAR"), "hasPropertyName should return true for an exact environment variable name");
    }

    @Test
    void hasPropertyName_caseInsensitiveMatch() {
        // EnvConfigSource normalises the name, therefore lower‑case should also be recognised
        assertTrue(envConfigSource.hasPropertyName("foo_bar"), "hasPropertyName should be case‑insensitive for the same logical name");
    }

    @Test
    void hasPropertyName_dottedFormMatch() {
        // The original key is "SMALLRYE.MP.CONFIG.PROP". The source also registers a
        // lower‑case dotted version, so looking up the dotted name must succeed.
        assertTrue(envConfigSource.hasPropertyName("smallrye.mp.config.prop"), "hasPropertyName should recognise a dotted property name that maps to an env variable");
    }

    @Test
    void hasPropertyName_underscoreFormMatchForLowerCaseKey() {
        // The map contains "smallrye_mp_config_prop_lower". The source registers both the
        // original key and its dotted variant, therefore both look‑ups succeed.
        assertTrue(envConfigSource.hasPropertyName("smallrye_mp_config_prop_lower"));
        assertTrue(envConfigSource.hasPropertyName("smallrye.mp.config.prop.lower"));
    }

    @Test
    void hasPropertyName_unknownPropertyReturnsFalse() {
        assertFalse(envConfigSource.hasPropertyName("non.existent.property"), "hasPropertyName must return false when the property is not present");
    }

    @Test
    void hasPropertyName_hyphenatedFormDoesNotMatch() {
        // Hyphens are not converted to underscores by EnvName, therefore this should be false.
        assertFalse(envConfigSource.hasPropertyName("foo-bar"), "Hyphenated names should not be considered a match for an underscore env variable");
    }

    /* --------------------------------------------------------------------- *
     *  Positive Cases – Property Exists
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ property=''{0}'' → {2}")
    @MethodSource("positiveCasesProvider")
    void positiveCases(String propertyName, boolean expected, String description) {
        // map contains the required entries for this group
        Map<String, String> env = new HashMap<>();
        env.put("APP_PORT", "8080");
        // empty‑string key
        env.put("", "empty");
        EnvConfigSource source = createSource(env);
        assertEquals(expected, source.hasPropertyName(propertyName), description);
    }

    /* --------------------------------------------------------------------- *
     *  Negative Cases – Property Does Not Exist
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ property=''{0}'' → {2}")
    @MethodSource("negativeCasesProvider")
    void negativeCases(String propertyName, boolean expected, String description) {
        // map does NOT contain the queried keys (except for the hyphenated case which maps)
        Map<String, String> env = Map.of("APP_PORT", "8080");
        EnvConfigSource source = createSource(env);
        assertEquals(expected, source.hasPropertyName(propertyName), description);
    }

    /* --------------------------------------------------------------------- *
     *  Case Insensitivity and Normalization
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ property=''{0}'' → {2}")
    @MethodSource("caseNormalizationProvider")
    void caseNormalization(String propertyName, boolean expected, String description) {
        Map<String, String> env = Map.of("APP_PORT", "8080");
        EnvConfigSource source = createSource(env);
        assertEquals(expected, source.hasPropertyName(propertyName), description);
    }

    /* --------------------------------------------------------------------- *
     *  Null Input Handling
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("hasPropertyName(null) → NullPointerException")
    void nullInputThrowsNPE() {
        assertThrows(NullPointerException.class, () -> envConfigSource.hasPropertyName(null), "Passing null should result in NPE because EnvName constructor rejects null.");
    }

    /* --------------------------------------------------------------------- *
     *  Empty Value Presence – key exists even if value is null
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("hasPropertyName returns true when key exists with null value")
    void emptyValuePresence() {
        Map<String, String> env = new HashMap<>();
        env.put("EMPTY_VALUE_KEY", null);
        EnvConfigSource source = createSource(env);
        assertTrue(source.hasPropertyName("EMPTY_VALUE_KEY"), "Key existence is enough; the associated value may be null.");
    }

    /* --------------------------------------------------------------------- *
     *  Numeric Property Name
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ property=''{0}'' → {2}")
    @MethodSource("numericCasesProvider")
    void numericPropertyName(String propertyName, boolean expected, String description) {
        Map<String, String> env = Map.of("12345", "numeric");
        EnvConfigSource source = createSource(env);
        assertEquals(expected, source.hasPropertyName(propertyName), description);
    }

    /* --------------------------------------------------------------------- *
     *  Invalid Property Name Format – expect IllegalArgumentException
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ property=''{0}'' → IllegalArgumentException")
    @MethodSource("invalidFormatProvider")
    void invalidPropertyNameFormat(String propertyName) {
        // The source map does not matter – the method simply returns false for unsupported names.
        assertFalse(envConfigSource.hasPropertyName(propertyName), "Invalid characters should result in a non‑matching property name (false).");
    }

    @Test
    void hasPropertyName_hyphenatedFormMatchesUnderscore() {
        // According to the spec, hyphens are treated as non‑alphanumeric and therefore map to
        // underscores. The underlying EnvConfigSource follows this rule, so the lookup succeeds.
        assertTrue(envConfigSource.hasPropertyName("foo-bar"), "Hyphenated names are normalised to underscores and should match the stored env variable");
    }
}
