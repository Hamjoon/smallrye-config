package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for {@link ConfigurableConfigSource#getName()}.
 *
 * The method simply returns {@code factory.getClass().getName()}, therefore the test verifies that the
 * returned value matches the runtime class ConfigurableConfigSource_getName_Test{@link ConfigSourceFactory} instance supplied to the
 * {@link ConfigurableConfigSource} constructor.
 */
@ExtendWith(MockitoExtension.class)
class ConfigurableConfigSource_getName_Test {

    /** Mocked factory that will be passed to the {@link ConfigurableConfigSource} under test. */
    @Mock
    ConfigSourceFactory factory;

    /** Instance of the class under test. */
    ConfigurableConfigSource configSource;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    @BeforeEach
    void setupBeforeEach() {
        // The mock is injected by MockitoExtension, we just create the object under test.
        configSource = new ConfigurableConfigSource(factory);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental reuse.
        configSource = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up.
    }

    @Test
    void getName_returnsFactoryClassName() {
        // GIVEN – the ConfigurableConfigSource has been constructed with a mocked factory
        // (the mock is already injected by Mockito)

        // WHEN
        String actualName = configSource.getName();

        // THEN
        String expectedName = factory.getClass().getName();
        assertEquals(expectedName, actualName,
                "ConfigurableConfigSource#getName() should return the runtime class ConfigurableConfigSource_getName_Testfactory");
    }
}