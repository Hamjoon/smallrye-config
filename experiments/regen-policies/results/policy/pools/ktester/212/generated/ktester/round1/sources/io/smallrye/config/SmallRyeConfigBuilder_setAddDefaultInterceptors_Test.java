package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_setAddDefaultInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder instance before each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        builder = null;
    }

    @Test
    void setAddDefaultInterceptors_true_shouldEnableFlagAndReturnSameBuilder() {
        // Given
        boolean expected = true;
        // When
        SmallRyeConfigBuilder returned = builder.setAddDefaultInterceptors(expected);
        // Then
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        assertTrue(builder.isAddDefaultInterceptors(), "Builder should report addDefaultInterceptors as true after setting it to true");
    }

    @Test
    void setAddDefaultInterceptors_false_shouldDisableFlagAndReturnSameBuilder() {
        // Given
        // First enable it to ensure the method really changes the state
        builder.setAddDefaultInterceptors(true);
        assertTrue(builder.isAddDefaultInterceptors(), "Pre‑condition: flag should be true");
        boolean expected = false;
        // When
        SmallRyeConfigBuilder returned = builder.setAddDefaultInterceptors(expected);
        // Then
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        assertFalse(builder.isAddDefaultInterceptors(), "Builder should report addDefaultInterceptors as false after setting it to false");
    }

    /**
     * Multiple invocations must overwrite the previous value while still returning the
     * same builder instance.
     */
    @Test
    void setAddDefaultInterceptors_multipleCalls_overwritesPreviousValue() {
        // First call: set to true
        SmallRyeConfigBuilder firstReturn = builder.setAddDefaultInterceptors(true);
        assertSame(builder, firstReturn, "First call should return the same instance");
        assertTrue(builder.isAddDefaultInterceptors(), "Flag should be true after first call");
        // Second call: set to false
        SmallRyeConfigBuilder secondReturn = builder.setAddDefaultInterceptors(false);
        assertSame(builder, secondReturn, "Second call should also return the same instance");
        assertFalse(builder.isAddDefaultInterceptors(), "Flag should be false after second call");
    }

    /**
     * Setting {@code addDefaultInterceptors} must not affect any other boolean configuration
     * flags of the builder. All other flags should retain their default values (false).
     */
    @Test
    void setAddDefaultInterceptors_noSideEffects_otherFlagsRemainUnchanged() {
        // When we set addDefaultInterceptors to true
        builder.setAddDefaultInterceptors(true);
        // Then verify the flag we care about
        assertTrue(builder.isAddDefaultInterceptors(), "addDefaultInterceptors should be true");
        // And verify that all other boolean flags remain at their defaults (false)
        assertFalse(builder.isAddDefaultSources(), "addDefaultSources must remain false");
        assertFalse(builder.isAddDiscoveredConverters(), "addDiscoveredConverters must remain false");
        assertFalse(builder.isAddDiscoveredCustomizers(), "addDiscoveredCustomizers must remain false");
        assertFalse(builder.isAddDiscoveredInterceptors(), "addDiscoveredInterceptors must remain false");
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "addDiscoveredSecretKeysHandlers must remain false");
        assertFalse(builder.isAddDiscoveredSources(), "addDiscoveredSources must remain false");
        assertFalse(builder.isAddDiscoveredValidator(), "addDiscoveredValidator must remain false");
        assertFalse(builder.isAddPropertiesSources(), "addPropertiesSources must remain false");
        assertFalse(builder.isAddSystemSources(), "addSystemSources must remain false");
    }

    /**
     * Even when the flag is set to false, the method should return the original builder
     * instance (reference equality) and preserve its concrete type.
     */
    @Test
    void setAddDefaultInterceptors_false_returnsSameConcreteBuilderInstance() {
        // When
        SmallRyeConfigBuilder returned = builder.setAddDefaultInterceptors(false);
        // Then
        assertSame(builder, returned, "Returned instance must be the same as the original builder");
        assertEquals(SmallRyeConfigBuilder.class, returned.getClass(), "Returned instance must be of concrete type SmallRyeConfigBuilder");
        assertFalse(builder.isAddDefaultInterceptors(), "Flag should be false after setting it to false");
    }
}