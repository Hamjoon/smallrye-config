package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class SmallRyeConfigBuilder_isAddDiscoveredSources_Test {

    /**
     * Instance used in each test.
     */
    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh builder for each test guarantees isolation.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no stray state leaks between tests.
        builder = null;
    }

    @Test
    @DisplayName("Default value of addDiscoveredSources is false")
    void defaultIsAddDiscoveredSources_isFalse() {
        // given – a freshly created builder (handled in @BeforeEach)
        // when
        boolean result = builder.isAddDiscoveredSources();
        // then
        assertFalse(result, "A newly created SmallRyeConfigBuilder should not add discovered sources by default");
    }

    @Test
    @DisplayName("setAddDiscoveredSources(true) makes isAddDiscoveredSources() return true")
    void setAddDiscoveredSources_true() {
        // given
        builder.setAddDiscoveredSources(true);
        // when
        boolean result = builder.isAddDiscoveredSources();
        // then
        assertTrue(result, "After calling setAddDiscoveredSources(true) the builder must report true");
    }

    @Test
    @DisplayName("setAddDiscoveredSources(false) makes isAddDiscoveredSources() return false")
    void setAddDiscoveredSources_false() {
        // given – first enable the flag to ensure the setter really flips it back
        builder.setAddDiscoveredSources(true);
        assertTrue(builder.isAddDiscoveredSources(), "Pre‑condition: flag should be true after first setter call");
        // when
        builder.setAddDiscoveredSources(false);
        boolean result = builder.isAddDiscoveredSources();
        // then
        assertFalse(result, "After calling setAddDiscoveredSources(false) the builder must report false");
    }

    @Test
    @DisplayName("Unrelated setters must not affect addDiscoveredSources")
    void unrelatedSetterDoesNotChangeFlag() {
        // given – default flag is false
        assertFalse(builder.isAddDiscoveredSources(), "Pre‑condition: flag should be false initially");
        // when – invoke an unrelated setter
        builder.setAddDefaultSources(true);
        // then – the flag must stay unchanged
        assertFalse(builder.isAddDiscoveredSources(), "Calling setAddDefaultSources(true) must not modify addDiscoveredSources");
    }

    @Test
    @DisplayName("Calling setAddDiscoveredSources(true) twice keeps the flag true (idempotent)")
    void setAddDiscoveredSources_trueTwice() {
        // given
        builder.setAddDiscoveredSources(true);
        // when – call the same setter again
        builder.setAddDiscoveredSources(true);
        // then
        assertTrue(builder.isAddDiscoveredSources(), "Repeated calls to setAddDiscoveredSources(true) must leave the flag true");
    }

    @Test
    @DisplayName("Calling setAddDiscoveredSources(false) twice keeps the flag false (idempotent)")
    void setAddDiscoveredSources_falseTwice() {
        // given – ensure the flag is false initially
        assertFalse(builder.isAddDiscoveredSources(), "Pre‑condition: flag should be false initially");
        // when – call setter twice
        builder.setAddDiscoveredSources(false);
        builder.setAddDiscoveredSources(false);
        // then
        assertFalse(builder.isAddDiscoveredSources(), "Repeated calls to setAddDiscoveredSources(false) must leave the flag false");
    }

    @Test
    @DisplayName("Sequence true → false → true results in true")
    void sequenceTrueFalseTrue() {
        // given
        builder.setAddDiscoveredSources(true);
        builder.setAddDiscoveredSources(false);
        // when
        builder.setAddDiscoveredSources(true);
        // then
        assertTrue(builder.isAddDiscoveredSources(), "The last assignment (true) should be reflected by the getter");
    }

    @Test
    @DisplayName("Explicitly setting false when already false leaves it false")
    void explicitFalseWhenAlreadyFalse() {
        // given – default is false
        assertFalse(builder.isAddDiscoveredSources(), "Pre‑condition: flag should be false initially");
        // when
        builder.setAddDiscoveredSources(false);
        // then
        assertFalse(builder.isAddDiscoveredSources(), "Setting false on an already false flag must keep it false");
    }

    @Test
    @DisplayName("setAddDiscoveredSources(true), unrelated setter, setAddDiscoveredSources(true) keeps true")
    void trueUnrelatedTrueSequence() {
        // given
        builder.setAddDiscoveredSources(true);
        // when – call an unrelated setter in the middle
        builder.setAddDefaultSources(true);
        // and set true again
        builder.setAddDiscoveredSources(true);
        // then
        assertTrue(builder.isAddDiscoveredSources(), "Flag must stay true after unrelated setter and another true assignment");
    }
}
