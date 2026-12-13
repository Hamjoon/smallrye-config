package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_setAddSystemSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure the reference is cleared between tests.
        builder = null;
    }

    @Test
    void setAddSystemSources_true_returnsSameBuilder_andUpdatesFlag() {
        // given
        assertFalse(builder.isAddSystemSources(), "Default value should be false");
        // when
        SmallRyeConfigBuilder returned = builder.setAddSystemSources(true);
        // then
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        assertTrue(builder.isAddSystemSources(), "Flag should be true after setting to true");
    }

    @Test
    void setAddSystemSources_false_returnsSameBuilder_andUpdatesFlag() {
        // given
        // set to true first to verify change back to false
        builder.setAddSystemSources(true);
        assertTrue(builder.isAddSystemSources(), "Pre‑condition: flag should be true");
        // when
        SmallRyeConfigBuilder returned = builder.setAddSystemSources(false);
        // then
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        assertFalse(builder.isAddSystemSources(), "Flag should be false after setting to false");
    }

    @Test
    void setAddSystemSources_chaining_overwritesPreviousValue() {
        // given
        assertFalse(builder.isAddSystemSources(), "Default value should be false");
        // when: chain two calls – first true, then false
        SmallRyeConfigBuilder afterFirst = builder.setAddSystemSources(true);
        SmallRyeConfigBuilder afterSecond = afterFirst.setAddSystemSources(false);
        // then
        // both calls must return the original builder instance
        assertSame(builder, afterFirst, "First call should return the original builder for chaining");
        assertSame(builder, afterSecond, "Second call should also return the original builder for chaining");
        // final state must reflect the last call (false)
        assertFalse(builder.isAddSystemSources(), "After chaining true then false, the flag should be false");
    }
}
