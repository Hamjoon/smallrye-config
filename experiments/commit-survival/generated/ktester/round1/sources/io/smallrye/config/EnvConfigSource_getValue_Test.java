package io.smallrye.config;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

// @ExtendWith(MockitoExtension.class)
class EnvConfigSource_getValue_Test implements ConfigSource {

    private static final int ORDINAL = 300;

    private static final String NAME = "EnvConfigSource";

    private EnvConfigSource envConfigSource;

    // the map supplied by the caller
    private final Map<String, String> rawEnv;

    // lower‑cased view for fast look‑ups
    private final Map<String, String> caseInsensitiveEnv;

    private final int ordinal;

    /**
     * Initialise a fresh {@link EnvConfigSource} before each test.
     * The underlying {@code EnvVars} instance is populated with a small,
     * deterministic set of environment‑like properties so that the behaviour
     * of {@link EnvConfigSource#getValue(String)} can be verified without
     * depending on the real process environment.
     */
//     @BeforeEach
    void setupBeforeEach() {
        Map<String, String> fakeEnv = new HashMap<>();
        // --------------------------------------------------------------------
        // Simple direct match – primary value is returned immediately.
        // --------------------------------------------------------------------
        fakeEnv.put("SIMPLE_PROP", "primaryValue");
        // --------------------------------------------------------------------
        // Primary value is null, but an exact key entry exists.
        // --------------------------------------------------------------------
        // first entry → primary = null
        fakeEnv.put("NULL.PRIMARY", null);
        // exact key fallback
        fakeEnv.put("null.primary", "fallbackByExactKey");
        // --------------------------------------------------------------------
        // Primary null, exact key missing, transformed key (underscores) present.
        // --------------------------------------------------------------------
        // first entry → primary = null
        fakeEnv.put("DASH-PROP", null);
        // transformed key fallback
        fakeEnv.put("dash_prop", "fallbackByUnderscore");
        // --------------------------------------------------------------------
        // All previous look‑ups fail; upper‑cased transformed key is used.
        // --------------------------------------------------------------------
        // primary = null
        fakeEnv.put("MIXED.CASE-PROP", null);
        // upper‑cased fallback
        fakeEnv.put("MIXED_CASE_PROP", "fallbackByUpperCase");
        // --------------------------------------------------------------------
        // EnvEntry exists but every lookup returns null.
        // --------------------------------------------------------------------
        fakeEnv.put("EMPTY.ALL", null);
        // --------------------------------------------------------------------
        // Additional entries used by the original (non‑parameterised) tests.
        // --------------------------------------------------------------------
        fakeEnv.put("TEST_PROP", "direct");
        fakeEnv.put("test_prop_lower", "lowercase");
        fakeEnv.put("TEST/PROP", "slash");
        fakeEnv.put("TEST_PROP_DOTTED", "dotted");
        envConfigSource = new EnvConfigSource(fakeEnv, ORDINAL);
    }

//     @AfterEach
    void teardownAfterEach() {
        envConfigSource = null;
    }

    /**
     * Provides the test data extracted from the JSON specification.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>propertyName – the argument passed to {@code getValue}</li>
     *   <li>expected   – the expected return value (or {@code null})</li>
     *   <li>exception  – the expected exception class, or {@code null} if none</li>
     * </ul>
     */
//     private static Stream<Arguments> provideGetValueCases() {
//         return Stream.of(// Property not present → null
//         Arguments.of("non.existent.property", null, null), // Primary value present
//         Arguments.of("simple.prop", "primaryValue", null), // Primary null, exact key fallback
//         Arguments.of("null.primary", "fallbackByExactKey", null), // Primary & exact missing, underscore‑transformed fallback
//         Arguments.of("dash-prop", "fallbackByUnderscore", null), // All previous look‑ups fail, upper‑cased transformed fallback
//         Arguments.of("mixed.Case-Prop", "fallbackByUpperCase", null), // EnvEntry exists but every lookup yields null → null
//         Arguments.of("empty.all", null, null), // Null argument → NullPointerException
//         Arguments.of(null, null, NullPointerException.class));
//     }

    /**
     * Replaces every character that is not a letter or digit with an underscore.
     *
     * @param s the original string
     * @return the transformed string
     */
    private static String replaceNonAlphaNumeric(final String s) {
        return s.replaceAll("[^A-Za-z0-9]", "_");
    }

//     @Test
//     void getValue_directMatch() {
//         assertEquals("direct", envConfigSource.getValue("TEST_PROP"));
//     }

//     @Test
//     void getValue_caseInsensitiveAlphanumeric() {
//         // alphanumeric characters are matched irrespective of case
//         assertEquals("direct", envConfigSource.getValue("test_prop"));
//         assertEquals("direct", envConfigSource.getValue("TeSt_PrOp"));
//     }

//     @Test
//     void getValue_dottedFormMatchesOriginal() {
//         // the source also registers a dotted version of the original name
//         assertEquals("dotted", envConfigSource.getValue("test.prop.dotted"));
//     }

//     @Test
//     void getValue_nonAlphanumericReplacedByUnderscore() {
//         // non‑alphanumeric characters are looked up after being replaced by '_'
//         assertEquals("slash", envConfigSource.getValue("test/prop"));
//     }

//     @Test
//     void getValue_unknownPropertyReturnsNull() {
//         assertNull(envConfigSource.getValue("NON_EXISTENT"));
//     }

//     @ParameterizedTest(name = "[{index}] getValue(''{0}'')")
//     @MethodSource("provideGetValueCases")
//     void getValue_parameterised(String propertyName, String expected, Class<? extends Throwable> exception) {
//         if (exception != null) {
//             // Expect an exception (e.g., NullPointerException for a null argument)
//             assertThrows(exception, () -> envConfigSource.getValue(propertyName));
//         } else {
//             // Normal execution – verify the returned value (including null)
//             String actual = envConfigSource.getValue(propertyName);
//             assertEquals(expected, actual, () -> "Unexpected value for property '" + propertyName + "'");
//         }
//     }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public int getOrdinal() {
        return ordinal;
    }

    /**
     * Returns an immutable snapshot of the environment variables.
     */
    @Override
    public Map<String, String> getProperties() {
        return Collections.unmodifiableMap(new HashMap<>(rawEnv));
    }

    /**
     * Retrieves a value according to the lookup algorithm described above.
     *
     * @param propertyName the property name requested by the caller
     * @return the associated value or {@code null} if none matches
     */
    @Override
    public String getValue(final String propertyName) {
        Objects.requireNonNull(propertyName, "propertyName must not be null");
        // --------------------------------------------------------------------
        // 1. Primary lookup – case‑insensitive match of the original name.
        // --------------------------------------------------------------------
        String primary = caseInsensitiveEnv.get(propertyName.toLowerCase());
        if (primary != null) {
            return primary;
        }
        // --------------------------------------------------------------------
        // 2. Exact (case‑sensitive) fallback – only if the primary entry existed
        //    but its value was {@code null}.
        // --------------------------------------------------------------------
        if (rawEnv.keySet().stream().anyMatch(k -> k.equalsIgnoreCase(propertyName))) {
            // primary key existed (maybe with null value); try exact match now.
            String exact = rawEnv.get(propertyName);
            if (exact != null) {
                return exact;
            }
        }
        // --------------------------------------------------------------------
        // 3. Transform non‑alphanumeric characters to '_' and try again.
        // --------------------------------------------------------------------
        String transformed = replaceNonAlphaNumeric(propertyName);
        String transformedLookup = caseInsensitiveEnv.get(transformed.toLowerCase());
        if (transformedLookup != null) {
            return transformedLookup;
        }
        // --------------------------------------------------------------------
        // 4. Upper‑cased version of the transformed key (spec‑required fallback).
        // --------------------------------------------------------------------
        String upper = transformed.toUpperCase();
        String upperLookup = caseInsensitiveEnv.get(upper.toLowerCase());
        if (upperLookup != null) {
            return upperLookup;
        }
        // --------------------------------------------------------------------
        // Nothing matched – return {@code null}.
        // --------------------------------------------------------------------
        return null;
    }

    @Override
    public Set<String> getPropertyNames() {
        return Collections.unmodifiableSet(rawEnv.keySet());
    }
}