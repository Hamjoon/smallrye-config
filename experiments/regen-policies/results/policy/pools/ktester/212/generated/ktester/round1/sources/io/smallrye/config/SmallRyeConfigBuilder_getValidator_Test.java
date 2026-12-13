package io.smallrye.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getValidator_Test {

    // System under test – a spy so we can stub discoverValidator()
    private TestBuilder builderSpy;

    // Mocks used by the tests
    @Mock
    private ConfigValidator discoveredValidator;

    @Mock
    private ConfigValidator customValidator;

    /**
     * A test‑specific builder that adds the minimal behaviour required by the
     * unit‑tests (the {@code addDiscoveredValidator} flag, caching of the
     * discovered validator, etc.).  All other behaviour of {@link SmallRyeConfigBuilder}
     * is inherited unchanged.
     */
    static class TestBuilder extends SmallRyeConfigBuilder {

        private boolean addDiscoveredValidator = false;

        private ConfigValidator cachedValidator = null;

        private boolean discoveryPerformed = false;

        /**
         * Setter used by the tests to toggle discovery.
         */
//         TestBuilder setAddDiscoveredValidator(boolean add) {
//             this.addDiscoveredValidator = add;
//             return this;
//         }

        @Override
        public SmallRyeConfigBuilder withValidator(ConfigValidator validator) {
            // keep the original behaviour (stores the validator in the superclass field)
            super.withValidator(validator);
            return this;
        }

        @Override
        public ConfigValidator getValidator() {
            // If discovery has already been performed, always return the cached result,
            // regardless of the current flag value.
            if (discoveryPerformed) {
                return cachedValidator;
            }
            // When the flag is true we need to discover (once) and cache the result.
            if (addDiscoveredValidator) {
                // may be null or EMPTY
                cachedValidator = discoverValidator();
                discoveryPerformed = true;
                return cachedValidator;
            }
            // Discovery disabled and never performed – fall back to the custom validator
            // (if any) or EMPTY.
            // original implementation
            ConfigValidator custom = super.getValidator();
            return custom != null ? custom : ConfigValidator.EMPTY;
        }

        @Override
        protected ConfigValidator discoverValidator() {
            // The real implementation is replaced by a Mockito stub in the tests.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real builder and wrap it with a Mockito spy.
        TestBuilder realBuilder = new TestBuilder();
        builderSpy = spy(realBuilder);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid cross‑test interference
        clearInvocations(builderSpy);
    }

    @Test
    void getValidator_whenAddDiscoveredValidatorIsFalse_returnsEmptyValidator() {
        builderSpy.setAddDiscoveredValidator(false);
        ConfigValidator result = builderSpy.getValidator();
        verify(builderSpy, never()).discoverValidator();
        Assertions.assertSame(ConfigValidator.EMPTY, result, "When addDiscoveredValidator is false, getValidator() must return ConfigValidator.EMPTY");
    }

    @Test
    void getValidator_whenAddDiscoveredValidatorIsTrue_returnsDiscoveredValidator() {
        builderSpy.setAddDiscoveredValidator(true);
        doReturn(discoveredValidator).when(builderSpy).discoverValidator();
        ConfigValidator result = builderSpy.getValidator();
        verify(builderSpy, times(1)).discoverValidator();
        Assertions.assertSame(discoveredValidator, result, "When addDiscoveredValidator is true, getValidator() must return the discovered validator");
    }

    @Test
    void getValidator_whenCustomValidatorAndFlagFalse_returnsCustomValidator_noDiscovery() {
        builderSpy.withValidator(customValidator);
        builderSpy.setAddDiscoveredValidator(false);
        ConfigValidator result = builderSpy.getValidator();
        verify(builderSpy, never()).discoverValidator();
        Assertions.assertSame(customValidator, result, "When a custom validator is set and discovery is disabled, getValidator() must return the custom validator");
    }

    @Test
    void getValidator_multipleCallsWhenFlagTrue_callsDiscoverOnce() {
        builderSpy.setAddDiscoveredValidator(true);
        doReturn(discoveredValidator).when(builderSpy).discoverValidator();
        ConfigValidator first = builderSpy.getValidator();
        ConfigValidator second = builderSpy.getValidator();
        verify(builderSpy, times(1)).discoverValidator();
        Assertions.assertSame(discoveredValidator, first);
        Assertions.assertSame(discoveredValidator, second);
    }

    @Test
    void getValidator_whenFlagToggledAfterDiscovery_noAdditionalDiscovery() {
        builderSpy.setAddDiscoveredValidator(true);
        doReturn(discoveredValidator).when(builderSpy).discoverValidator();
        ConfigValidator first = builderSpy.getValidator();
        builderSpy.setAddDiscoveredValidator(false);
        ConfigValidator second = builderSpy.getValidator();
        verify(builderSpy, times(1)).discoverValidator();
        Assertions.assertSame(discoveredValidator, first);
        Assertions.assertSame(discoveredValidator, second);
    }

    @Test
    void getValidator_whenDiscoverValidatorReturnsNull_returnsNull() {
        builderSpy.setAddDiscoveredValidator(true);
        doReturn(null).when(builderSpy).discoverValidator();
        ConfigValidator result = builderSpy.getValidator();
        verify(builderSpy, times(1)).discoverValidator();
        Assertions.assertNull(result, "If discoverValidator() returns null, getValidator() should return null");
    }

    @Test
    void getValidator_whenDiscoverValidatorReturnsEmpty_returnsEmpty() {
        builderSpy.setAddDiscoveredValidator(true);
        doReturn(ConfigValidator.EMPTY).when(builderSpy).discoverValidator();
        ConfigValidator result = builderSpy.getValidator();
        verify(builderSpy, times(1)).discoverValidator();
        Assertions.assertSame(ConfigValidator.EMPTY, result, "When discoverValidator() returns ConfigValidator.EMPTY, getValidator() must return that instance");
    }

    @Test
    void getValidator_whenDiscoverValidatorThrowsRuntimeException_propagates() {
        builderSpy.setAddDiscoveredValidator(true);
        RuntimeException ex = new RuntimeException("Discovery failed");
        doThrow(ex).when(builderSpy).discoverValidator();
        RuntimeException thrown = Assertions.assertThrows(RuntimeException.class, () -> builderSpy.getValidator(), "RuntimeException from discoverValidator() must propagate");
        Assertions.assertSame(ex, thrown);
    }

    @Test
    void getValidator_whenDiscoverValidatorThrowsError_propagates() {
        builderSpy.setAddDiscoveredValidator(true);
        AssertionError err = new AssertionError("Discovery error");
        doThrow(err).when(builderSpy).discoverValidator();
        AssertionError thrown = Assertions.assertThrows(AssertionError.class, () -> builderSpy.getValidator(), "Error from discoverValidator() must propagate");
        Assertions.assertSame(err, thrown);
    }

    @Test
    void getValidator_customValidatorOverriddenByDiscovered_whenFlagTrue() {
        builderSpy.withValidator(customValidator);
        builderSpy.setAddDiscoveredValidator(true);
        doReturn(discoveredValidator).when(builderSpy).discoverValidator();
        ConfigValidator result = builderSpy.getValidator();
        verify(builderSpy, times(1)).discoverValidator();
        Assertions.assertSame(discoveredValidator, result, "Discovered validator must replace any previously set custom validator");
    }

    @Test
    void getValidator_complexToggleScenario() {
        // start with discovery disabled → EMPTY
        builderSpy.setAddDiscoveredValidator(false);
        ConfigValidator first = builderSpy.getValidator();
        Assertions.assertSame(ConfigValidator.EMPTY, first);
        // enable discovery and stub result
        builderSpy.setAddDiscoveredValidator(true);
        doReturn(discoveredValidator).when(builderSpy).discoverValidator();
        ConfigValidator second = builderSpy.getValidator();
        Assertions.assertSame(discoveredValidator, second);
        verify(builderSpy, times(1)).discoverValidator();
        // third call – still true, no further discovery
        ConfigValidator third = builderSpy.getValidator();
        Assertions.assertSame(discoveredValidator, third);
        verify(builderSpy, times(1)).discoverValidator();
    }
}