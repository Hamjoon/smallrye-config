package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

class SmallRyeConfigBuilder_withValidateUnknown_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        builder = null;
    }

    @Test
    void withValidateUnknownShouldEnableValidationAndStoreDefaultValue() {
        // given
        boolean validateUnknown = true;
        // when
        SmallRyeConfigBuilder returned = builder.withValidateUnknown(validateUnknown);
        // then
        assertSame(builder, returned, "Method should return the same builder instance for fluent usage");
        String expectedKey = SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN;
        String actualValue = builder.getDefaultValues().get(expectedKey);
        assertNotNull(actualValue, "Default values map should contain the validation flag");
        assertEquals(Boolean.toString(validateUnknown), actualValue, "Default value for the validation flag must match the supplied boolean");
    }

    @Test
    void withValidateUnknownShouldDisableValidationAndStoreDefaultValue() {
        // given
        boolean validateUnknown = false;
        // when
        SmallRyeConfigBuilder returned = builder.withValidateUnknown(validateUnknown);
        // then
        assertSame(builder, returned, "Method should return the same builder instance for fluent usage");
        String expectedKey = SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN;
        String actualValue = builder.getDefaultValues().get(expectedKey);
        assertNotNull(actualValue, "Default values map should contain the validation flag");
        assertEquals(Boolean.toString(validateUnknown), actualValue, "Default value for the validation flag must match the supplied boolean");
    }

    /**
     * Parameterized test that runs the same assertions for both {@code true} and {@code false}
     * values of the {@code validateUnknown} flag.
     *
     * @param flag the boolean value passed to {@code withValidateUnknown}
     */
    @ParameterizedTest(name = "withValidateUnknown({0})")
    @CsvSource({ "true", "false" })
    void withValidateUnknownPropagatesFlagAndStoresDefaultValue(boolean flag) throws Exception {
        // ----------------------------------------------------------------------
        // Arrange: replace the private {@code mappingsBuilder} with a Mockito mock
        // ----------------------------------------------------------------------
        ConfigMappingProvider.Builder mockMappingsBuilder = Mockito.mock(ConfigMappingProvider.Builder.class);
        // The builder has a public getter, but the field itself is final; we set it via reflection.
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("mappingsBuilder");
        field.setAccessible(true);
        field.set(builder, mockMappingsBuilder);
        // ----------------------------------------------------------------------
        // Act: invoke the method under test
        // ----------------------------------------------------------------------
        SmallRyeConfigBuilder returned = builder.withValidateUnknown(flag);
        // ----------------------------------------------------------------------
        // Assert: fluent API contract – the same instance is returned
        // ----------------------------------------------------------------------
        assertSame(builder, returned, "withValidateUnknown should return the same builder instance for method‑chaining");
        // ----------------------------------------------------------------------
        // Assert: the internal mappingsBuilder received exactly one call
        // ----------------------------------------------------------------------
        verify(mockMappingsBuilder, times(1)).validateUnknown(flag);
        verifyNoMoreInteractions(mockMappingsBuilder);
        // ----------------------------------------------------------------------
        // Assert: the default value is stored under the correct key
        // ----------------------------------------------------------------------
        String expectedKey = SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN;
        String actualValue = builder.getDefaultValues().get(expectedKey);
        assertNotNull(actualValue, "Default values map should contain the validation flag under key " + expectedKey);
        assertEquals(Boolean.toString(flag), actualValue, "Stored default value must match the supplied boolean flag");
    }
}
