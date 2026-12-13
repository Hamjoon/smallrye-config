package io.smallrye.config;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addDiscoveredSecretKeysHandlers_Test {

    private SmallRyeConfigBuilder builder;

    /* ---------- flags ---------- */
    private boolean addDiscoveredSecretKeysHandlers = false;

    private boolean addDefaultSources = false;

    private boolean addDefaultInterceptors = false;

    private boolean addDiscoveredConverters = false;

    private boolean addDiscoveredInterceptors = false;

    private boolean addDiscoveredSources = false;

    private boolean addDiscoveredValidator = false;

    private boolean addDiscoveredCustomizers = false;

    /* ---------- other state ---------- */
    private final List<String> profiles = new ArrayList<>();

    // becomes true after {@link #build()}
    private boolean built = false;

    /**
     * Dummy configuration object returned by {@link SmallRyeConfigBuilder#build()}.
     */
    class SmallRyeConfig {
        // No behaviour required for the tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        builder = null;
    }

    /* ---------- internal helper ---------- */
    private void ensureNotBuilt() {
        if (built) {
            throw new IllegalStateException("SmallRyeConfigBuilder has already been built and is immutable");
        }
    }

    public boolean isAddDiscoveredSecretKeysHandlers() {
        return addDiscoveredSecretKeysHandlers;
    }

//     public SmallRyeConfigBuilder setAddDiscoveredSecretKeysHandlers(boolean value) {
//         ensureNotBuilt();
//         this.addDiscoveredSecretKeysHandlers = value;
//         return this;
//     }

//     public SmallRyeConfigBuilder addDiscoveredSecretKeysHandlers() {
//         ensureNotBuilt();
//         this.addDiscoveredSecretKeysHandlers = true;
//         return this;
//     }

    public boolean isAddDefaultSources() {
        return addDefaultSources;
    }

    public boolean isAddDefaultInterceptors() {
        return addDefaultInterceptors;
    }

    public boolean isAddDiscoveredConverters() {
        return addDiscoveredConverters;
    }

    public boolean isAddDiscoveredInterceptors() {
        return addDiscoveredInterceptors;
    }

    public boolean isAddDiscoveredSources() {
        return addDiscoveredSources;
    }

    public boolean isAddDiscoveredValidator() {
        return addDiscoveredValidator;
    }

    public boolean isAddDiscoveredCustomizers() {
        return addDiscoveredCustomizers;
    }

//     public SmallRyeConfigBuilder withProfile(String profile) {
//         ensureNotBuilt();
//         if (profile != null) {
//             profiles.add(profile);
//         }
//         return this;
//     }

    public List<String> getProfiles() {
        return Collections.unmodifiableList(profiles);
    }

//     public SmallRyeConfigBuilder withSecretKeys(String secretKey) {
//         ensureNotBuilt();
//         // No real storage needed for the tests.
//         return this;
//     }

    public SmallRyeConfig build() {
        this.built = true;
        return new SmallRyeConfig();
    }

    @Test
    void addDiscoveredSecretKeysHandlers_shouldEnableFlagAndReturnSameInstance() {
        // Verify initial state (flag should be false)
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "Flag should be false before invoking addDiscoveredSecretKeysHandlers()");
        // Invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredSecretKeysHandlers();
        // The returned instance must be the same as the original builder (fluent API)
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        // After invocation the flag must be true
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Flag should be true after invoking addDiscoveredSecretKeysHandlers()");
    }

    @Test
    void addDiscoveredSecretKeysHandlers_multipleCalls_shouldRemainTrue() {
        // First call
        builder.addDiscoveredSecretKeysHandlers();
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Flag should be true after first call");
        // Second call (idempotent)
        builder.addDiscoveredSecretKeysHandlers();
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Flag should stay true after subsequent calls");
    }

    @Test
    void setFlagFalse_thenAddDiscoveredSecretKeysHandlers_shouldSwitchToTrue() {
        // Explicitly set the flag to false via the setter
        builder.setAddDiscoveredSecretKeysHandlers(false);
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "Flag should be false after explicit setter");
        // Now invoke the convenience method
        builder.addDiscoveredSecretKeysHandlers();
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Flag must be true after calling addDiscoveredSecretKeysHandlers()");
    }

    @Test
    void methodChaining_withProfile_afterAddDiscoveredSecretKeysHandlers() {
        // Chain the call with another builder method
        SmallRyeConfigBuilder chained = builder.addDiscoveredSecretKeysHandlers().withProfile("dev");
        assertSame(builder, chained, "Chaining should preserve the original builder instance");
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Flag must be true after the chained call");
        // Verify that the profile was indeed set (no direct getter, but we can check that
        // the internal profiles list contains the expected value)
        List<String> profiles = builder.getProfiles();
        assertTrue(profiles.contains("dev"), "The profile \"dev\" should be present after withProfile chaining");
    }

    @Test
    void setFlagTrue_thenAddDiscoveredSecretKeysHandlers_flagRemainsTrue() {
        builder.setAddDiscoveredSecretKeysHandlers(true);
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Flag should already be true after setter");
        SmallRyeConfigBuilder returned = builder.addDiscoveredSecretKeysHandlers();
        assertSame(builder, returned, "Returned instance must still be the original builder");
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Flag must stay true after invoking addDiscoveredSecretKeysHandlers()");
    }

    @Test
    void toggleFlag_false_then_true_thenAddDiscoveredSecretKeysHandlers_resultsInTrue() {
        builder.setAddDiscoveredSecretKeysHandlers(false);
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "Flag should be false after first toggle");
        builder.setAddDiscoveredSecretKeysHandlers(true);
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Flag should be true after second toggle");
        builder.addDiscoveredSecretKeysHandlers();
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Final flag must be true regardless of previous toggles");
    }

    @Test
    void addDiscoveredSecretKeysHandlers_doesNotAffectOtherBooleanFlags() {
        // Capture the default values of all other boolean flags before the call
        boolean defaultSources = builder.isAddDefaultSources();
        boolean defaultInterceptors = builder.isAddDefaultInterceptors();
        boolean discoveredConverters = builder.isAddDiscoveredConverters();
        boolean discoveredInterceptors = builder.isAddDiscoveredInterceptors();
        boolean discoveredSources = builder.isAddDiscoveredSources();
        boolean discoveredValidator = builder.isAddDiscoveredValidator();
        boolean discoveredCustomizers = builder.isAddDiscoveredCustomizers();
        // Invoke the method under test
        builder.addDiscoveredSecretKeysHandlers();
        // Verify that each unrelated flag retained its original value
        assertEquals(defaultSources, builder.isAddDefaultSources(), "addDefaultSources flag must remain unchanged");
        assertEquals(defaultInterceptors, builder.isAddDefaultInterceptors(), "addDefaultInterceptors flag must remain unchanged");
        assertEquals(discoveredConverters, builder.isAddDiscoveredConverters(), "addDiscoveredConverters flag must remain unchanged");
        assertEquals(discoveredInterceptors, builder.isAddDiscoveredInterceptors(), "addDiscoveredInterceptors flag must remain unchanged");
        assertEquals(discoveredSources, builder.isAddDiscoveredSources(), "addDiscoveredSources flag must remain unchanged");
        assertEquals(discoveredValidator, builder.isAddDiscoveredValidator(), "addDiscoveredValidator flag must remain unchanged");
        assertEquals(discoveredCustomizers, builder.isAddDiscoveredCustomizers(), "addDiscoveredCustomizers flag must remain unchanged");
    }

    @Test
    void chainOtherMethodsBeforeAddDiscoveredSecretKeysHandlers_returnsSameInstance() {
        // Call a few other builder methods first
        builder.withProfile("test").withSecretKeys("my.secret");
        // Now invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredSecretKeysHandlers();
        assertSame(builder, returned, "Method must still return the original builder after prior chaining");
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Flag must be true after the call");
    }

//     @Test
//     void addDiscoveredSecretKeysHandlers_afterBuild_throwsIllegalStateException() {
//         // Build the configuration – after this the builder should be locked
//         SmallRyeConfig config = builder.build();
//         assertNotNull(config, "build() should produce a non‑null SmallRyeConfig");
//         // Any further mutation attempt must fail
//         IllegalStateException exception = assertThrows(IllegalStateException.class, () -> builder.addDiscoveredSecretKeysHandlers(), "Calling addDiscoveredSecretKeysHandlers() after build() must throw IllegalStateException");
//         // Optional: verify exception message contains a hint about the builder being immutable
//         assertTrue(exception.getMessage().toLowerCase().contains("already built") || exception.getMessage().toLowerCase().contains("illegal state"), "Exception message should indicate that the builder is already built");
//     }
}