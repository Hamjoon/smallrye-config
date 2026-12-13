package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_withProfile_Test {

    private ConfigValue original;

    @BeforeEach
    void setupBeforeEach() {
        // Build a baseline ConfigValue that will be used in the tests
        original = ConfigValue.builder().withName("my.prop").withValue("originalValue").withRawValue("originalRaw").withConfigSourceName("TestSource").withConfigSourceOrdinal(500).withConfigSourcePosition(10).withLineNumber(42).noProblems().build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance references
        original = null;
    }

    /**
     * Supplies the three test cases required by the specification.
     *
     * @return a stream of arguments: (inputProfile, expectedProfile)
     */
    private static Stream<Arguments> profileProvider() {
        return Stream.of(// non‑null, non‑empty profile
        Arguments.of("dev", "dev"), // null profile
        Arguments.of(null, null), // empty string profile
        Arguments.of("", ""));
    }

    @Test
    void withProfileShouldReturnNewInstanceWithGivenProfile() {
        // GIVEN
        final String profile = "dev";
        // WHEN
        ConfigValue result = original.withProfile(profile);
        // THEN
        assertNotNull(result, "Resulting ConfigValue should not be null");
        assertNotSame(original, result, "withProfile should return a new ConfigValue instance");
        assertEquals(original.getName(), result.getName(), "Name must be preserved");
        assertEquals(original.getValue(), result.getValue(), "Value must be preserved");
        assertEquals(original.getRawValue(), result.getRawValue(), "Raw value must be preserved");
        assertEquals(original.getSourceName(), result.getSourceName(), "Source name must be preserved");
        assertEquals(original.getSourceOrdinal(), result.getSourceOrdinal(), "Source ordinal must be preserved");
        assertEquals(original.getConfigSourcePosition(), result.getConfigSourcePosition(), "Config source position must be preserved");
        assertEquals(original.getLineNumber(), result.getLineNumber(), "Line number must be preserved");
        assertEquals(profile, result.getProfile(), "Profile must be set to the supplied value");
    }

    @Test
    void withProfileShouldLeaveOriginalUnchanged() {
        // GIVEN
        final String profile = "test";
        // WHEN
        ConfigValue cloned = original.withProfile(profile);
        // THEN – original instance must stay untouched
        assertNull(original.getProfile(), "Original instance must not have a profile set");
        assertEquals("my.prop", original.getName(), "Original name must stay the same");
        assertEquals("originalValue", original.getValue(), "Original value must stay the same");
        assertEquals("originalRaw", original.getRawValue(), "Original raw value must stay the same");
        // AND – cloned instance reflects the profile
        assertEquals(profile, cloned.getProfile(), "Cloned instance must contain the supplied profile");
    }

    /**
     * Parameterized test that covers the three scenarios described in the JSON test case:
     * <ul>
     *   <li>Non‑null, non‑empty profile (e.g., "dev")</li>
     *   <li>Null profile</li>
     *   <li>Empty string profile</li>
     * </ul>
     *
     * For each input we assert that a new {@code ConfigValue} instance is returned,
     * the profile is set exactly as supplied, and every other attribute matches the original.
     */
    @ParameterizedTest(name = "[{index}] profile=''{0}'' → expectedProfile=''{1}''")
    @MethodSource("profileProvider")
    void withProfile_basic(String inputProfile, String expectedProfile) {
        // WHEN
        ConfigValue result = original.withProfile(inputProfile);
        // THEN – a new instance is created
        assertNotNull(result, "Resulting ConfigValue should not be null");
        assertNotSame(original, result, "withProfile must return a new ConfigValue instance");
        // AND – profile is stored exactly as expected (including null / empty)
        assertEquals(expectedProfile, result.getProfile(), "Resulting profile does not match the expected value");
        // AND – all other fields are identical to the original
        assertEquals(original.getName(), result.getName(), "Name must be preserved");
        assertEquals(original.getValue(), result.getValue(), "Value must be preserved");
        assertEquals(original.getRawValue(), result.getRawValue(), "Raw value must be preserved");
        assertEquals(original.getSourceName(), result.getSourceName(), "Source name must be preserved");
        assertEquals(original.getSourceOrdinal(), result.getSourceOrdinal(), "Source ordinal must be preserved");
        assertEquals(original.getConfigSourcePosition(), result.getConfigSourcePosition(), "Config source position must be preserved");
        assertEquals(original.getLineNumber(), result.getLineNumber(), "Line number must be preserved");
        // Problems list should be unchanged (original has none)
        assertEquals(original.getProblems(), result.getProblems(), "Problems list must be identical to the original");
        // AND – original instance stays untouched (profile still null)
        assertNull(original.getProfile(), "Original ConfigValue must not acquire a profile");
    }
}