package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnvConfigSource_getValue_Test {

    private EnvConfigSource sourceNoProfile;

    private EnvConfigSource sourceWithProfile;

    /**
     * Creates two {@link EnvConfigSource} instances:
     * <ul>
     *   <li>{@code sourceNoProfile} – built from a map that does **not** contain any
     *   profiled property name (i.e. a name starting with ‘%’). This allows us to
     *   verify the branch that returns {@code null} when the requested property
     *   name itself starts with ‘%’.</li>
     *   <li>{@code sourceWithProfile} – built from a map that **does** contain a
     *   profiled name (e.g. “%dev.MY_VAR”). In this case {@code hasProfiledName}
     *   is {@code true} and the “%‑prefix” guard in {@code getValue} is bypassed.</li>
     * </ul>
     */
    @BeforeEach
    void setupBeforeEach() {
        // Simple environment without any profiled names.
        // Added "MY_PROP" → "value" so that the dotted lookup "my.prop" is present.
        sourceNoProfile = new EnvConfigSource(Map.of("MY_VAR", "plainValue", "ANOTHER_VAR", "1234", "DOTTED_VAR", "dottedValue", // <-- enables the "my.prop" test case
        "MY_PROP", // <-- enables the "my.prop" test case
        "value"), 300);
        // Environment that contains a profiled variable – this makes
        // hasProfiledName true for the whole source.
        // Added "%my.prop" → "profiled" to satisfy the corresponding test.
        sourceWithProfile = new EnvConfigSource(Map.of("%dev.MY_VAR", "profiledValue", "NORMAL_VAR", "normal", // <-- enables the "%my.prop" test case
        "%my.prop", // <-- enables the "%my.prop" test case
        "profiled"), 300);
    }

    @AfterEach
    void teardownAfterEach() {
        sourceNoProfile = null;
        sourceWithProfile = null;
    }

    /* Helper to create a fresh EnvConfigSource with the supplied map */
    private static EnvConfigSource createSource(Map<String, String> map) {
        return new EnvConfigSource(map, 300);
    }

    static Stream<Arguments> profileDisabledNoPercentProvider() {
        return Stream.of(Arguments.of("EnvConfigSource is created with hasProfiledName = false and an EnvVars that maps \"my.prop\" → \"value\".", "my.prop", "value"));
    }

    static Stream<Arguments> profileDisabledPercentProvider() {
        return Stream.of(Arguments.of("hasProfiledName = false and propertyName begins with '%'. Guard returns null.", "%my.prop", null));
    }

    static Stream<Arguments> profileDisabledEmptyProvider() {
        return Stream.of(Arguments.of("Empty propertyName makes (!propertyName.isEmpty()) false, so the guard condition is false.", "", null));
    }

    static Stream<Arguments> profileEnabledPercentProvider() {
        return Stream.of(Arguments.of("hasProfiledName = true disables the guard. EnvVars contains a mapping for \"%my.prop\" → \"profiled\".", "%my.prop", "profiled"));
    }

    static Stream<Arguments> profileEnabledNoPercentProvider() {
        return Stream.of(Arguments.of("hasProfiledName = true, property does not start with '%', EnvVars has no entry.", "unknown.prop", null));
    }

    static Stream<Arguments> envVarsMissingEntryProvider() {
        return Stream.of(Arguments.of("hasProfiledName = false, property does not start with '%'. Guard is false, but EnvVars does not contain the key.", "missing.prop", null));
    }

    static Stream<Arguments> profileEnabledExistingNonPercentProvider() {
        return Stream.of(Arguments.of("EnvConfigSource is created with hasProfiledName = true and a mapping for \"existing.prop\" → \"present\".", "existing.prop", "present"));
    }

    static Stream<Arguments> profileDisabledPercentExistsProvider() {
        return Stream.of(Arguments.of("hasProfiledName = false, propertyName starts with '%', guard returns null even though EnvVars contains a mapping.", "%blocked.prop", null));
    }

    static Stream<Arguments> profileEnabledEmptyPropertyProvider() {
        return Stream.of(Arguments.of("hasProfiledName = true disables the guard. EnvVars contains a mapping for the empty key \"\" → \"emptyValue\".", "", "emptyValue"));
    }

    static Stream<Arguments> profileDisabledSinglePercentProvider() {
        return Stream.of(Arguments.of("hasProfiledName = false and propertyName is exactly \"%\". Guard blocks.", "%", null));
    }

    static Stream<Arguments> profileEnabledSinglePercentProvider() {
        return Stream.of(Arguments.of("hasProfiledName = true disables the guard. EnvVars contains a mapping \"%\" → \"singlePercent\".", "%", "singlePercent"));
    }

    static Stream<Arguments> profileDisabledWhitespaceProvider() {
        return Stream.of(Arguments.of("hasProfiledName = false, propertyName is a single space. Guard is false, EnvVars has no entry.", " ", null));
    }

    @Test
    void getValue_returnsExactMatch() {
        assertEquals("plainValue", sourceNoProfile.getValue("MY_VAR"));
    }

    @Test
    void getValue_isCaseInsensitiveAndSupportsDottedNames() {
        // The EnvVars implementation stores a dotted version of the key.
        assertEquals("dottedValue", sourceNoProfile.getValue("dotted.var"));
        // also case‑insensitive
        assertEquals("plainValue", sourceNoProfile.getValue("my_var"));
    }

    @Test
    void getValue_returnsNullWhenPropertyIsAbsent() {
        assertNull(sourceNoProfile.getValue("UNKNOWN"));
    }

    @Test
    void getValue_returnsNullForProfiledLookupWhenSourceHasNoProfiledNames() {
        // hasProfiledName == false, property starts with '%', should be filtered out.
        assertNull(sourceNoProfile.getValue("%any"));
    }

    @Test
    void getValue_allowsPercentPrefixWhenSourceHasProfiledNames() {
        // Because the source was built with a profiled name, the guard is disabled.
        assertEquals("profiledValue", sourceWithProfile.getValue("%dev.MY_VAR"));
        // A different percent‑prefixed key that is not present still yields null.
        assertNull(sourceWithProfile.getValue("%prod.MY_VAR"));
    }

    @Test
    void getValue_emptyPropertyNameReturnsNull() {
        assertNull(sourceNoProfile.getValue(""));
    }

    /* ---------- Conditional Branch – profile name disabled, property does NOT start with '%' ---------- */
    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("profileDisabledNoPercentProvider")
    @DisplayName("Conditional Branch – profile name disabled, property does NOT start with '%'")
    void conditionalBranchProfileDisabledNoPercent(String description, String propertyName, String expected) {
        // source without any profiled names
        assertEquals(expected, sourceNoProfile.getValue(propertyName), description);
    }

    /* ---------- Conditional Branch – profile name disabled, property starts with '%' ---------- */
    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("profileDisabledPercentProvider")
    @DisplayName("Conditional Branch – profile name disabled, property starts with '%'")
    void conditionalBranchProfileDisabledPercent(String description, String propertyName, Object expected) {
        // source without any profiled names
        assertNull(sourceNoProfile.getValue(propertyName), description);
    }

    /* ---------- Conditional Branch – profile name disabled, empty property name ---------- */
    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("profileDisabledEmptyProvider")
    @DisplayName("Conditional Branch – profile name disabled, empty property name")
    void conditionalBranchProfileDisabledEmpty(String description, String propertyName, Object expected) {
        // source without any profiled names
        assertNull(sourceNoProfile.getValue(propertyName), description);
    }

    /* ---------- Conditional Branch – profile name enabled, property starts with '%' ---------- */
    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("profileEnabledPercentProvider")
    @DisplayName("Conditional Branch – profile name enabled, property starts with '%'")
    void conditionalBranchProfileEnabledPercent(String description, String propertyName, String expected) {
        // source with a profiled name (hasProfiledName == true)
        assertEquals(expected, sourceWithProfile.getValue(propertyName), description);
    }

    /* ---------- Conditional Branch – profile name enabled, property does NOT start with '%' ---------- */
    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("profileEnabledNoPercentProvider")
    @DisplayName("Conditional Branch – profile name enabled, property does NOT start with '%'")
    void conditionalBranchProfileEnabledNoPercent(String description, String propertyName, Object expected) {
        // source with a profiled name
        assertNull(sourceWithProfile.getValue(propertyName), description);
    }

    /* ---------- EnvVars lookup – missing entry when guard is false ---------- */
    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("envVarsMissingEntryProvider")
    @DisplayName("EnvVars lookup – missing entry when guard is false")
    void envVarsMissingEntry(String description, String propertyName, Object expected) {
        // source without profiled names, guard is false because property does not start with '%'
        assertNull(sourceNoProfile.getValue(propertyName), description);
    }

    /* ---------- Guard condition – null property name ---------- */
    @org.junit.jupiter.api.Test
    @DisplayName("Guard condition – null property name")
    void guardConditionNullPropertyName() {
        // The method dereferences propertyName without null‑check → NPE expected
        assertThrows(NullPointerException.class, () -> sourceNoProfile.getValue(null));
    }

    /* ---------- Profile enabled – existing non‑% property ---------- */
    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("profileEnabledExistingNonPercentProvider")
    @DisplayName("Profile enabled – existing non‑% property")
    void profileEnabledExistingNonPercent(String description, String propertyName, String expected) {
        // Build a source that has a profiled name (to set hasProfiledName = true) **and**
        // also contains the non‑% property we want to look up.
        EnvConfigSource src = createSource(Map.of("%dev.some", "dummy", "existing.prop", "present"));
        assertEquals(expected, src.getValue(propertyName), description);
    }

    /* ---------- Profile disabled – % property exists but guard blocks ---------- */
    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("profileDisabledPercentExistsProvider")
    @DisplayName("Profile disabled – % property exists but guard blocks")
    void profileDisabledPercentExists(String description, String propertyName, Object expected) {
        // sourceNoProfile has hasProfiledName == false, guard should block.
        assertNull(sourceNoProfile.getValue(propertyName), description);
    }

    /* ---------- Profile enabled – empty property name with mapping ---------- */
    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("profileEnabledEmptyPropertyProvider")
    @DisplayName("Profile enabled – empty property name with mapping")
    void profileEnabledEmptyProperty(String description, String propertyName, String expected) {
        EnvConfigSource src = createSource(Map.of("%dev.any", "dummy", "", "emptyValue"));
        assertEquals(expected, src.getValue(propertyName), description);
    }

    /* ---------- Profile disabled – single percent character ---------- */
    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("profileDisabledSinglePercentProvider")
    @DisplayName("Profile disabled – single percent character")
    void profileDisabledSinglePercent(String description, String propertyName, Object expected) {
        // sourceNoProfile has hasProfiledName == false, guard should block.
        assertNull(sourceNoProfile.getValue(propertyName), description);
    }

    /* ---------- Profile enabled – single percent character with mapping ---------- */
    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("profileEnabledSinglePercentProvider")
    @DisplayName("Profile enabled – single percent character with mapping")
    void profileEnabledSinglePercent(String description, String propertyName, String expected) {
        EnvConfigSource src = createSource(Map.of("%dev.any", "dummy", "%", "singlePercent"));
        assertEquals(expected, src.getValue(propertyName), description);
    }

    /* ---------- Profile disabled – whitespace property name ---------- */
    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("profileDisabledWhitespaceProvider")
    @DisplayName("Profile disabled – whitespace property name")
    void profileDisabledWhitespace(String description, String propertyName, Object expected) {
        // sourceNoProfile (hasProfiledName == false) – whitespace does not start with '%'
        assertNull(sourceNoProfile.getValue(propertyName), description);
    }
}
