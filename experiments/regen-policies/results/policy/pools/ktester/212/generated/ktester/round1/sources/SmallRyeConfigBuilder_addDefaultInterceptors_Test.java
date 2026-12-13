package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addDefaultInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for the current implementation
        builder = null;
    }

    @Test
    void addDefaultInterceptors_shouldEnableFlagAndReturnSameBuilder() {
        // Given: a newly created builder (default flag is false)
        assertFalse(builder.isAddDefaultInterceptors(), "Pre‑condition: addDefaultInterceptors flag must be false before invocation");
        // When: the method under test is invoked
        SmallRyeConfigBuilder returned = builder.addDefaultInterceptors();
        // Then: the flag is set to true
        assertTrue(builder.isAddDefaultInterceptors(), "addDefaultInterceptors flag should be true after invocation");
        // And: the returned builder is the same instance (fluent API)
        assertSame(builder, returned, "addDefaultInterceptors should return the same builder instance for fluent usage");
    }

    @Test
    void addDefaultInterceptors_isIdempotent() {
        // Given: flag already set to true by a prior call
        builder.addDefaultInterceptors();
        assertTrue(builder.isAddDefaultInterceptors(), "Pre‑condition: flag must be true after first call");
        // When: the method is called again
        SmallRyeConfigBuilder secondCall = builder.addDefaultInterceptors();
        // Then: the flag remains true and the same instance is returned
        assertTrue(builder.isAddDefaultInterceptors(), "Flag should remain true after subsequent calls");
        assertSame(builder, secondCall, "Subsequent calls should still return the same builder instance");
    }

    @Test
    void setAddDefaultInterceptors_false_thenAddDefaultInterceptors_setsFlagTrue() {
        // Explicitly reset the flag to false
        builder.setAddDefaultInterceptors(false);
        assertFalse(builder.isAddDefaultInterceptors(), "Pre‑condition: flag must be false after setAddDefaultInterceptors(false)");
        // Invoke addDefaultInterceptors()
        builder.addDefaultInterceptors();
        // The flag must now be true
        assertTrue(builder.isAddDefaultInterceptors(), "Flag should be true after calling addDefaultInterceptors() following a false reset");
    }

    @Test
    void setAddDefaultInterceptors_true_thenAddDefaultInterceptors_keepsFlagTrue() {
        // Explicitly set the flag to true
        builder.setAddDefaultInterceptors(true);
        assertTrue(builder.isAddDefaultInterceptors(), "Pre‑condition: flag must be true after setAddDefaultInterceptors(true)");
        // Invoke addDefaultInterceptors()
        builder.addDefaultInterceptors();
        // Flag must stay true and no side‑effects should appear
        assertTrue(builder.isAddDefaultInterceptors(), "Flag should remain true after calling addDefaultInterceptors() when already true");
    }

    @Test
    void fluentChaining_withDefaultValue_keepsAddDefaultInterceptorsFlagTrue() {
        // Chain addDefaultInterceptors() with another builder method
        builder.addDefaultInterceptors().withDefaultValue("my.prop", "value");
        // The flag must still be true
        assertTrue(builder.isAddDefaultInterceptors(), "Flag should stay true after chaining with withDefaultValue()");
    }

    @Test
    void fluentChaining_multipleCalls_returnsOriginalInstance() {
        // Perform a chain that includes multiple addDefaultInterceptors() calls
        SmallRyeConfigBuilder result = builder.addDefaultInterceptors().withDefaultValue("my.prop", "value").addDefaultInterceptors();
        // The returned instance must be the original builder
        assertSame(builder, result, "Fluent chaining across multiple calls should always return the original builder instance");
    }

    @Test
    void addDefaultInterceptors_doesNotAffectAddDefaultSourcesFlag() {
        // Verify the unrelated flag is still false after calling addDefaultInterceptors()
        assertFalse(builder.isAddDefaultSources(), "Pre‑condition: addDefaultSources flag must be false before invocation");
        builder.addDefaultInterceptors();
        assertFalse(builder.isAddDefaultSources(), "Calling addDefaultInterceptors() must not modify the addDefaultSources flag");
    }

    @Test
    void complexFlagManipulationSequence_endsWithTrue() {
        // Sequence: false -> true -> addDefaultInterceptors()
        builder.setAddDefaultInterceptors(false);
        builder.setAddDefaultInterceptors(true);
        builder.addDefaultInterceptors();
        assertTrue(builder.isAddDefaultInterceptors(), "After the sequence set false, set true, addDefaultInterceptors(), the flag must be true");
    }

    @Test
    void multipleAddDefaultInterceptors_withIntermediateReset_restoresTrue() {
        // Sequence: addDefaultInterceptors() -> false reset -> addDefaultInterceptors()
        // flag becomes true
        builder.addDefaultInterceptors();
        // explicitly reset to false
        builder.setAddDefaultInterceptors(false);
        assertFalse(builder.isAddDefaultInterceptors(), "Pre‑condition: flag must be false after explicit reset");
        // should set back to true
        builder.addDefaultInterceptors();
        assertTrue(builder.isAddDefaultInterceptors(), "Flag should be true after a second addDefaultInterceptors() following a false reset");
    }
}