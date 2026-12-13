package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addDiscoveredInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        builder = null;
    }

    @Test
    void addDiscoveredInterceptorsShouldEnableFlag() {
        // Pre‑condition: the flag is false by default
        assertFalse(builder.isAddDiscoveredInterceptors(), "addDiscoveredInterceptors flag should be false before method call");
        // Invoke the method under test
        builder.addDiscoveredInterceptors();
        // Post‑condition: the flag must be true
        assertTrue(builder.isAddDiscoveredInterceptors(), "addDiscoveredInterceptors flag should be true after method call");
    }

    @Test
    void addDiscoveredInterceptorsShouldReturnSameBuilderInstance() {
        SmallRyeConfigBuilder returned = builder.addDiscoveredInterceptors();
        // The method is fluent – it must return the same instance
        assertSame(builder, returned, "addDiscoveredInterceptors should return the same SmallRyeConfigBuilder instance");
    }

    @Test
    void defaultFlagStateShouldBeFalse() {
        // When a new SmallRyeConfigBuilder is created, the internal flag must be false.
        assertFalse(builder.isAddDiscoveredInterceptors(), "addDiscoveredInterceptors flag should be false for a fresh builder");
    }

    @Test
    void idempotentCallShouldKeepFlagTrueAndReturnSameInstance() {
        // First call – enables the flag
        SmallRyeConfigBuilder firstReturn = builder.addDiscoveredInterceptors();
        assertTrue(builder.isAddDiscoveredInterceptors(), "Flag must be true after first call");
        assertSame(builder, firstReturn, "First call must return the same builder");
        // Second call – should not change the flag and must return the same instance
        SmallRyeConfigBuilder secondReturn = builder.addDiscoveredInterceptors();
        assertTrue(builder.isAddDiscoveredInterceptors(), "Flag must remain true after second call");
        assertSame(builder, secondReturn, "Second call must also return the same builder");
    }

    @Test
    void explicitSetterFalseThenAddDiscoveredInterceptorsOverwritesFlag() {
        // Explicitly set the flag to false
        builder.setAddDiscoveredInterceptors(false);
        assertFalse(builder.isAddDiscoveredInterceptors(), "Flag should be false after explicit setter");
        // Now invoke the method under test – it must overwrite the flag to true
        SmallRyeConfigBuilder returned = builder.addDiscoveredInterceptors();
        assertTrue(builder.isAddDiscoveredInterceptors(), "Flag must be true after addDiscoveredInterceptors() call");
        assertSame(builder, returned, "Method must still return the original builder instance");
    }

    @Test
    void explicitSetterFalseBeforeAddDiscoveredInterceptorsBehavesAsExpected() {
        // This test mirrors the previous one but emphasizes the description detail.
        builder.setAddDiscoveredInterceptors(false);
        assertFalse(builder.isAddDiscoveredInterceptors(), "Initially the flag is false after setAddDiscoveredInterceptors(false)");
        SmallRyeConfigBuilder returned = builder.addDiscoveredInterceptors();
        assertTrue(builder.isAddDiscoveredInterceptors(), "Calling addDiscoveredInterceptors() flips the flag to true");
        assertSame(builder, returned, "Returned builder must be the same instance");
    }
}