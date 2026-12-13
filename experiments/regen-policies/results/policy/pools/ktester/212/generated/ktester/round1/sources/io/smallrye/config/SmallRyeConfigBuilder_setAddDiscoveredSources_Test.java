package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_setAddDiscoveredSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in large test suites
        builder = null;
    }

    @Test
    void setAddDiscoveredSources_true_returnsSameBuilder_andUpdatesFlag() {
        // given
        boolean expected = true;
        // when
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSources(expected);
        // then
        assertSame(builder, returned, "setAddDiscoveredSources should return the same builder instance");
        assertTrue(builder.isAddDiscoveredSources(), "After setting to true, isAddDiscoveredSources() should return true");
    }

    @Test
    void setAddDiscoveredSources_false_returnsSameBuilder_andUpdatesFlag() {
        // given
        // first set to true to ensure the flag actually changes
        builder.setAddDiscoveredSources(true);
        assertTrue(builder.isAddDiscoveredSources(), "Pre‑condition: flag should be true");
        boolean expected = false;
        // when
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSources(expected);
        // then
        assertSame(builder, returned, "setAddDiscoveredSources should return the same builder instance");
        assertFalse(builder.isAddDiscoveredSources(), "After setting to false, isAddDiscoveredSources() should return false");
    }

    @Test
    void defaultState_isAddDiscoveredSources_isFalse() {
        // No invocation performed – the builder should be in its default state.
        assertFalse(builder.isAddDiscoveredSources(), "A newly created builder must have addDiscoveredSources flag set to false");
    }

    @Test
    void toggleSequence_trueThenFalse_resultsInFalse() {
        // true → false
        builder.setAddDiscoveredSources(true);
        builder.setAddDiscoveredSources(false);
        assertFalse(builder.isAddDiscoveredSources(), "After toggling true then false the final flag must be false");
    }

    @Test
    void idempotentCall_trueTwice_keepsTrue() {
        builder.setAddDiscoveredSources(true);
        SmallRyeConfigBuilder firstReturn = builder.setAddDiscoveredSources(true);
        assertSame(builder, firstReturn, "Fluent API must keep returning the same instance");
        assertTrue(builder.isAddDiscoveredSources(), "Calling setAddDiscoveredSources(true) twice should leave the flag true");
    }

    @Test
    void falseThenTrueToggle_resultsInTrue() {
        // start from default (false), set false explicitly, then true
        builder.setAddDiscoveredSources(false);
        builder.setAddDiscoveredSources(true);
        assertTrue(builder.isAddDiscoveredSources(), "After false → true the final flag must be true");
    }

    @Test
    void multipleAlternatingToggles_endsWithFalse() {
        // true → false → true → false
        builder.setAddDiscoveredSources(true);
        builder.setAddDiscoveredSources(false);
        builder.setAddDiscoveredSources(true);
        builder.setAddDiscoveredSources(false);
        assertFalse(builder.isAddDiscoveredSources(), "After an even number of toggles the flag should be false");
    }

    @Test
    void setAddDiscoveredSources_doesNotAffectOtherFlags() {
        // only modify addDiscoveredSources
        builder.setAddDiscoveredSources(true);
        assertTrue(builder.isAddDiscoveredSources(), "addDiscoveredSources should be true");
        assertFalse(builder.isAddDefaultSources(), "Other flags must stay at their default false value");
        assertFalse(builder.isAddDefaultInterceptors(), "Other flags must stay at their default false value");
        assertFalse(builder.isAddDiscoveredConverters(), "Other flags must stay at their default false value");
        assertFalse(builder.isAddDiscoveredInterceptors(), "Other flags must stay at their default false value");
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "Other flags must stay at their default false value");
        assertFalse(builder.isAddDiscoveredValidator(), "Other flags must stay at their default false value");
        assertFalse(builder.isAddPropertiesSources(), "Other flags must stay at their default false value");
        assertFalse(builder.isAddSystemSources(), "Other flags must stay at their default false value");
    }

    @Test
    void fluentChainingWithOtherBuilderMethods_keepsSameInstance_andFinalFlag() {
        // Chain: set true → withDefaultValue → set false
        SmallRyeConfigBuilder returned1 = builder.setAddDiscoveredSources(true);
        SmallRyeConfigBuilder returned2 = builder.withDefaultValue("my.prop", "123");
        SmallRyeConfigBuilder returned3 = builder.setAddDiscoveredSources(false);
        // All calls must return the original builder instance
        assertAll(() -> assertSame(builder, returned1, "First call should return the same instance"), () -> assertSame(builder, returned2, "withDefaultValue should return the same instance"), () -> assertSame(builder, returned3, "Second setAddDiscoveredSources should return the same instance"));
        // Final state must reflect the last call
        assertFalse(builder.isAddDiscoveredSources(), "After the final call with false, the flag must be false");
    }

//     @Test
//     void statePersistsAfterBuild_mockedBuild_keepsFlagAndInstance() {
//         // Spy the builder so we can stub the heavy build() method
//         SmallRyeConfigBuilder spyBuilder = spy(new SmallRyeConfigBuilder());
//         // Stub build() to return a dummy SmallRyeConfig without executing real logic
//         SmallRyeConfig dummyConfig = mock(SmallRyeConfig.class);
//         doReturn(dummyConfig).when(spyBuilder).build();
//         // Perform operations before and after build()
//         spyBuilder.setAddDiscoveredSources(true);
//         assertTrue(spyBuilder.isAddDiscoveredSources(), "Flag should be true before build");
//         // Call the mocked build()
//         SmallRyeConfig built = spyBuilder.build();
//         assertNotNull(built, "Mocked build should return a non‑null config");
//         // After build, change the flag again
//         SmallRyeConfigBuilder returned = spyBuilder.setAddDiscoveredSources(false);
//         // Verify that the builder instance is still the same and the flag updated
//         assertSame(spyBuilder, returned, "Builder instance must stay the same after build");
//         assertFalse(spyBuilder.isAddDiscoveredSources(), "Flag must be false after the second setAddDiscoveredSources call");
//     }
}