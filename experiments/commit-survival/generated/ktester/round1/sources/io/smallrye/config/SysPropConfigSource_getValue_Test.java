package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.security.AccessControlException;
import java.security.Permission;
import java.util.stream.Stream;

class SysPropConfigSource_getValue_Test {

    private static final String TEST_KEY = "my.test.property";

    private static final String TEST_VALUE = "testValue";

    private SysPropConfigSource configSource;

    private SecurityManager originalSecurityManager;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original SecurityManager (may be null)
        originalSecurityManager = System.getSecurityManager();
        // Ensure a known property is present for the generic tests
        System.setProperty(TEST_KEY, TEST_VALUE);
        configSource = new SysPropConfigSource();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any properties that a test may have added
        System.clearProperty(TEST_KEY);
        System.clearProperty("test.existing");
        System.clearProperty("test.missing");
        System.clearProperty("test.secure");
        System.clearProperty("test.allowed");
        System.clearProperty("test.emptyValue");
        System.clearProperty("test.leadingSpace");
        System.clearProperty("test.unicode.π");
        System.clearProperty("test.special!@#$%^&*()");
        System.clearProperty("test.dynamic");
        System.clearProperty("config_ordinal");
        // Restore the original SecurityManager, if any
        System.setSecurityManager(originalSecurityManager);
        configSource = null;
    }

    /* -------------------------------------------------------------
     *  Parameterised tests for the "Standard property retrieval" group
     * ------------------------------------------------------------- */
    private static Stream<Arguments> standardRetrievalProvider() {
        return Stream.of(// existing property
        Arguments.of("test.existing", "expectedValue", null), // missing property
        Arguments.of("test.missing", null, null), // null key – we expect a NullPointerException
        Arguments.of(null, null, NullPointerException.class));
    }

    @Test
    void getValue_existingProperty_returnsCorrectValue() {
        // given – the property "my.test.property" is set to "testValue" in setupBeforeEach()
        // when
        String result = configSource.getValue(TEST_KEY);
        // then
        assertEquals(TEST_VALUE, result, "The value returned by getValue should match the system property");
    }

    @Test
    void getValue_missingProperty_returnsNull() {
        // given – a property name that has not been set
        String missingKey = "non.existent.property";
        // guarantee it is not present
        System.clearProperty(missingKey);
        // when
        String result = configSource.getValue(missingKey);
        // then
        assertNull(result, "getValue should return null when the system property is not defined");
    }

    @ParameterizedTest(name = "[{index}] key=''{0}'' expected=''{1}''")
    @MethodSource("standardRetrievalProvider")
    void getValue_standardRetrieval(String key, String expectedValue, Class<? extends Throwable> expectedException) {
        // Arrange
        if (key != null && expectedValue != null) {
            System.setProperty(key, expectedValue);
        }
        // Act & Assert
        if (expectedException != null) {
            assertThrows(expectedException, () -> configSource.getValue(key), "Expected exception for key: " + key);
        } else {
            String result = configSource.getValue(key);
            assertEquals(expectedValue, result, "Returned value should match the system property for key: " + key);
        }
    }

    /* -------------------------------------------------------------
     *  Security restrictions
     * ------------------------------------------------------------- */
    @Test
    void getValue_securityManagerDeniesAccess_propagatesAccessControlException() {
        // Arrange – set a property that will be denied
        System.setProperty("test.secure", "secureValue");
        // Install a SecurityManager that throws AccessControlException for this key
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String key) {
                if ("test.secure".equals(key)) {
                    throw new AccessControlException("Access denied for property: " + key);
                }
            }
        });
        // Act & Assert
        assertThrows(AccessControlException.class, () -> configSource.getValue("test.secure"), "AccessControlException should be propagated when the SecurityManager blocks the read");
    }

    @Test
    void getValue_securityManagerAllowsAccess_returnsValue() {
        // Arrange – permissive SecurityManager (default behaviour)
        System.setProperty("test.allowed", "allowedValue");
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // allow everything
            }
        });
        // Act
        String result = configSource.getValue("test.allowed");
        // Assert
        assertEquals("allowedValue", result, "When the SecurityManager permits access, the property value must be returned");
    }

    /* -------------------------------------------------------------
     *  Empty and whitespace keys / values
     * ------------------------------------------------------------- */
    @Test
    void getValue_emptyKey_returnsNull() {
        // System.getProperty("") returns null – the method should forward that null
        String result = configSource.getValue("");
        assertNull(result, "Empty string key should result in null");
    }

    @Test
    void getValue_keyWithEmptyValue_returnsEmptyString() {
        System.setProperty("test.emptyValue", "");
        String result = configSource.getValue("test.emptyValue");
        assertEquals("", result, "Property defined with an empty string value must return empty string");
    }

    @Test
    void getValue_keyWithLeadingWhitespace_returnsNull() {
        // No property is set with leading whitespace; System.getProperty will return null
        String result = configSource.getValue("   test.leadingSpace");
        assertNull(result, "Key containing leading whitespace should not match any property and return null");
    }

    /* -------------------------------------------------------------
     *  Unicode and special characters
     * ------------------------------------------------------------- */
    @Test
    void getValue_unicodeKey_returnsCorrectValue() {
        System.setProperty("test.unicode.π", "unicodeValue");
        String result = configSource.getValue("test.unicode.π");
        assertEquals("unicodeValue", result, "Unicode characters in the property key must be handled correctly");
    }

    @Test
    void getValue_specialCharKey_returnsCorrectValue() {
        System.setProperty("test.special!@#$%^&*()", "specialChars");
        String result = configSource.getValue("test.special!@#$%^&*()");
        assertEquals("specialChars", result, "Special characters in the property key must be handled correctly");
    }

    /* -------------------------------------------------------------
     *  Dynamic property changes
     * ------------------------------------------------------------- */
    @Test
    void getValue_dynamicChanges_reflectCurrentState() {
        // 1️⃣ First value
        System.setProperty("test.dynamic", "firstValue");
        assertEquals("firstValue", configSource.getValue("test.dynamic"), "Should return the first value that was set");
        // 2️⃣ Update the same property
        System.setProperty("test.dynamic", "secondValue");
        assertEquals("secondValue", configSource.getValue("test.dynamic"), "Should reflect the updated value after the property is changed");
        // 3️⃣ Remove the property
        System.clearProperty("test.dynamic");
        assertNull(configSource.getValue("test.dynamic"), "After clearing the property, getValue must return null");
    }
}
