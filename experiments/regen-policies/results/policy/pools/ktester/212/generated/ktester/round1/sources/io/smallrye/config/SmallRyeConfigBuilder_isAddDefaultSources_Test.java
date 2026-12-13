package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_isAddDefaultSources_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Runs before each test method. Creates a fresh {@link SmallRyeConfigBuilder}
     * instance so that tests are isolated from each other.
     */
    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Runs after each test method. Clears the reference to help the garbage collector
     * and to make sure no accidental state leaks between tests.
     */
    @AfterEach
    void teardownAfterEach() {
        builder = null;
    }

    /**
     * Verify the default value of {@code addDefaultSources} is {@code false}
     * when a builder is created with the no‑arg constructor.
     */
    @Test
    void defaultIsAddDefaultSources_isFalse() {
        assertFalse(builder.isAddDefaultSources(), "Newly created SmallRyeConfigBuilder should not add default sources by default");
    }

    /**
     * Verify that the fluent {@code setAddDefaultSources(boolean)} method correctly
     * updates the internal flag.
     */
    @Test
    void setAddDefaultSources_trueChangesFlag() {
        SmallRyeConfigBuilder returned = builder.setAddDefaultSources(true);
        assertSame(builder, returned, "setAddDefaultSources should return the builder itself");
        assertTrue(builder.isAddDefaultSources(), "After calling setAddDefaultSources(true) the flag should be true");
    }

    /**
     * Verify that calling {@code setAddDefaultSources(false)} resets the flag.
     */
    @Test
    void setAddDefaultSources_falseResetsFlag() {
        builder.setAddDefaultSources(true);
        assertTrue(builder.isAddDefaultSources(), "Pre‑condition: flag should be true after setting true");
        builder.setAddDefaultSources(false);
        assertFalse(builder.isAddDefaultSources(), "After calling setAddDefaultSources(false) the flag should be false");
    }

    /**
     * Verify that the convenience method {@code addDefaultSources()} (which implements
     * {@link ConfigBuilder#addDefaultSources()}) sets the flag to {@code true}.
     */
    @Test
    void addDefaultSources_methodSetsFlag() {
        SmallRyeConfigBuilder returned = builder.addDefaultSources();
        assertSame(builder, returned, "addDefaultSources should return the builder itself");
        assertTrue(builder.isAddDefaultSources(), "addDefaultSources() should enable the add‑default‑sources flag");
    }

    /**
     * Verify that calling {@code addDefaultSources()} multiple times does not toggle
     * the flag back to {@code false}.
     */
    @Test
    void addDefaultSources_idempotent() {
        builder.addDefaultSources();
        assertTrue(builder.isAddDefaultSources(), "Flag should be true after first call");
        // second call – should stay true
        builder.addDefaultSources();
        assertTrue(builder.isAddDefaultSources(), "Flag should remain true after subsequent calls to addDefaultSources()");
    }

    /**
     * Mixed calls: set true then call addDefaultSources() – flag stays true.
     */
    @Test
    void mixedCalls_setTrue_thenAddDefaultSources_staysTrue() {
        builder.setAddDefaultSources(true);
        assertTrue(builder.isAddDefaultSources(), "Pre‑condition: flag should be true after setAddDefaultSources(true)");
        builder.addDefaultSources();
        assertTrue(builder.isAddDefaultSources(), "After calling addDefaultSources() the flag must still be true");
    }

    /**
     * Mixed calls: addDefaultSources() then set false – flag becomes false.
     */
    @Test
    void mixedCalls_addDefaultSources_thenSetFalse_becomesFalse() {
        builder.addDefaultSources();
        assertTrue(builder.isAddDefaultSources(), "Pre‑condition: flag should be true after addDefaultSources()");
        builder.setAddDefaultSources(false);
        assertFalse(builder.isAddDefaultSources(), "After calling setAddDefaultSources(false) the flag must be false");
    }

    /**
     * Idempotent: setAddDefaultSources(true) called twice – flag stays true.
     */
    @Test
    void idempotent_setTrue_twice_staysTrue() {
        builder.setAddDefaultSources(true);
        assertTrue(builder.isAddDefaultSources(), "Flag should be true after first setAddDefaultSources(true)");
        // second call
        builder.setAddDefaultSources(true);
        assertTrue(builder.isAddDefaultSources(), "Flag should remain true after second setAddDefaultSources(true)");
    }

    /**
     * Idempotent: setAddDefaultSources(false) called twice – flag stays false.
     */
    @Test
    void idempotent_setFalse_twice_staysFalse() {
        builder.setAddDefaultSources(false);
        assertFalse(builder.isAddDefaultSources(), "Flag should be false after first setAddDefaultSources(false)");
        // second call
        builder.setAddDefaultSources(false);
        assertFalse(builder.isAddDefaultSources(), "Flag should remain false after second setAddDefaultSources(false)");
    }

    /**
     * State transition: true → false → true – final flag must be true.
     */
    @Test
    void stateTransition_trueFalseTrue_finalTrue() {
        builder.setAddDefaultSources(true);
        assertTrue(builder.isAddDefaultSources(), "After first setAddDefaultSources(true) flag should be true");
        builder.setAddDefaultSources(false);
        assertFalse(builder.isAddDefaultSources(), "After setAddDefaultSources(false) flag should be false");
        builder.setAddDefaultSources(true);
        assertTrue(builder.isAddDefaultSources(), "After final setAddDefaultSources(true) flag must be true");
    }

    /**
     * State transition: addDefaultSources() → false → false – final flag must be false.
     */
    @Test
    void stateTransition_addThenFalseTwice_finalFalse() {
        builder.addDefaultSources();
        assertTrue(builder.isAddDefaultSources(), "After addDefaultSources() flag should be true");
        builder.setAddDefaultSources(false);
        assertFalse(builder.isAddDefaultSources(), "After first setAddDefaultSources(false) flag should be false");
        // second false – should stay false
        builder.setAddDefaultSources(false);
        assertFalse(builder.isAddDefaultSources(), "After second setAddDefaultSources(false) flag must remain false");
    }
}