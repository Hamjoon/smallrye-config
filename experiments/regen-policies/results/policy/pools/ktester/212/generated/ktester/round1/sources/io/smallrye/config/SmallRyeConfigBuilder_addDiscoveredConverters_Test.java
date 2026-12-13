package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addDiscoveredConverters_Test{

    private SmallRyeConfigBuilder builder;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for these tests
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – not strictly required but keeps the pattern clear
        builder = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required
    }

    @Test
    void addDiscoveredConverters_shouldReturnSameBuilderInstance() {
        // given
        SmallRyeConfigBuilder returned = builder.addDiscoveredConverters();

        // then
        assertSame(builder, returned, "addDiscoveredConverters should return the same builder instance");
    }

    @Test
    void addDiscoveredConverters_shouldSetFlagToTrue() {
        // given – the flag is false by default
        assertFalse(builder.isAddDiscoveredConverters(),
                "Pre‑condition: addDiscoveredConverters flag should be false before invocation");

        // when
        builder.addDiscoveredConverters();

        // then
        assertTrue(builder.isAddDiscoveredConverters(),
                "addDiscoveredConverters should set the internal flag to true");
    }

    @Test
    void addDiscoveredConverters_isIdempotent() {
        // given
        builder.addDiscoveredConverters(); // first call

        // when
        builder.addDiscoveredConverters(); // second call – should not change state

        // then
        assertTrue(builder.isAddDiscoveredConverters(),
                "Calling addDiscoveredConverters multiple times must keep the flag true");
    }
}