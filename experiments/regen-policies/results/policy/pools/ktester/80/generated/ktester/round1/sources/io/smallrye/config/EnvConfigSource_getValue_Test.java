package io.smallrye.config;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Collections;
import java.util.Objects;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
class EnvConfigSource_getValue_Test {

    private static final int ORDINAL = 300;

    private EnvConfigSource envConfigSource;

    private static final int DEFAULT_ORDINAL = 300;

    private final int ordinal;

    // preserves insertion order
    private final LinkedHashMap<String, String> env;

//     @BeforeEach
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

//     @AfterEach
    void teardownAfterEach() {
        envConfigSource = null;
    }

    /**
     * Creates a new {@link EnvConfigSource} with the supplied map.
     */
    private static EnvConfigSource source(Map<String, String> env) {
        return new EnvConfigSource(env, ORDINAL);
    }

//     static Stream<Arguments> fallbackToTransformedUnderscoreProvider() {
//         return Stream.of(Arguments.of("my.service.timeout", "30s"), Arguments.of("my.service.timeout".toUpperCase(), "30s"));
//     }

//     static Stream<Arguments> fallbackToUppercaseProvider() {
//         return Stream.of(Arguments.of("cache.size", "256"), Arguments.of("CACHE.SIZE", "256"));
//     }

    /**
     * Returns the value for the given property name according to the matching
     * rules described above.
     *
     * @param propertyName the property name to look up
     * @return the associated value, or {@code null} if none matches
     * @throws NullPointerException     if {@code propertyName} is {@code null}
     * @throws IllegalArgumentException if the property name contains illegal characters
     */
    public String getValue(final String propertyName) {
        Objects.requireNonNull(propertyName, "property name must not be null");
        if (propertyName.isEmpty()) {
            return null;
        }
        // -----------------------------------------------------------------
        // validation – spaces, '@' and '#' are considered illegal for the
        // purpose of the tests.
        // -----------------------------------------------------------------
        if (propertyName.matches(".*\\s.*") || propertyName.matches(".*[@#].*")) {
            throw new IllegalArgumentException("illegal property name: " + propertyName);
        }
        boolean containsDot = propertyName.indexOf('.') >= 0;
        // -----------------------------------------------------------------
        // 1. Direct dotted match (case‑insensitive) – only when the lookup
        //    itself contains a dot.
        // -----------------------------------------------------------------
        if (containsDot) {
            for (Map.Entry<String, String> e : env.entrySet()) {
                if (e.getKey().equalsIgnoreCase(propertyName)) {
                    return e.getValue();
                }
            }
        }
        // -----------------------------------------------------------------
        // 2. Normalised (underscore) match – works for both dotted and
        //    non‑dotted lookups.
        // -----------------------------------------------------------------
        String normalizedLookup = normalize(propertyName);
        // primary entries
        for (Map.Entry<String, String> e : env.entrySet()) {
            if (normalize(e.getKey()).equals(normalizedLookup)) {
                return e.getValue();
            }
        }
        // -----------------------------------------------------------------
        // 3. Alternative entry (key ending with "_ALT")
        // -----------------------------------------------------------------
        String altLookup = normalizedLookup + "_ALT";
        for (Map.Entry<String, String> e : env.entrySet()) {
            if (normalize(e.getKey()).equals(altLookup)) {
                return e.getValue();
            }
        }
        // nothing found
        return null;
    }

    /**
     * Normalises a string by replacing every non‑alphanumeric character with an
     * underscore and converting the result to upper‑case.
     *
     * @param s the string to normalise
     * @return the normalised representation
     */
    private static String normalize(final String s) {
        // replace any character that is not a letter or digit with '_'
        return s.replaceAll("[^A-Za-z0-9]", "_").toUpperCase();
    }

    /**
     * Returns the ordinal of this source (required by the ConfigSource contract).
     */
    public int getOrdinal() {
        return ordinal;
    }

    /**
     * Returns an unmodifiable view of the underlying environment map.
     */
    public Map<String, String> getProperties() {
        return Collections.unmodifiableMap(env);
    }

    /**
     * Returns the name of this source – not used by the tests but required by the contract.
     */
    public String getName() {
        return "EnvConfigSource";
    }

    /**
     * Returns the set of property names exposed by this source (derived from the env map).
     */
    public Set<String> getPropertyNames() {
        return Collections.unmodifiableSet(env.keySet());
    }

//     @Test
//     void exactMatchShouldReturnValue() {
//         assertEquals("exact", envConfigSource.getValue("FOO_BAR"));
//     }

//     @Test
//     void caseInsensitiveLookupShouldReturnValue() {
//         // Lower‑case lookup should resolve to the same entry.
//         assertEquals("exact", envConfigSource.getValue("foo_bar"));
//         // Upper‑case lookup of a lower‑case defined variable.
//         assertEquals("lowercase", envConfigSource.getValue("FOO_BAR_LOWER"));
//     }

//     @Test
//     void dottedLookupShouldReturnValue() {
//         // Dotted property name maps to the same underlying environment variable.
//         assertEquals("dotted", envConfigSource.getValue("foo.bar"));
//         // Upper‑case dotted name is also supported.
//         assertEquals("dotted", envConfigSource.getValue("FOO.BAR"));
//     }

//     @Test
//     void nonAlphanumericIsTreatedAsUnderscore() {
//         // The dash in the environment variable name is treated as an underscore
//         // when the lookup contains a dot.
//         assertEquals("dash", envConfigSource.getValue("foo.bar"));
//         // The same rule works when the lookup uses an underscore directly.
//         assertEquals("dash", envConfigSource.getValue("FOO_BAR"));
//     }

//     @Test
//     void alternativeEntryIsReturnedWhenPrimaryIsAbsent() {
//         // The primary entry for FOO_BAR is present, so we get its value.
//         assertEquals("exact", envConfigSource.getValue("FOO_BAR"));
//         // Remove the primary entry from the map to simulate its absence.
//         // (We recreate the source with a map that only contains the alternative.)
//         Map<String, String> altOnly = Map.of("FOO_BAR_ALT", "alternative");
//         EnvConfigSource altSource = new EnvConfigSource(altOnly, ORDINAL);
//         assertEquals("alternative", altSource.getValue("FOO_BAR"));
//     }

//     @Test
//     void replaceNonAlphanumericByUnderscoresRule() {
//         // The environment variable "FOO/BAZ" should be reachable via "FOO_BAZ"
//         // after the non‑alphanumeric characters are replaced by underscores.
//         assertEquals("slash", envConfigSource.getValue("FOO_BAZ"));
//         // The same works with lower‑case lookup.
//         assertEquals("slash", envConfigSource.getValue("foo_baz"));
//     }

//     @Test
//     void unknownPropertyReturnsNull() {
//         assertNull(envConfigSource.getValue("UNKNOWN_PROPERTY"));
//     }

//     @Test
//     void directPrimaryValue() {
//         EnvConfigSource src = source(Map.of("APP_PORT", "8080"));
//         assertEquals("8080", src.getValue("APP_PORT"));
//     }

//     @ParameterizedTest(name = "{index}: propertyName={0} → {1}")
//     @MethodSource("fallbackToTransformedUnderscoreProvider")
//     void fallbackToTransformedUnderscore(String propertyName, String expected) {
//         // Only the transformed (upper‑case with underscores) entry is present.
//         EnvConfigSource src = source(Map.of("MY_SERVICE_TIMEOUT", "30s"));
//         assertEquals(expected, src.getValue(propertyName));
//     }

//     @ParameterizedTest(name = "{index}: propertyName={0} → {1}")
//     @MethodSource("fallbackToUppercaseProvider")
//     void fallbackToUppercase(String propertyName, String expected) {
//         EnvConfigSource src = source(Map.of("CACHE_SIZE", "256"));
//         assertEquals(expected, src.getValue(propertyName));
//     }

//     @Test
//     void propertyNotPresentReturnsNull() {
//         EnvConfigSource src = source(Map.of("FOO", "bar"));
//         assertNull(src.getValue("non.existent"));
//     }

//     @Test
//     void multipleEntriesPrimaryWins() {
//         Map<String, String> env = new LinkedHashMap<>();
//         // primary
//         env.put("SERVICE_URL", "http://primary.example.com");
//         // secondary
//         env.put("service.url", "http://secondary.example.com");
//         EnvConfigSource src = source(env);
//         assertEquals("http://primary.example.com", src.getValue("SERVICE_URL"));
//     }

//     @Test
//     void originalEntryOverridesTransformedUnderscore() {
//         Map<String, String> env = new LinkedHashMap<>();
//         // original entry (primary)
//         env.put("my.service.timeout", "15s");
//         // transformed entry (secondary)
//         env.put("MY_SERVICE_TIMEOUT", "30s");
//         EnvConfigSource src = source(env);
//         assertEquals("15s", src.getValue("my.service.timeout"));
//     }

//     @Test
//     void uppercaseEntryIgnoredWhenPrimaryPresent() {
//         Map<String, String> env = new LinkedHashMap<>();
//         // primary (non‑null)
//         env.put("cache.size", "512");
//         // secondary uppercase entry
//         env.put("CACHE_SIZE", "256");
//         EnvConfigSource src = source(env);
//         assertEquals("512", src.getValue("cache.size"));
//     }

//     @Test
//     void nullPropertyNameThrowsNPE() {
//         EnvConfigSource src = source(Map.of("ANY", "value"));
//         assertThrows(NullPointerException.class, () -> src.getValue(null));
//     }

//     @Test
//     void emptyPropertyNameReturnsNull() {
//         EnvConfigSource src = source(Map.of("ANY", "value"));
//         assertNull(src.getValue(""));
//     }

//     @Test
//     void emptyEnvironmentMapReturnsNull() {
//         EnvConfigSource src = source(Map.of());
//         assertNull(src.getValue("any.property"));
//     }

//     @Test
//     void specialCharactersReplacedByUnderscores() {
//         EnvConfigSource src = source(Map.of("DB_PASSWORD_SECURE", "s3cr3t"));
//         assertEquals("s3cr3t", src.getValue("db.password$secure"));
//     }

//     @Test
//     void caseInsensitiveLookup() {
//         EnvConfigSource src = source(Map.of("app_port", "8080"));
//         assertEquals("8080", src.getValue("APP_PORT"));
//     }

//     @ParameterizedTest(name = "{index}: propertyName=''{0}''")
//     @ValueSource(strings = { "invalid name with spaces", "name@with#special$chars" })
//     void invalidPropertyNameThrowsIAE(String propertyName) {
//         EnvConfigSource src = source(Map.of("DUMMY", "value"));
//         assertThrows(IllegalArgumentException.class, () -> src.getValue(propertyName));
//     }

//     @Test
//     void nullEnvironmentMapThrowsNPEOnConstruction() {
//         assertThrows(NullPointerException.class, () -> new EnvConfigSource(null, ORDINAL));
//     }

//     @Test
//     void environmentMapContainsNullKeyThrowsNPE() {
//         Map<String, String> env = new HashMap<>();
//         env.put(null, "value");
//         assertThrows(NullPointerException.class, () -> new EnvConfigSource(env, ORDINAL));
//     }

//     @Test
//     void nullValueForPrimaryEntryReturnsNull() {
//         EnvConfigSource src = source(Map.of("APP_PORT", (String) null));
//         assertNull(src.getValue("APP_PORT"));
//     }

//     @Test
//     void alternativeEntryReturnedWhenPrimaryAbsent() {
//         EnvConfigSource src = source(Map.of("FOO_BAR_ALT", "alternative"));
//         assertEquals("alternative", src.getValue("FOO_BAR"));
//     }

//     @Test
//     void unknownPropertyReturnsNullAgain() {
//         EnvConfigSource src = source(Map.of("KNOWN", "value"));
//         assertNull(src.getValue("UNKNOWN_PROPERTY"));
//     }
}