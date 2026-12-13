package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addDiscoveredInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder instance before each test.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no accidental state leakage.
        builder = null;
    }

    @Test
    void defaultAddDiscoveredInterceptorsIsFalse() {
        // By default the flag should be false.
        assertFalse(builder.isAddDiscoveredInterceptors(), "addDiscoveredInterceptors flag should be false before the method is invoked");
    }

    @Test
    void addDiscoveredInterceptorsSetsFlagToTrue() {
        // Invoke the method under test.
        SmallRyeConfigBuilder returned = builder.addDiscoveredInterceptors();
        // Verify the fluent API returns the same instance.
        assertSame(builder, returned, "addDiscoveredInterceptors should return the same builder instance");
        // Verify the internal flag is now true via the public accessor.
        assertTrue(builder.isAddDiscoveredInterceptors(), "addDiscoveredInterceptors flag should be true after the method is invoked");
    }

    @Test
    void addDiscoveredInterceptorsIsIdempotent() {
        // Call the method twice to ensure idempotency.
        builder.addDiscoveredInterceptors();
        builder.addDiscoveredInterceptors();
        // The flag should remain true and no exception should be thrown.
        assertTrue(builder.isAddDiscoveredInterceptors(), "addDiscoveredInterceptors flag should stay true after multiple invocations");
    }

    @Test
    void addDiscoveredInterceptorsResetsFlagWhenSetterUsed() {
        // Explicitly clear the flag using the public setter.
        builder.setAddDiscoveredInterceptors(false);
        assertFalse(builder.isAddDiscoveredInterceptors(), "Pre‑condition: flag must be false after setter");
        // Call the method under test.
        SmallRyeConfigBuilder returned = builder.addDiscoveredInterceptors();
        // Verify fluent return and flag state.
        assertSame(builder, returned, "Method should return the original builder instance");
        assertTrue(builder.isAddDiscoveredInterceptors(), "Flag must be true after invoking addDiscoveredInterceptors()");
    }

    @Test
    void addDiscoveredInterceptorsWhenFlagAlreadyTrue() {
        // Pre‑set the flag to true.
        builder.setAddDiscoveredInterceptors(true);
        assertTrue(builder.isAddDiscoveredInterceptors(), "Pre‑condition: flag must be true before calling the method");
        // Invoke the method.
        SmallRyeConfigBuilder returned = builder.addDiscoveredInterceptors();
        // Verify no side‑effects other than returning the same instance.
        assertSame(builder, returned, "Method should return the original builder instance");
        assertTrue(builder.isAddDiscoveredInterceptors(), "Flag should remain true after invoking addDiscoveredInterceptors()");
    }

    @Test
    void addDiscoveredInterceptorsDoesNotAffectOtherBooleanFlags() {
        // Capture the initial state of all other boolean flags.
        boolean defaultInterceptors = builder.isAddDefaultInterceptors();
        boolean defaultSources = builder.isAddDefaultSources();
        boolean discoveredConverters = builder.isAddDiscoveredConverters();
        boolean discoveredSources = builder.isAddDiscoveredSources();
        boolean discoveredValidator = builder.isAddDiscoveredValidator();
        boolean discoveredCustomizers = builder.isAddDiscoveredCustomizers();
        boolean discoveredSecretHandlers = builder.isAddDiscoveredSecretKeysHandlers();
        // Call the method under test.
        builder.addDiscoveredInterceptors();
        // Verify that only the targeted flag changed.
        assertAll("Verify other flags remain unchanged", () -> assertEquals(defaultInterceptors, builder.isAddDefaultInterceptors(), "isAddDefaultInterceptors must stay unchanged"), () -> assertEquals(defaultSources, builder.isAddDefaultSources(), "isAddDefaultSources must stay unchanged"), () -> assertEquals(discoveredConverters, builder.isAddDiscoveredConverters(), "isAddDiscoveredConverters must stay unchanged"), () -> assertEquals(discoveredSources, builder.isAddDiscoveredSources(), "isAddDiscoveredSources must stay unchanged"), () -> assertEquals(discoveredValidator, builder.isAddDiscoveredValidator(), "isAddDiscoveredValidator must stay unchanged"), () -> assertEquals(discoveredCustomizers, builder.isAddDiscoveredCustomizers(), "isAddDiscoveredCustomizers must stay unchanged"), () -> assertEquals(discoveredSecretHandlers, builder.isAddDiscoveredSecretKeysHandlers(), "isAddDiscoveredSecretKeysHandlers must stay unchanged"));
    }

    @Test
    void fluentChainingWithOtherBuilderMethods() {
        // Chain several builder calls.
        SmallRyeConfigBuilder returned = builder.addDiscoveredInterceptors().addDefaultSources().addDiscoveredSources();
        // The builder instance should be the same throughout the chain.
        assertSame(builder, returned, "Chained calls must return the original builder instance");
        // Verify each flag that should have been set by the chain.
        assertAll("Validate flags after chaining", () -> assertTrue(builder.isAddDiscoveredInterceptors(), "addDiscoveredInterceptors flag must be true"), () -> assertTrue(builder.isAddDefaultSources(), "addDefaultSources flag must be true"), () -> assertTrue(builder.isAddDiscoveredSources(), "addDiscoveredSources flag must be true"));
    }
}