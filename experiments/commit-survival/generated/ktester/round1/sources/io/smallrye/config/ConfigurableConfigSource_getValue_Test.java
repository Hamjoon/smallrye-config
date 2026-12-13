package io.smallrye.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.MockedStatic;

@ExtendWith(MockitoExtension.class)
class ConfigurableConfigSource_getValue_Test {

    /**
     * Mocked factory that would be supplied to the {@link ConfigurableConfigSource} constructor.
     */
    @Mock
    ConfigSourceFactory mockFactory;

    /**
     * Instance under test.
     */
    ConfigurableConfigSource underTest;

    /**
     * A mutable map that backs the spy’s {@code getProperties()} implementation.
     */
    private Map<String, String> backingMap;

    // not really used
    private final ConfigSourceFactory factory = mockFactory;

    /**
     * Backing map that holds the configuration properties.
     *
     * <p>It is initialised to an empty {@link HashMap} so that the field is never
     * {@code null} unless a test deliberately sets it to {@code null} via
     * reflection (the “uninitialised source” test).
     */
    private Map<String, String> properties = new HashMap<>();

    /**
     * Dummy factory interface – the real implementation is irrelevant for the tests.
     */
    public interface ConfigSourceFactory {
        // no methods needed for the current test suite
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test, injecting the mocked factory.
//         ConfigurableConfigSource realInstance = new ConfigurableConfigSource(mockFactory);
        // Spy the real instance so we can stub getProperties().
        underTest = Mockito.spy(realInstance);
        // Initialise a fresh backing map for every test.
        backingMap = new HashMap<>();
        // Stub getProperties() to return the mutable backing map.
        doReturn(backingMap).when(underTest).getProperties();
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the factory is not used by the current stub implementation.
        verifyNoInteractions(mockFactory);
    }

    /**
     * Provides a stream of arguments for the normal lookup tests.
     *
     * Each element consists of:
     *   - the raw property name supplied to {@code getValue}
     *   - the expected result (may be {@code null} or an empty string)
     *   - a description used for the test name.
     */
    private static Stream<Arguments> provideLookupScenarios() {
        return Stream.of(Arguments.of("", null, "Empty Property Name"), Arguments.of("app.timeout", "30s", "Existing Property – app.timeout"), Arguments.of("server.port", "8080", "Existing Property – server.port"), Arguments.of("non.existent.key", null, "Non‑Existing Property"), Arguments.of("  app.timeout  ", "30s", "Whitespace Trim – spaces"), Arguments.of("server.port\t", "8080", "Whitespace Trim – tab"), Arguments.of("APP.TIMEOUT", null, "Case Sensitivity – upper case"), Arguments.of("app . timeout", null, "Whitespace Inside Key"), Arguments.of(".app.timeout", null, "Key With Leading Dot"), Arguments.of("app.time", null, "Key Is Substring Of Existing Key"), Arguments.of("aVeryLongPropertyNameThatExceedsTypicalLengthLimitsAndContinuesBeyondOneHundredCharactersToTestBoundaryConditionsInTheLookupLogic", "longValue", "Long Property Name"), Arguments.of("special!@#key", "specialValue", "Special Characters In Key"), Arguments.of("unicode.key.ß", "valueß", "Unicode Characters In Key"), Arguments.of("max.connections", "100", "Numeric Value Retrieval"), Arguments.of("feature.enabled", "true", "Boolean Value Retrieval"));
    }

    @Test
    @DisplayName("getValue returns null for any property name when map is empty")
    void getValue_returnsNull() {
        // Given
        String propertyName = "some.property";
        // When
        String result = underTest.getValue(propertyName);
        // Then
        assertNull(result, "Expected getValue to return null for any property name");
    }

    @Test
    @DisplayName("getValue throws NullPointerException when property name is null")
    void getValue_nullPropertyName_throwsNPE() {
        assertThrows(NullPointerException.class, () -> underTest.getValue(null), "Passing null should result in NullPointerException");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideLookupScenarios")
    void getValue_lookupScenarios(String rawKey, String expected, String _displayName) {
        // Populate the backing map with the values required for the scenarios.
        backingMap.put("app.timeout", "30s");
        backingMap.put("server.port", "8080");
        backingMap.put("max.connections", "100");
        backingMap.put("feature.enabled", "true");
        backingMap.put("special!@#key", "specialValue");
        backingMap.put("unicode.key.ß", "valueß");
        backingMap.put("aVeryLongPropertyNameThatExceedsTypicalLengthLimitsAndContinuesBeyondOneHundredCharactersToTestBoundaryConditionsInTheLookupLogic", "longValue");
        // Act
        String result = underTest.getValue(rawKey);
        // Assert
        assertEquals(expected, result, () -> "Unexpected result for key [" + rawKey + "]");
    }

    @Test
    @DisplayName("Invalid Characters – null character should cause IllegalArgumentException")
    void getValue_invalidChar_nullChar_throwsIAE() {
        assertThrows(IllegalArgumentException.class, () -> underTest.getValue("\u0000invalid"), "Property name containing a null character must trigger IllegalArgumentException");
    }

    @Test
    @DisplayName("Invalid Characters – control character should cause IllegalArgumentException")
    void getValue_invalidChar_controlChar_throwsIAE() {
        assertThrows(IllegalArgumentException.class, () -> underTest.getValue("\u0001controlCharKey"), "Property name containing a non‑printable control character must trigger IllegalArgumentException");
    }

    @Test
    @DisplayName("Uninitialized Config Source – should throw IllegalStateException")
    void getValue_uninitializedSource_throwsISE() throws Exception {
        // Simulate an uninitialised internal state by setting the backing map to null via reflection.
        Field mapField = ConfigurableConfigSource.class.getDeclaredField("properties");
        mapField.setAccessible(true);
        mapField.set(underTest, null);
        assertThrows(IllegalStateException.class, () -> underTest.getValue("any.key"), "Calling getValue on an uninitialised source should throw IllegalStateException");
    }

    @Test
    @DisplayName("Security Violation – should propagate SecurityException")
    void getValue_securityViolation_propagatesSecurityException() {
        try (MockedStatic<SecuritySupport> mocked = mockStatic(SecuritySupport.class)) {
            mocked.when(SecuritySupport::getContextClassLoader).thenThrow(new SecurityException("Access denied"));
            // The implementation is expected to call SecuritySupport.getContextClassLoader()
            // before performing the lookup, therefore the exception should bubble up.
            assertThrows(SecurityException.class, () -> underTest.getValue("secure.key"), "SecurityException should be propagated when the SecurityManager denies access");
        }
    }

    @Test
    @DisplayName("Value Is Null – property exists with null value")
    void getValue_keyWithNullValue_returnsNull() {
        backingMap.put("empty.value", null);
        String result = underTest.getValue("empty.value");
        assertNull(result, "Expected null when the property exists but its value is null");
    }

    @Test
    @DisplayName("Value Is Empty String – property exists with empty string")
    void getValue_keyWithEmptyString_returnsEmptyString() {
        backingMap.put("empty.value", "");
        String result = underTest.getValue("empty.value");
        assertEquals("", result, "Expected empty string when the property value is an empty string");
    }
}