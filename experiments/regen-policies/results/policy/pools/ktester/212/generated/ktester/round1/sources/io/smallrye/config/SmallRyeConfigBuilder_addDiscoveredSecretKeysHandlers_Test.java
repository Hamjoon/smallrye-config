package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addDiscoveredSecretKeysHandlers_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder instance before each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed
        builder = null;
    }

    @Test
    void addDiscoveredSecretKeysHandlers_shouldReturnSameBuilder_andSetFlag() {
        // given – a newly created builder (default flag is false)
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "Flag should be false before method invocation");
        // when – the method under test is invoked
        SmallRyeConfigBuilder returned = builder.addDiscoveredSecretKeysHandlers();
        // then – the same builder instance is returned (fluent API)
        assertSame(builder, returned, "Method should return the same builder instance");
        // and – the internal flag is now true
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Flag should be true after method invocation");
    }

    @Test
    void addDiscoveredSecretKeysHandlers_multipleInvocations_keepFlagTrue() {
        // given – flag is initially false
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers());
        // when – invoke the method twice
        builder.addDiscoveredSecretKeysHandlers();
        builder.addDiscoveredSecretKeysHandlers();
        // then – flag remains true
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Flag should stay true after multiple invocations");
    }

    @Test
    void addDiscoveredSecretKeysHandlers_doesNotAffectOtherFlags() {
        // given – ensure other flags are at their defaults (all false)
        assertFalse(builder.isAddDefaultInterceptors());
        assertFalse(builder.isAddDefaultSources());
        assertFalse(builder.isAddDiscoveredConverters());
        assertFalse(builder.isAddDiscoveredCustomizers());
        assertFalse(builder.isAddDiscoveredInterceptors());
        assertFalse(builder.isAddDiscoveredSources());
        assertFalse(builder.isAddDiscoveredValidator());
        assertFalse(builder.isAddPropertiesSources());
        assertFalse(builder.isAddSystemSources());
        // when – enable only the secret‑keys‑handlers flag
        builder.addDiscoveredSecretKeysHandlers();
        // then – only this flag changes to true
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers());
        assertFalse(builder.isAddDefaultInterceptors());
        assertFalse(builder.isAddDefaultSources());
        assertFalse(builder.isAddDiscoveredConverters());
        assertFalse(builder.isAddDiscoveredCustomizers());
        assertFalse(builder.isAddDiscoveredInterceptors());
        assertFalse(builder.isAddDiscoveredSources());
        assertFalse(builder.isAddDiscoveredValidator());
        assertFalse(builder.isAddPropertiesSources());
        assertFalse(builder.isAddSystemSources());
    }

    @Test
    void defaultState_verifyFlagIsFalse_withoutInvocation() {
        // The builder is freshly created in @BeforeEach.
        // Verify that the flag is false and that simply accessing the builder
        // does not change its state.
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "New builder must have addDiscoveredSecretKeysHandlers == false");
    }

    @Test
    void enableFlag_usingMethod_returnsSameInstance_andSetsFlag() {
        // Call the method and ensure fluent return + flag = true.
        SmallRyeConfigBuilder result = builder.addDiscoveredSecretKeysHandlers();
        assertSame(builder, result, "Method should return the same builder (fluent API)");
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Flag must be true after calling addDiscoveredSecretKeysHandlers()");
    }

    @Test
    void idempotentCall_multipleInvocations_keepFlagTrue_andReturnSameInstance() {
        // First call
        SmallRyeConfigBuilder first = builder.addDiscoveredSecretKeysHandlers();
        // Second call
        SmallRyeConfigBuilder second = builder.addDiscoveredSecretKeysHandlers();
        assertSame(builder, first, "First call should return the original builder");
        assertSame(builder, second, "Second call should also return the original builder");
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Flag must stay true after repeated calls");
    }

    @Test
    void interactionWithSetter_initiallyFalse_thenMethodSetsTrue() {
        // Explicitly set the flag to false via the setter
        builder.setAddDiscoveredSecretKeysHandlers(false);
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "Setter should have set flag to false");
        // Now invoke the fluent method
        SmallRyeConfigBuilder result = builder.addDiscoveredSecretKeysHandlers();
        assertSame(builder, result, "Returned instance must be unchanged");
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Method must switch flag to true even after explicit false");
    }

    @Test
    void afterExplicitTrueSetter_flagRemainsTrue_andInstanceUnchanged() {
        // Set flag to true explicitly
        builder.setAddDiscoveredSecretKeysHandlers(true);
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Explicit setter should have set flag to true");
        // Call the method – it should keep the flag true
        SmallRyeConfigBuilder result = builder.addDiscoveredSecretKeysHandlers();
        assertSame(builder, result, "Returned instance must be unchanged");
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Flag must still be true after calling the method");
    }

    @Test
    void afterExplicitFalseThenTrueSetter_flagTrueAfterMethodCall() {
        // false -> true via setter -> method call
        builder.setAddDiscoveredSecretKeysHandlers(false);
        builder.setAddDiscoveredSecretKeysHandlers(true);
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Flag should be true after setter sequence");
        // method call should keep it true
        SmallRyeConfigBuilder result = builder.addDiscoveredSecretKeysHandlers();
        assertSame(builder, result, "Returned instance must be unchanged");
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Flag must stay true after method invocation");
    }

    @Test
    void chainingWithOtherBuilderCalls_preservesFlagAndInstance() {
        // Chain the secret‑keys call with another builder method
        SmallRyeConfigBuilder chained = builder.addDiscoveredSecretKeysHandlers().withDefaultValue("my.prop", "value");
        // The returned object must still be the original builder
        assertSame(builder, chained, "Chaining must return the original builder instance");
        // Verify the secret‑keys flag is true
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Secret‑keys flag must be true after chained call");
    }

    @Test
    void interleavedSetterCalls_complexSequence_resultsInTrueFlag() {
        // Sequence: false setter → method → false setter → method
        builder.setAddDiscoveredSecretKeysHandlers(false);
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "After first setter flag should be false");
        builder.addDiscoveredSecretKeysHandlers();
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Method should set flag to true");
        builder.setAddDiscoveredSecretKeysHandlers(false);
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "Second setter should revert flag to false");
        builder.addDiscoveredSecretKeysHandlers();
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Final method call must set flag back to true");
    }
}
