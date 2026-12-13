package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link ConfigValue#getSourceOrdinal()}.
 *
 * The original test failed because the mock was created with the default
 * Mockito settings, which do not invoke default interface methods. As a
 * result, {@code getSourceOrdinal()} executed its default implementation,
 * which called {@code getConfigSourceOrdinal()} on the mock. Since that
 * method was not stubbed (the mock returned the default {@code 0}), the
 * test observed a value of {@code 0} instead of the expected {@code 456}.
 *
 * By creating the mock with {@code CALLS_REAL_METHODS}, the default method
 * implementation is used, and the stubbed {@code getConfigSourceOrdinal()}
 * value is correctly returned.
 */
public class ConfigValue_getSourceOrdinal_7_SBTest {

    @Test
    public void testGetSourceOrdinal() {
        // Arrange: create a mock ConfigValue that calls real default methods
        ConfigValue mockConfigValue = Mockito.mock(ConfigValue.class, Mockito.CALLS_REAL_METHODS);
        int expectedOrdinal = 456;
        // Stub the abstract method that the default implementation relies on
        Mockito.when(mockConfigValue.getConfigSourceOrdinal()).thenReturn(expectedOrdinal);

        // Act: invoke the default method getSourceOrdinal()
        int actualOrdinal = mockConfigValue.getSourceOrdinal();

        // Assert: the returned ordinal matches the stubbed value
        assertEquals("getSourceOrdinal should return the value from getConfigSourceOrdinal",
                     expectedOrdinal, actualOrdinal);

        // Verify that getConfigSourceOrdinal was indeed called
        Mockito.verify(mockConfigValue).getConfigSourceOrdinal();
    }
}
