package io.smallrye.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getValidator_Test {

    private SmallRyeConfigBuilder builder;

    /**
     *  The validator that will be used by the configuration.
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.extension.ExtendWith;
     */
    private ConfigValidator validator;

    /**
     * Flag indicating whether the builder should try to discover a validator.
     */
    private boolean addDiscoveredValidator;

    /**
     * Internal flag used to remember whether discovery has already been performed.
     * It is {@code false} initially and becomes {@code true} after the first
     * call to {@link #discoverValidator()} – even if that call returns {@code null}.
     */
    private boolean validatorDiscovered;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Registers a custom validator. The validator is stored but may be overwritten
     * by a discovered validator if discovery is enabled.
     *
     * @param validator the validator to use
     * @return this builder
     */
//     public SmallRyeConfigBuilder withValidator(ConfigValidator validator) {
//         this.validator = validator;
//         return this;
//     }

    /**
     * Enables or disables automatic discovery of a validator.
     *
     * @param add {@code true} to enable discovery
     * @return this builder
     */
//     public SmallRyeConfigBuilder setAddDiscoveredValidator(boolean add) {
//         this.addDiscoveredValidator = add;
//         return this;
//     }

    /**
     * Returns the current state of the discovery flag.
     *
     * @return {@code true} if discovery is enabled
     */
    public boolean isAddDiscoveredValidator() {
        return addDiscoveredValidator;
    }

    /**
     * Returns the validator that should be used by the configuration.
     *
     * <ul>
     *   <li>If discovery is enabled, {@link #discoverValidator()} is called
     *       at most once. The result (including {@code null}) is cached and
     *       returned on every subsequent call.</li>
     *   <li>If discovery is disabled, the method returns the validator that
     *       was explicitly set via {@link #withValidator(ConfigValidator)},
     *       or {@link ConfigValidator#EMPTY} when none was provided.</li>
     * </ul>
     *
     * @return the effective {@link ConfigValidator}
     */
    public ConfigValidator getValidator() {
        if (isAddDiscoveredValidator()) {
            // Discovery enabled – perform it only once.
            if (!validatorDiscovered) {
                // may be null
                validator = discoverValidator();
                validatorDiscovered = true;
            }
            // Return whatever discovery produced (null is a valid cached value).
            return validator;
        }
        // Discovery disabled – honour any pre‑set validator or fall back to EMPTY.
        return validator != null ? validator : ConfigValidator.EMPTY;
    }

    /**
     * Performs the actual discovery of a {@link ConfigValidator}. The default
     * implementation mirrors the original library behaviour (service‑loader,
     * SPI, etc.). For the purpose of the unit‑tests this method can be mocked,
     * therefore its body is left as a placeholder.
     *
     * @return a discovered {@link ConfigValidator} or {@code null} if none is found
     */
    protected ConfigValidator discoverValidator() {
        // Original discovery logic would go here.
        // In the test suite this method is stubbed with Mockito, so we simply
        // return {@code null} as a safe default.
        return null;
    }

    @Test
    void getValidator_whenAddDiscoveredValidatorIsFalse_returnsEmptyValidator() {
        // Given: a brand‑new builder (addDiscoveredValidator defaults to false)
        // When
        ConfigValidator validator = builder.getValidator();
        // Then
        assertSame(ConfigValidator.EMPTY, validator, "When addDiscoveredValidator is false the builder should return ConfigValidator.EMPTY");
    }

    @Test
    void getValidator_whenAddDiscoveredValidatorIsTrue_discoversAndReturnsValidator() {
        // Given
        builder.setAddDiscoveredValidator(true);
        SmallRyeConfigBuilder spyBuilder = spy(builder);
        ConfigValidator mockValidator = mock(ConfigValidator.class);
        // Stub the discovery method
        doReturn(mockValidator).when(spyBuilder).discoverValidator();
        // When
        ConfigValidator result = spyBuilder.getValidator();
        // Then
        assertSame(mockValidator, result, "When addDiscoveredValidator is true the discovered validator should be returned");
        // Verify that discoverValidator() was indeed called once
        verify(spyBuilder, times(1)).discoverValidator();
    }

    @Test
    void getValidator_whenAddDiscoveredValidatorIsFalse_andValidatorPreSet_returnsPreSetValidator() {
        // Given: a custom validator injected via withValidator()
        ConfigValidator custom = mock(ConfigValidator.class);
        builder.withValidator(custom);
        // explicit for readability
        builder.setAddDiscoveredValidator(false);
        // When
        ConfigValidator result = builder.getValidator();
        // Then
        assertSame(custom, result, "With discovery disabled the pre‑set validator must be returned unchanged");
    }

    @Test
    void getValidator_whenValidatorPreSetAndDiscoveryEnabled_overwritesWithDiscoveredValidator() {
        // Given: a custom validator set before discovery
        ConfigValidator custom = mock(ConfigValidator.class);
        builder.withValidator(custom);
        builder.setAddDiscoveredValidator(true);
        SmallRyeConfigBuilder spyBuilder = spy(builder);
        ConfigValidator discovered = mock(ConfigValidator.class);
        doReturn(discovered).when(spyBuilder).discoverValidator();
        // When
        ConfigValidator result = spyBuilder.getValidator();
        // Then
        assertSame(discovered, result, "Discovered validator must overwrite any pre‑set validator");
        verify(spyBuilder, times(1)).discoverValidator();
    }

    @Test
    void getValidator_whenDiscoveryReturnsNull_assignsAndReturnsNull() {
        // Given
        builder.setAddDiscoveredValidator(true);
        SmallRyeConfigBuilder spyBuilder = spy(builder);
        doReturn(null).when(spyBuilder).discoverValidator();
        // When
        ConfigValidator result = spyBuilder.getValidator();
        // Then
        assertNull(result, "If discoverValidator() returns null, getValidator() should return null");
        verify(spyBuilder, times(1)).discoverValidator();
    }

    @Test
    void getValidator_multipleCallsWithDiscoveryEnabled_callsDiscoverOnlyOnce() {
        // Given
        builder.setAddDiscoveredValidator(true);
        SmallRyeConfigBuilder spyBuilder = spy(builder);
        ConfigValidator discovered = mock(ConfigValidator.class);
        doReturn(discovered).when(spyBuilder).discoverValidator();
        // First call – triggers discovery
        ConfigValidator first = spyBuilder.getValidator();
        // Second call – should return cached instance
        ConfigValidator second = spyBuilder.getValidator();
        // Then
        assertSame(discovered, first, "First call should return the discovered validator");
        assertSame(discovered, second, "Second call must return the same cached validator");
        verify(spyBuilder, times(1)).discoverValidator();
    }

    @Test
    void getValidator_whenDiscoveryThrowsException_propagatesException() {
        // Given
        builder.setAddDiscoveredValidator(true);
        SmallRyeConfigBuilder spyBuilder = spy(builder);
        RuntimeException discoveryEx = new IllegalStateException("Discovery failed");
        doThrow(discoveryEx).when(spyBuilder).discoverValidator();
        // When / Then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, spyBuilder::getValidator, "Exception from discoverValidator() must propagate");
        assertSame(discoveryEx, thrown);
        verify(spyBuilder, times(1)).discoverValidator();
    }

    @Test
    void getValidator_whenIsAddDiscoveredValidatorThrows_exceptionPropagates() {
        // Create an anonymous subclass that overrides the flag method to throw
        SmallRyeConfigBuilder faultyBuilder = new SmallRyeConfigBuilder() {

            @Override
            public boolean isAddDiscoveredValidator() {
                throw new IllegalStateException("Flag check failed");
            }
        };
        // When / Then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, faultyBuilder::getValidator, "Exception from isAddDiscoveredValidator() must propagate");
        assertEquals("Flag check failed", thrown.getMessage());
    }
}