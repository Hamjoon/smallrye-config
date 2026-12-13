package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigurableConfigSource_getPropertyNames_Test {

    @Mock
    ConfigSourceFactory // dependency for the constructor
    mockFactory;

    ConfigurableConfigSource configurableConfigSource;

    @BeforeEach
    void setupBeforeEach() {
        // Create the instance under test with the mocked factory
        configurableConfigSource = new ConfigurableConfigSource(mockFactory);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the instance reference
        configurableConfigSource = null;
    }

    @Test
    void getPropertyNames_ShouldReturnEmptySet() {
        // given – the ConfigurableConfigSource instance is already created in @BeforeEach
        // when
        Set<String> propertyNames = configurableConfigSource.getPropertyNames();
        // then
        assertNotNull(propertyNames, "The returned Set must not be null");
        assertTrue(propertyNames.isEmpty(), "The Set returned by getPropertyNames() should be empty");
    }

    @Test
    void getPropertyNames_ShouldReturnNewInstanceEachCall() {
        // given
        Set<String> firstCall = configurableConfigSource.getPropertyNames();
        // when
        Set<String> secondCall = configurableConfigSource.getPropertyNames();
        // then
        assertNotSame(firstCall, secondCall, "Each invocation of getPropertyNames() should return a new Set instance");
        assertTrue(firstCall.isEmpty() && secondCall.isEmpty(), "Both Sets should be empty");
    }
}
