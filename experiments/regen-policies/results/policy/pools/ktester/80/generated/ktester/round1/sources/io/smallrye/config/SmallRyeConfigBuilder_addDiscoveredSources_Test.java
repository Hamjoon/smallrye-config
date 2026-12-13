package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addDiscoveredSources_Test {

    /**
     * The builder instance used in each test.
     */
    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder before each test to guarantee isolation.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        builder = null;
    }

    @Test
    @DisplayName("addDiscoveredSources() should set the flag to true")
    void testAddDiscoveredSourcesSetsFlag() {
        // pre‑condition: the flag is false by default
        assertFalse(builder.isAddDiscoveredSources(), "Pre‑condition failed: addDiscoveredSources flag should be false before invocation");
        // invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredSources();
        // verify that the flag is now true
        assertTrue(builder.isAddDiscoveredSources(), "addDiscoveredSources() should set the internal flag to true");
        // verify fluent API – the returned instance must be the same as the original builder
        assertSame(builder, returned, "addDiscoveredSources() should return the same builder instance for chaining");
    }

    @Test
    @DisplayName("addDiscoveredSources() is idempotent")
    void testAddDiscoveredSourcesIdempotent() {
        // first call
        builder.addDiscoveredSources();
        assertTrue(builder.isAddDiscoveredSources(), "Flag should be true after first call");
        // second call – should remain true and not throw
        SmallRyeConfigBuilder secondReturned = builder.addDiscoveredSources();
        assertTrue(builder.isAddDiscoveredSources(), "Flag should stay true after subsequent calls");
        assertSame(builder, secondReturned, "Subsequent calls should still return the same builder instance");
    }

    @Test
    @DisplayName("addDiscoveredSources() overrides a prior false setter")
    void testAddDiscoveredSourcesOverridesSetterFalse() {
        // Explicitly set the flag to false via the setter
        builder.setAddDiscoveredSources(false);
        assertFalse(builder.isAddDiscoveredSources(), "Setter should have forced the flag to false");
        // Now invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredSources();
        assertTrue(builder.isAddDiscoveredSources(), "addDiscoveredSources() must flip the flag to true even after a false setter");
        assertSame(builder, returned, "Returned instance must be the original builder");
    }

    @Test
    @DisplayName("addDiscoveredSources() does not reset a prior true setter")
    void testAddDiscoveredSourcesDoesNotResetExplicitTrue() {
        builder.setAddDiscoveredSources(true);
        assertTrue(builder.isAddDiscoveredSources(), "Pre‑condition: flag is true after setter");
        SmallRyeConfigBuilder returned = builder.addDiscoveredSources();
        assertTrue(builder.isAddDiscoveredSources(), "Calling addDiscoveredSources() must keep the flag true");
        assertSame(builder, returned, "Returned instance must be the original builder");
    }

    @Test
    @DisplayName("Explicit setter overrides a previous addDiscoveredSources() call")
    void testSetterOverridesAddDiscoveredSources() {
        // First use the fluent method
        builder.addDiscoveredSources();
        assertTrue(builder.isAddDiscoveredSources(), "Flag should be true after addDiscoveredSources()");
        // Now explicitly set it back to false
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSources(false);
        assertFalse(builder.isAddDiscoveredSources(), "Setter must be able to change the flag back to false");
        assertSame(builder, returned, "Setter must also return the same builder instance");
    }

    @Test
    @DisplayName("Method chaining works – multiple addDiscoveredSources() calls")
    void testChainingAddDiscoveredSources() {
        SmallRyeConfigBuilder chained = builder.addDiscoveredSources().addDiscoveredSources().addDiscoveredSources();
        assertTrue(builder.isAddDiscoveredSources(), "Flag must be true after chained invocations");
        assertSame(builder, chained, "Chaining must not create a new builder instance");
    }

    @Test
    @DisplayName("addDiscoveredSources() does not affect addDefaultSources flag")
    void testDoesNotAffectAddDefaultSources() {
        builder.setAddDefaultSources(true);
        assertTrue(builder.isAddDefaultSources(), "Pre‑condition: default‑sources flag is true");
        builder.addDiscoveredSources();
        assertTrue(builder.isAddDefaultSources(), "addDiscoveredSources() must not alter addDefaultSources flag");
        assertTrue(builder.isAddDiscoveredSources(), "addDiscoveredSources() flag must be true");
    }

    @Test
    @DisplayName("addDiscoveredSources() does not affect addDefaultInterceptors flag")
    void testDoesNotAffectAddDefaultInterceptors() {
        builder.setAddDefaultInterceptors(true);
        assertTrue(builder.isAddDefaultInterceptors(), "Pre‑condition: default‑interceptors flag is true");
        builder.addDiscoveredSources();
        assertTrue(builder.isAddDefaultInterceptors(), "addDiscoveredSources() must not alter addDefaultInterceptors flag");
        assertTrue(builder.isAddDiscoveredSources(), "addDiscoveredSources() flag must be true");
    }

    @Test
    @DisplayName("addDiscoveredSources() works with a custom ClassLoader")
    void testAddDiscoveredSourcesWithCustomClassLoader() {
        // Create a dummy class loader – could be any non‑null instance
        ClassLoader customLoader = new ClassLoader(this.getClass().getClassLoader()) {
        };
        builder.forClassLoader(customLoader);
        assertSame(customLoader, builder.getClassLoader(), "Builder must hold the custom class loader after forClassLoader()");
        SmallRyeConfigBuilder returned = builder.addDiscoveredSources();
        assertTrue(builder.isAddDiscoveredSources(), "Flag must be true after invoking addDiscoveredSources()");
        assertSame(customLoader, builder.getClassLoader(), "Custom class loader must remain unchanged");
        assertSame(builder, returned, "Returned instance must be the original builder");
    }
}
