import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getValidator_Test {

    /**
     * Builder that caches the validator returned by {@code discoverValidator()}
     * and toggles the {@code addDiscoveredValidator} flag after the first call.
     */
//     class CachingBuilder extends SmallRyeConfigBuilder {

        private final AtomicInteger discoverCalls = new AtomicInteger();

        private final AtomicInteger flagCalls = new AtomicInteger();

//         @Override
//         ConfigValidator discoverValidator() {
//             discoverCalls.incrementAndGet();
//             return mock(ConfigValidator.class);
//         }

        @Override
        public boolean isAddDiscoveredValidator() {
            // first call -> true, subsequent calls -> false
            return flagCalls.getAndIncrement() == 0;
        }

        int getDiscoverCalls() {
            return discoverCalls.get();
        }
    }

    /**
     * Builder that returns a different validator on successive calls to
     * {@code discoverValidator()}, but the flag disables discovery after the
     * first call, so the validator must be cached.
     */
//     class SwitchingBuilder extends SmallRyeConfigBuilder {

        private final AtomicInteger discoverCalls = new AtomicInteger();

        private final AtomicInteger flagCalls = new AtomicInteger();

//         private final ConfigValidator first = mock(ConfigValidator.class);

//         private final ConfigValidator second = mock(ConfigValidator.class);

//         @Override
//         ConfigValidator discoverValidator() {
//             discoverCalls.incrementAndGet();
//             // return a different instance each time discoverValidator() is called
//             return discoverCalls.get() == 1 ? first : second;
//         }

        @Override
        public boolean isAddDiscoveredValidator() {
            // true only on first getValidator() call
            return flagCalls.getAndIncrement() == 0;
        }

        int getDiscoverCalls() {
            return discoverCalls.get();
        }
    }

    /**
     * Builder whose {@code discoverValidator()} method always returns {@code null}.
     */
//     class NullReturningBuilder extends SmallRyeConfigBuilder {

        private final AtomicInteger discoverCalls = new AtomicInteger();

//         @Override
//         ConfigValidator discoverValidator() {
//             discoverCalls.incrementAndGet();
//             // always null
//             return null;
//         }

        int getDiscoverCalls() {
            return discoverCalls.get();
        }
    }

    /**
     * Builder that throws an exception when checking the discovery flag.
     */
//     class ExceptionFlagBuilder extends SmallRyeConfigBuilder {

        @Override
        public boolean isAddDiscoveredValidator() {
            throw new IllegalStateException("flag check failed");
        }
    }

    // always null
    @Test
    void testGetValidatorWhenAddDiscoveredValidatorDisabled() {
        // By default the builder does not add a discovered validator
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ConfigValidator validator = builder.getValidator();
        assertNotNull(validator, "Validator should never be null");
        // The default validator is the EMPTY instance
        assertSame(ConfigValidator.EMPTY, validator, "When addDiscoveredValidator is false the EMPTY validator must be returned");
    }

    @Test
    void testGetValidatorWhenAddDiscoveredValidatorEnabled() {
        // Spy the builder so we can stub discoverValidator()
        SmallRyeConfigBuilder builder = spy(new SmallRyeConfigBuilder());
        ConfigValidator mockValidator = mock(ConfigValidator.class);
        // Stub the package‑private discoverValidator() method
        doReturn(mockValidator).when(builder).discoverValidator();
        // Enable the discovered‑validator flag
        builder.setAddDiscoveredValidator(true);
        ConfigValidator validator = builder.getValidator();
        // The builder should have used discoverValidator() and returned the mock
        assertSame(mockValidator, validator, "When addDiscoveredValidator is true the validator returned by discoverValidator() must be used");
        // Verify that discoverValidator() was indeed invoked
        verify(builder, times(1)).discoverValidator();
    }

    @Test
    void testGetValidatorWhenDiscoverValidatorReturnsNull() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder() {

            @Override
            ConfigValidator discoverValidator() {
                // simulate a service that returns null
                return null;
            }
        };
        builder.setAddDiscoveredValidator(true);
        ConfigValidator validator = builder.getValidator();
        assertNull(validator, "Validator should be null when discoverValidator() returns null");
    }

    @Test
    void testGetValidatorWhenDiscoverValidatorThrowsException() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder() {

            @Override
            ConfigValidator discoverValidator() {
                throw new RuntimeException("discover failed");
            }
        };
        builder.setAddDiscoveredValidator(true);
        RuntimeException ex = assertThrows(RuntimeException.class, builder::getValidator, "Exception from discoverValidator() must propagate");
        assertEquals("discover failed", ex.getMessage());
    }

    @Test
    void testGetValidatorAfterWithValidatorWhenDiscoveredDisabled() {
        ConfigValidator custom = mock(ConfigValidator.class);
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().withValidator(custom);
        // do NOT enable discovered validator
        ConfigValidator validator = builder.getValidator();
        assertSame(custom, validator, "When a validator is set via withValidator() and discovery is disabled, the set validator must be returned");
    }

    @Test
    void testGetValidatorAfterWithValidatorWhenDiscoveredEnabled() {
        ConfigValidator explicit = mock(ConfigValidator.class);
        ConfigValidator discovered = mock(ConfigValidator.class);
        SmallRyeConfigBuilder builder = spy(new SmallRyeConfigBuilder().withValidator(explicit));
        // make discoverValidator() return the discovered instance
        doReturn(discovered).when(builder).discoverValidator();
        builder.setAddDiscoveredValidator(true);
        ConfigValidator result = builder.getValidator();
        assertSame(discovered, result, "When discovery is enabled the result of discoverValidator() must replace the validator set via withValidator()");
        verify(builder, times(1)).discoverValidator();
    }

    @Test
    void testDiscoverValidatorCalledOnlyOnceWhenFlagBecomesFalseAfterFirstCall() {
        CachingBuilder builder = new CachingBuilder();
        // discoverValidator() invoked
        ConfigValidator first = builder.getValidator();
        // flag now false, no discovery
        ConfigValidator second = builder.getValidator();
        assertSame(first, second, "Both calls must return the same cached validator instance");
        assertEquals(1, builder.getDiscoverCalls(), "discoverValidator() must be invoked only once when the discovery flag becomes false after the first call");
    }

    @Test
    void testCachedValidatorReturnedEvenIfDiscoverValidatorWouldChange() {
        SwitchingBuilder builder = new SwitchingBuilder();
        // discoverValidator() returns first
        ConfigValidator v1 = builder.getValidator();
        // flag now false → cached first
        ConfigValidator v2 = builder.getValidator();
        assertSame(v1, v2, "Validator must be cached after the first discovery");
        assertEquals(1, builder.getDiscoverCalls(), "discoverValidator() should be called only once because the discovery flag is cleared after the first call");
    }

    @Test
    void testDiscoverValidatorReturnsNullMultipleTimes() {
        NullReturningBuilder builder = new NullReturningBuilder();
        builder.setAddDiscoveredValidator(true);
        ConfigValidator first = builder.getValidator();
        ConfigValidator second = builder.getValidator();
        assertNull(first, "First call should return null");
        assertNull(second, "Second call should also return null");
        assertEquals(2, builder.getDiscoverCalls(), "discoverValidator() must be invoked for each call when it returns null");
    }

    @Test
    void testGetValidatorWhenIsAddDiscoveredValidatorThrowsException() {
        ExceptionFlagBuilder builder = new ExceptionFlagBuilder();
        // initial call before flag is used
        ConfigValidator original = builder.getValidator();
        IllegalStateException ex = assertThrows(IllegalStateException.class, builder::getValidator, "Exception from isAddDiscoveredValidator() must propagate");
        assertEquals("flag check failed", ex.getMessage());
        // The internal validator field must stay unchanged (still the original EMPTY)
        assertSame(ConfigValidator.EMPTY, original, "The validator field should remain the original EMPTY instance after the exception");
    }
}