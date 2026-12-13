package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnvConfigSource_getValue_Test {

    private static final int ORDINAL = 300;

    private EnvConfigSource envConfigSource;

    @BeforeEach
    void setupBeforeEach() {
        // Build a map that contains a variety of keys exercising the matching rules.
        Map<String, String> env = new HashMap<>();
        // Simple exact match
        env.put("FOO_BAR", "exact");
        // Lower‑case version – should resolve to the same value as the upper‑case key
        env.put("foo_bar_lower", "lowercase");
        // Dotted version – the source should expose the dotted name in the property set
        env.put("FOO.BAR", "dotted");
        // Non‑alphanumeric (dash) – should be matched when the lookup contains a dot
        env.put("FOO-BAR", "dash");
        // Multiple entries that share the same logical env name (FOO_BAR)
        // The first entry provides the “primary” value, the second is an alternative.
        env.put("FOO_BAR_ALT", "alternative");
        // A key that will be accessed via the “replace non‑alphanumeric” rule
        env.put("FOO/BAZ", "slash");
        // Initialise the source with the map above.
        envConfigSource = new EnvConfigSource(env, ORDINAL);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        envConfigSource = null;
    }

    /**
     * Creates a new {@link EnvConfigSource} with the supplied map.
     */
    private static EnvConfigSource source(Map<String, String> env) {
        return new EnvConfigSource(env, ORDINAL);
    }

    /**
     * Utility to set the private {@code envVars} field via reflection.
     */
    private static void injectEnvVars(EnvConfigSource source, Object envVars) throws Exception {
        Field f = EnvConfigSource.class.getDeclaredField("envVars");
        f.setAccessible(true);
        f.set(source, envVars);
    }

    static Stream<Arguments> fallbackToTransformedUnderscoreProvider() {
        return Stream.of(Arguments.of("my.service.timeout", "30s"), Arguments.of("my.service.timeout".toUpperCase(), "30s"));
    }

    static Stream<Arguments> fallbackToUppercaseProvider() {
        return Stream.of(Arguments.of("cache.size", "256"), Arguments.of("CACHE.SIZE", "256"));
    }

    @Test
    void exactMatchShouldReturnValue() {
        assertEquals("exact", envConfigSource.getValue("FOO_BAR"));
    }

    @Test
    void caseInsensitiveLookupShouldReturnValue() {
        // Lower‑case lookup should resolve to the same entry.
        assertEquals("exact", envConfigSource.getValue("foo_bar"));
        // Upper‑case lookup of a lower‑case defined variable.
        assertEquals("lowercase", envConfigSource.getValue("FOO_BAR_LOWER"));
    }

    @Test
    void dottedLookupShouldReturnValue() {
        // Dotted property name maps to the same underlying environment variable.
        assertEquals("dotted", envConfigSource.getValue("foo.bar"));
        // Upper‑case dotted name is also supported.
        assertEquals("dotted", envConfigSource.getValue("FOO.BAR"));
    }

    @Test
    void nonAlphanumericIsTreatedAsUnderscore() {
        // The dash in the environment variable name is treated as an underscore
        // when the lookup contains a dot.
        assertEquals("dash", envConfigSource.getValue("foo.bar"));
        // The same rule works when the lookup uses an underscore directly.
        assertEquals("dash", envConfigSource.getValue("FOO_BAR"));
    }

    @Test
    void alternativeEntryIsReturnedWhenPrimaryIsAbsent() {
        // The primary entry for FOO_BAR is present, so we get its value.
        assertEquals("exact", envConfigSource.getValue("FOO_BAR"));
        // Remove the primary entry from the map to simulate its absence.
        // (We recreate the source with a map that only contains the alternative.)
        Map<String, String> altOnly = Map.of("FOO_BAR_ALT", "alternative");
        EnvConfigSource altSource = new EnvConfigSource(altOnly, ORDINAL);
        assertEquals("alternative", altSource.getValue("FOO_BAR"));
    }

    @Test
    void replaceNonAlphanumericByUnderscoresRule() {
        // The environment variable "FOO/BAZ" should be reachable via "FOO_BAZ"
        // after the non‑alphanumeric characters are replaced by underscores.
        assertEquals("slash", envConfigSource.getValue("FOO_BAZ"));
        // The same works with lower‑case lookup.
        assertEquals("slash", envConfigSource.getValue("foo_baz"));
    }

    @Test
    void unknownPropertyReturnsNull() {
        assertNull(envConfigSource.getValue("UNKNOWN_PROPERTY"));
    }

    /**
     * Direct primary value (envEntry.get() != null).
     */
    @Test
    void directPrimaryValue() {
        EnvConfigSource src = source(Map.of("APP_PORT", "8080"));
        assertEquals("8080", src.getValue("APP_PORT"));
    }

    /**
     * Fallback to entry map using transformed underscore name.
     */
    @ParameterizedTest(name = "{index}: propertyName={0} → {1}")
    @MethodSource("fallbackToTransformedUnderscoreProvider")
    void fallbackToTransformedUnderscore(String propertyName, String expected) {
        // Only the transformed (upper‑case with underscores) entry is present.
        EnvConfigSource src = source(Map.of("MY_SERVICE_TIMEOUT", "30s"));
        assertEquals(expected, src.getValue(propertyName));
    }

    /**
     * Fallback to uppercase entry map (envEntry.envEntries).
     */
    @ParameterizedTest(name = "{index}: propertyName={0} → {1}")
    @MethodSource("fallbackToUppercaseProvider")
    void fallbackToUppercase(String propertyName, String expected) {
        EnvConfigSource src = source(Map.of("CACHE_SIZE", "256"));
        assertEquals(expected, src.getValue(propertyName));
    }

    /**
     * Property not present (envEntry == null).
     */
    @Test
    void propertyNotPresentReturnsNull() {
        EnvConfigSource src = source(Map.of("FOO", "bar"));
        assertNull(src.getValue("non.existent"));
    }

    /**
     * Multiple entries for same normalized name – primary wins.
     */
    @Test
    void multipleEntriesPrimaryWins() {
        Map<String, String> env = new LinkedHashMap<>();
        // primary
        env.put("SERVICE_URL", "http://primary.example.com");
        // secondary
        env.put("service.url", "http://secondary.example.com");
        EnvConfigSource src = source(env);
        assertEquals("http://primary.example.com", src.getValue("SERVICE_URL"));
    }

    /**
     * Original entry overrides transformed underscore entry.
     */
    @Test
    void originalEntryOverridesTransformedUnderscore() {
        Map<String, String> env = new LinkedHashMap<>();
        // original entry (primary)
        env.put("my.service.timeout", "15s");
        // transformed entry (secondary)
        env.put("MY_SERVICE_TIMEOUT", "30s");
        EnvConfigSource src = source(env);
        assertEquals("15s", src.getValue("my.service.timeout"));
    }

    /**
     * Uppercase entry ignored when primary present.
     */
    @Test
    void uppercaseEntryIgnoredWhenPrimaryPresent() {
        Map<String, String> env = new LinkedHashMap<>();
        // primary (non‑null)
        env.put("cache.size", "512");
        // secondary uppercase entry
        env.put("CACHE_SIZE", "256");
        EnvConfigSource src = source(env);
        assertEquals("512", src.getValue("cache.size"));
    }

    /**
     * Null property name throws NullPointerException.
     */
    @Test
    void nullPropertyNameThrowsNPE() {
        EnvConfigSource src = source(Map.of("ANY", "value"));
        assertThrows(NullPointerException.class, () -> src.getValue(null));
    }

    /**
     * Empty property name returns null.
     */
    @Test
    void emptyPropertyNameReturnsNull() {
        EnvConfigSource src = source(Map.of("ANY", "value"));
        assertNull(src.getValue(""));
    }

    /**
     * Empty environment map returns null for any property.
     */
    @Test
    void emptyEnvironmentMapReturnsNull() {
        EnvConfigSource src = source(Map.of());
        assertNull(src.getValue("any.property"));
    }

    /**
     * Special characters replaced by underscores.
     */
    @Test
    void specialCharactersReplacedByUnderscores() {
        EnvConfigSource src = source(Map.of("DB_PASSWORD_SECURE", "s3cr3t"));
        assertEquals("s3cr3t", src.getValue("db.password$secure"));
    }

    /**
     * Case‑insensitive lookup via normalized name.
     */
    @Test
    void caseInsensitiveLookup() {
        EnvConfigSource src = source(Map.of("app_port", "8080"));
        assertEquals("8080", src.getValue("APP_PORT"));
    }

    /**
     * Invalid property name format throws IllegalArgumentException.
     */
    @ParameterizedTest(name = "{index}: propertyName=''{0}''")
    @ValueSource(strings = { "invalid name with spaces", "name@with#special$chars" })
    void invalidPropertyNameThrowsIAE(String propertyName) {
        EnvConfigSource src = source(Map.of("DUMMY", "value"));
        assertThrows(IllegalArgumentException.class, () -> src.getValue(propertyName));
    }

    /**
     * EnvConfigSource constructed with null environment map throws NPE.
     */
    @Test
    void nullEnvironmentMapThrowsNPEOnConstruction() {
        assertThrows(NullPointerException.class, () -> new EnvConfigSource(null, ORDINAL));
    }

    /**
     * Environment map contains null key – NPE during construction.
     */
    @Test
    void environmentMapContainsNullKeyThrowsNPE() {
        Map<String, String> env = new HashMap<>();
        env.put(null, "value");
        assertThrows(NullPointerException.class, () -> new EnvConfigSource(env, ORDINAL));
    }

    /**
     * Environment map contains null value for primary entry – lookup returns null.
     */
    @Test
    void nullValueForPrimaryEntryReturnsNull() {
        // The primary entry is present but its value is null; there are no fallbacks.
        EnvConfigSource src = source(Map.of("APP_PORT", (String) null));
        assertNull(src.getValue("APP_PORT"));
    }

    /**
     * Alternative entry is returned when primary is absent.
     */
    @Test
    void alternativeEntryReturnedWhenPrimaryAbsent() {
        // Build a source that only contains the alternative entry.
        EnvConfigSource src = source(Map.of("FOO_BAR_ALT", "alternative"));
        assertEquals("alternative", src.getValue("FOO_BAR"));
    }

    /**
     * Unknown property returns null (already covered but kept for completeness).
     */
    @Test
    void unknownPropertyReturnsNullAgain() {
        EnvConfigSource src = source(Map.of("KNOWN", "value"));
        assertNull(src.getValue("UNKNOWN_PROPERTY"));
    }
}
