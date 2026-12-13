package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addDefaultInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        builder = null;
    }

    // Example of a method source that could be used for future parameterized tests.
    static Stream<Arguments> flagScenarios() {
        return Stream.of(Arguments.of(false, true), Arguments.of(true, true));
    }

    @Test
    void addDefaultInterceptorsShouldEnableFlag() {
        // Given – a newly created builder (default flag is false)
        assertFalse(builder.isAddDefaultInterceptors(), "addDefaultInterceptors flag should be false before invocation");
        // When – the method under test is invoked
        SmallRyeConfigBuilder returned = builder.addDefaultInterceptors();
        // Then – the flag is set to true and the same instance is returned
        assertTrue(builder.isAddDefaultInterceptors(), "addDefaultInterceptors flag should be true after invocation");
        assertSame(builder, returned, "addDefaultInterceptors should return the same builder instance for fluent usage");
    }

    @Test
    void addDefaultInterceptorsIsIdempotent() {
        // When – called multiple times
        builder.addDefaultInterceptors();
        builder.addDefaultInterceptors();
        // Then – flag remains true and no side‑effects occur
        assertTrue(builder.isAddDefaultInterceptors(), "addDefaultInterceptors flag should stay true after repeated calls");
    }

    @Test
    void otherFlagsRemainUnaffected() {
        // Given – default state of other flags
        assertFalse(builder.isAddDefaultSources(), "addDefaultSources should be false by default");
        assertFalse(builder.isAddDiscoveredConverters(), "addDiscoveredConverters should be false by default");
        assertFalse(builder.isAddDiscoveredCustomizers(), "addDiscoveredCustomizers should be false by default");
        assertFalse(builder.isAddDiscoveredInterceptors(), "addDiscoveredInterceptors should be false by default");
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "addDiscoveredSecretKeysHandlers should be false by default");
        assertFalse(builder.isAddDiscoveredSources(), "addDiscoveredSources should be false by default");
        assertFalse(builder.isAddDiscoveredValidator(), "addDiscoveredValidator should be false by default");
        // When – only addDefaultInterceptors is invoked
        builder.addDefaultInterceptors();
        // Then – only the corresponding flag changes
        assertTrue(builder.isAddDefaultInterceptors(), "addDefaultInterceptors flag should be true");
        assertFalse(builder.isAddDefaultSources(), "addDefaultSources should remain false");
        assertFalse(builder.isAddDiscoveredConverters(), "addDiscoveredConverters should remain false");
        assertFalse(builder.isAddDiscoveredCustomizers(), "addDiscoveredCustomizers should remain false");
        assertFalse(builder.isAddDiscoveredInterceptors(), "addDiscoveredInterceptors should remain false");
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "addDiscoveredSecretKeysHandlers should remain false");
        assertFalse(builder.isAddDiscoveredSources(), "addDiscoveredSources should remain false");
        assertFalse(builder.isAddDiscoveredValidator(), "addDiscoveredValidator should remain false");
    }

    @Test
    void addDefaultInterceptorsWhenFlagAlreadyTrue() {
        // Explicitly set the flag to true first
        builder.setAddDefaultInterceptors(true);
        assertTrue(builder.isAddDefaultInterceptors(), "pre‑condition: flag must be true");
        // Invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDefaultInterceptors();
        // Verify that the flag stays true and the same instance is returned
        assertTrue(builder.isAddDefaultInterceptors(), "flag should remain true after call");
        assertSame(builder, returned, "method must return the original builder instance");
    }

    @Test
    void addDefaultInterceptorsResetBehavior() {
        // 1️⃣ Call the method – flag becomes true
        builder.addDefaultInterceptors();
        assertTrue(builder.isAddDefaultInterceptors(), "flag should be true after first call");
        // 2️⃣ Reset via explicit setter – flag becomes false again
        builder.setAddDefaultInterceptors(false);
        assertFalse(builder.isAddDefaultInterceptors(), "flag should be false after explicit reset");
        // 3️⃣ Ensure that the reset did not trigger any hidden toggling
        // (no further action required – the assertion above confirms the state)
    }

    @Test
    void addDefaultInterceptorsAfterExplicitSetToFalse() {
        // Explicitly set flag to false
        builder.setAddDefaultInterceptors(false);
        assertFalse(builder.isAddDefaultInterceptors(), "pre‑condition: flag must be false");
        // Invoke method under test
        SmallRyeConfigBuilder returned = builder.addDefaultInterceptors();
        // Verify flag becomes true and fluent API contract holds
        assertTrue(builder.isAddDefaultInterceptors(), "flag should be true after invocation");
        assertSame(builder, returned, "method must return the original builder instance");
    }

    @Test
    void addDefaultInterceptorsAfterExplicitSetToTrue() {
        // Explicitly set flag to true
        builder.setAddDefaultInterceptors(true);
        assertTrue(builder.isAddDefaultInterceptors(), "pre‑condition: flag must be true");
        // Invoke method under test
        SmallRyeConfigBuilder returned = builder.addDefaultInterceptors();
        // Verify flag stays true and same instance is returned
        assertTrue(builder.isAddDefaultInterceptors(), "flag should remain true after invocation");
        assertSame(builder, returned, "method must return the original builder instance");
    }

    @Test
    void idempotenceMultipleCalls() {
        // First call
        SmallRyeConfigBuilder firstReturn = builder.addDefaultInterceptors();
        assertTrue(builder.isAddDefaultInterceptors(), "flag should be true after first call");
        assertSame(builder, firstReturn, "first call must return the original instance");
        // Second call
        SmallRyeConfigBuilder secondReturn = builder.addDefaultInterceptors();
        assertTrue(builder.isAddDefaultInterceptors(), "flag should stay true after second call");
        assertSame(builder, secondReturn, "second call must also return the original instance");
        // Ensure both returned references are identical
        assertSame(firstReturn, secondReturn, "both calls must return the exact same instance");
    }

    @Test
    void addDefaultInterceptorsDoesNotAffectOtherFlags() {
        // Capture the initial state of all other boolean flags
        boolean defaultSources = builder.isAddDefaultSources();
        boolean discoveredConverters = builder.isAddDiscoveredConverters();
        boolean discoveredCustomizers = builder.isAddDiscoveredCustomizers();
        boolean discoveredInterceptors = builder.isAddDiscoveredInterceptors();
        boolean discoveredSecretKeysHandlers = builder.isAddDiscoveredSecretKeysHandlers();
        boolean discoveredSources = builder.isAddDiscoveredSources();
        boolean discoveredValidator = builder.isAddDiscoveredValidator();
        // Invoke the method under test
        builder.addDefaultInterceptors();
        // Verify only the targeted flag changed
        assertTrue(builder.isAddDefaultInterceptors(), "addDefaultInterceptors flag must be true");
        assertEquals(defaultSources, builder.isAddDefaultSources(), "addDefaultSources must be unchanged");
        assertEquals(discoveredConverters, builder.isAddDiscoveredConverters(), "addDiscoveredConverters must be unchanged");
        assertEquals(discoveredCustomizers, builder.isAddDiscoveredCustomizers(), "addDiscoveredCustomizers must be unchanged");
        assertEquals(discoveredInterceptors, builder.isAddDiscoveredInterceptors(), "addDiscoveredInterceptors must be unchanged");
        assertEquals(discoveredSecretKeysHandlers, builder.isAddDiscoveredSecretKeysHandlers(), "addDiscoveredSecretKeysHandlers must be unchanged");
        assertEquals(discoveredSources, builder.isAddDiscoveredSources(), "addDiscoveredSources must be unchanged");
        assertEquals(discoveredValidator, builder.isAddDiscoveredValidator(), "addDiscoveredValidator must be unchanged");
    }

    @Test
    void addDefaultInterceptorsAfterChainingOtherBuilderMethods() {
        // Chain another configuration method before calling addDefaultInterceptors
        builder.withDefaultValue("my.key", "myValue");
        // Verify that the default value is stored
        Map<String, String> defaultsBefore = builder.getDefaultValues();
        assertNotNull(defaultsBefore, "default values map should not be null");
        assertEquals("myValue", defaultsBefore.get("my.key"), "default value must be present before calling addDefaultInterceptors");
        // Now invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDefaultInterceptors();
        // Flag must be true and the same instance must be returned
        assertTrue(builder.isAddDefaultInterceptors(), "addDefaultInterceptors flag should be true");
        assertSame(builder, returned, "method must return the original builder instance");
        // The previously added default value must still be present
        Map<String, String> defaultsAfter = builder.getDefaultValues();
        assertNotNull(defaultsAfter, "default values map should still be accessible");
        assertEquals("myValue", defaultsAfter.get("my.key"), "previously added default value must remain after addDefaultInterceptors");
    }
}