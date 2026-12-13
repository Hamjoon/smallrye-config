package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_isAddDiscoveredInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder instance for each test to avoid cross‑test pollution.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC in long test suites.
        builder = null;
    }

    @Test
    @DisplayName("Default value of addDiscoveredInterceptors should be false")
    void defaultIsFalse() {
        assertFalse(builder.isAddDiscoveredInterceptors(), "When a SmallRyeConfigBuilder is created the flag should be false by default");
    }

    @Test
    @DisplayName("Setting addDiscoveredInterceptors to true should be reflected by the getter")
    void setTrueReflectsInGetter() {
        builder.setAddDiscoveredInterceptors(true);
        assertTrue(builder.isAddDiscoveredInterceptors(), "After calling setAddDiscoveredInterceptors(true) the getter must return true");
    }

    @Test
    @DisplayName("Setting addDiscoveredInterceptors to false after true should be reflected by the getter")
    void setFalseReflectsInGetter() {
        // first set to true to ensure the flag can change
        builder.setAddDiscoveredInterceptors(true);
        assertTrue(builder.isAddDiscoveredInterceptors(), "Pre‑condition: flag should be true after setting true");
        // now set to false and verify
        builder.setAddDiscoveredInterceptors(false);
        assertFalse(builder.isAddDiscoveredInterceptors(), "After calling setAddDiscoveredInterceptors(false) the getter must return false");
    }

    @Test
    @DisplayName("Unrelated setter does not change addDiscoveredInterceptors flag")
    void unrelatedSetterDoesNotAffectFlag() {
        builder.setAddDiscoveredInterceptors(true);
        // unrelated setter
        builder.setAddDefaultSources(true);
        assertTrue(builder.isAddDiscoveredInterceptors(), "Calling an unrelated setter must not modify the flag");
    }

    @Test
    @DisplayName("Flag respects latest setter after unrelated setter")
    void flagRespectsLatestSetterAfterUnrelated() {
        builder.setAddDiscoveredInterceptors(true);
        // unrelated
        builder.setAddDefaultSources(true);
        builder.setAddDiscoveredInterceptors(false);
        assertFalse(builder.isAddDiscoveredInterceptors(), "After resetting the flag with the setter, the getter must reflect false");
    }

    @Test
    @DisplayName("Calling addDiscoveredInterceptors() sets flag to true")
    void methodCallSetsFlagTrue() {
        builder.addDiscoveredInterceptors();
        assertTrue(builder.isAddDiscoveredInterceptors(), "addDiscoveredInterceptors() should turn the flag on");
    }

    @Test
    @DisplayName("addDiscoveredInterceptors() after explicit false turns flag true")
    void methodOverridesExplicitFalse() {
        builder.setAddDiscoveredInterceptors(false);
        builder.addDiscoveredInterceptors();
        assertTrue(builder.isAddDiscoveredInterceptors(), "Method call must override a previous explicit false");
    }

    @Test
    @DisplayName("Multiple calls to addDiscoveredInterceptors() are idempotent")
    void multipleMethodCallsIdempotent() {
        builder.addDiscoveredInterceptors();
        // second call
        builder.addDiscoveredInterceptors();
        assertTrue(builder.isAddDiscoveredInterceptors(), "Repeated method calls must leave flag true");
    }

    @Test
    @DisplayName("Calling setAddDiscoveredInterceptors(true) twice leaves flag true")
    void setterTrueIdempotent() {
        builder.setAddDiscoveredInterceptors(true);
        // second call
        builder.setAddDiscoveredInterceptors(true);
        assertTrue(builder.isAddDiscoveredInterceptors(), "Repeated true setter calls must keep flag true");
    }

    @Test
    @DisplayName("Calling setAddDiscoveredInterceptors(false) twice leaves flag false")
    void setterFalseIdempotent() {
        builder.setAddDiscoveredInterceptors(false);
        // second call
        builder.setAddDiscoveredInterceptors(false);
        assertFalse(builder.isAddDiscoveredInterceptors(), "Repeated false setter calls must keep flag false");
    }

    @Test
    @DisplayName("Explicit setter after method call overrides flag to false")
    void setterOverridesMethodCall() {
        // flag becomes true
        builder.addDiscoveredInterceptors();
        // explicit override
        builder.setAddDiscoveredInterceptors(false);
        assertFalse(builder.isAddDiscoveredInterceptors(), "Setter must win over a previous method call");
    }

//     @Test
//     @DisplayName("Method call after explicit false overrides flag to true")
//     void methodOverridesExplicitFalse() {
//         builder.setAddDiscoveredInterceptors(false);
//         // should turn true again
//         builder.addDiscoveredInterceptors();
//         assertTrue(builder.isAddDiscoveredInterceptors(), "Method call must override a previous explicit false");
//     }

    @Test
    @DisplayName("Method call after explicit false overrides flag to true")
    void methodCallOverridesExplicitFalse() {
        builder.setAddDiscoveredInterceptors(false);
        // should turn true again
        builder.addDiscoveredInterceptors();
        assertTrue(builder.isAddDiscoveredInterceptors(), "Method call must override a previous explicit false");
    }

    // Renamed to avoid duplicate method name
    @Test
    @DisplayName("Method call after explicit false overrides flag to true (second occurrence)")
    void methodCallOverridesExplicitFalse2() {
        builder.setAddDiscoveredInterceptors(false);
        // should turn true again
        builder.addDiscoveredInterceptors();
        assertTrue(builder.isAddDiscoveredInterceptors(), "Method call must override a previous explicit false");
    }
}