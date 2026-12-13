package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class) // Mockito not required here but kept from template
class SysPropConfigSource_getValue_Test{

    private static final String TEST_KEY = "sysprop.test.key";
    private static final String TEST_VALUE = "testValue";

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the test property is defined before each test
        System.setProperty(TEST_KEY, TEST_VALUE);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the test property after each test to avoid side‑effects
        System.clearProperty(TEST_KEY);
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up
    }

    @Test
    void getValue_existingProperty_returnsValue() {
        // given
        SysPropConfigSource source = new SysPropConfigSource();

        // when
        String value = source.getValue(TEST_KEY);

        // then
        assertEquals(TEST_VALUE, value, "The value returned by getValue should match the system property");
    }

    @Test
    void getValue_missingProperty_returnsNull() {
        // given
        String missingKey = "sysprop.missing.key";
        // make sure the property is not set
        System.clearProperty(missingKey);
        SysPropConfigSource source = new SysPropConfigSource();

        // when
        String value = source.getValue(missingKey);

        // then
        assertNull(value, "getValue should return null when the system property is not defined");
    }
}