package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class EnvConfigSource_hasPropertyName_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private EnvConfigSource envConfigSource;

    /**
     * Common set of environment‑like properties used for all tests.
     */
    private static final Map<String, String> TEST_PROPERTIES = // exact environment variable name
    Map.// exact environment variable name
    of(// lower‑case variant – should be recognised because EnvName normalises case
    "MY_PROP", // lower‑case variant – should be recognised because EnvName normalises case
    "exact", // dotted representation – the source adds a dotted name to the property‑names set
    "my_prop_lower", // dotted representation – the source adds a dotted name to the property‑names set
    "lowercase", // a property that contains non‑alphanumeric characters
    "MY_PROP_DOTTED", // a property that contains non‑alphanumeric characters
    "dotted", "MY-PROP_SPECIAL", "special");

    /**
     * Base set of environment‑like properties used for all tests.
     */
    private static final Map<String, String> BASE_PROPERTIES = // basic key used throughout the test groups
    Map.// basic key used throughout the test groups
    of(// numeric‑only key required for an edge‑case test
    "APP_PORT", // numeric‑only key required for an edge‑case test
    "8080", "12345", "numeric");

    @BeforeEach
    void setupBeforeEach() {
        // The EnvConfigSource constructor that accepts a map is public and does not touch the
        // real process environment, making the test deterministic.
        envConfigSource = new EnvConfigSource(mergedProperties(), EnvConfigSource.ORDINAL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        envConfigSource = null;
    }

    private static Stream<Arguments> existenceProvider() {
        return Stream.of(// exact match
        Arguments.of("APP_PORT", true, "Exact environment variable name should be recognised"), // dotted lower‑case variant – EnvName normalises the name
        Arguments.of("app.port", true, "Dotted lower‑case variant should be recognised"), // non‑existent key
        Arguments.of("NON_EXISTENT", false, "Missing property must return false"));
    }

    private static Stream<Arguments> caseDelimiterProvider() {
        return Stream.of(// mixed‑case name – should be normalised
        Arguments.of("App_Port", true, "Mixed‑case name should be normalised and match"), // dot notation – treated as alias for underscore
        Arguments.of("APP.PORT", true, "Dot notation should map to underscore and match"), // hyphen – converted to underscore
        Arguments.of("APP-PORT", true, "Hyphen should be converted to underscore and match"));
    }

    private static Stream<Arguments> edgeConditionProvider() {
        return Stream.of(Arguments.of("", false, "Empty string should not match any variable"), Arguments.of("  APP_PORT", false, "Leading whitespace prevents a match"), Arguments.of("APP_PORT  ", false, "Trailing whitespace prevents a match"), // numeric‑only key exists in BASE_PROPERTIES
        Arguments.of("12345", true, "Numeric‑only property name should be recognised"), // unsupported special character – not converted to a valid key
        Arguments.of("APP$PORT", false, "Unsupported special character should cause lookup to fail"));
    }

    /**
     * Merge the two maps into a single mutable map that can be passed to the {@code EnvConfigSource}
     * constructor.  A mutable map is used because the constructor may internally wrap the supplied map
     * (the original implementation expects a mutable map when it adds dotted variants).
     */
    private static Map<String, String> mergedProperties() {
        Map<String, String> merged = new HashMap<>();
        merged.putAll(TEST_PROPERTIES);
        merged.putAll(BASE_PROPERTIES);
        return merged;
    }

    @Test
    void hasPropertyName_exactMatch() {
        assertTrue(envConfigSource.hasPropertyName("MY_PROP"), "Exact environment variable name should be recognised");
    }

    @Test
    void hasPropertyName_caseInsensitiveMatch() {
        // EnvName normalises the name to lower case, therefore a lower‑case lookup must succeed.
        assertTrue(envConfigSource.hasPropertyName("my_prop"), "Property name lookup should be case‑insensitive");
    }

    @Test
    void hasPropertyName_dottedFormMatch() {
        // The constructor adds both the original name and its dotted form (via toLowerCaseAndDotted)
        // to the internal name set, but hasPropertyName works on the EnvVars map.
        // The map contains "MY_PROP_DOTTED" which, after normalisation, matches "my.prop.dotted".
        assertTrue(envConfigSource.hasPropertyName("my.prop.dotted"), "Dotted representation of an environment variable should be recognised");
    }

    @Test
    void hasPropertyName_nonAlphanumericMatch() {
        // Non‑alphanumeric characters are mapped to '_' when searching.
        // The entry "MY-PROP_SPECIAL" should be found via the lookup name "my.prop.special".
        assertTrue(envConfigSource.hasPropertyName("my.prop.special"), "Lookup should replace non‑alphanumeric characters with '_'");
    }

    @Test
    void hasPropertyName_missingProperty() {
        assertFalse(envConfigSource.hasPropertyName("UNKNOWN_PROP"), "Lookup for a non‑existent property must return false");
    }

    @Test
    void hasPropertyName_nullArgument() {
        // The implementation does not guard against null, so a NullPointerException is expected.
        assertThrows(NullPointerException.class, () -> envConfigSource.hasPropertyName(null), "Calling hasPropertyName with null should throw NPE");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("existenceProvider")
    void hasPropertyName_existence(String propertyName, boolean expected, String description) {
        assertEquals(expected, envConfigSource.hasPropertyName(propertyName), description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("caseDelimiterProvider")
    void hasPropertyName_caseAndDelimiterHandling(String propertyName, boolean expected, String description) {
        assertEquals(expected, envConfigSource.hasPropertyName(propertyName), description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("edgeConditionProvider")
    void hasPropertyName_edgeConditions(String propertyName, boolean expected, String description) {
        assertEquals(expected, envConfigSource.hasPropertyName(propertyName), description);
    }
}
