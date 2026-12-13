package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import java.util.Set;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashSet;

@ExtendWith(MockitoExtension.class)
class ConfigurableConfigSource_getPropertyNames_Test {

    // -----------------------------------------------------------------------
    @Mock
    ConfigSourceFactory // dependency of ConfigurableConfigSource
    factoryMock;

    // class under test
    ConfigurableConfigSource configSource;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks (handled by MockitoExtension) and create the instance under test.
        configSource = new ConfigurableConfigSource(factoryMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interactions leaking between tests.
        reset(factoryMock);
    }

    // -----------------------------------------------------------------------
    @Test
    void getPropertyNames_shouldReturnAnEmptySet() {
        // GIVEN – the ConfigurableConfigSource has been instantiated (done in @BeforeEach)
        // WHEN
        Set<String> propertyNames = configSource.getPropertyNames();
        // THEN
        assertNotNull(propertyNames, "The returned Set must not be null");
        assertTrue(propertyNames.isEmpty(), "The returned Set must be empty");
        // Verify that the method does not interact with the factory (no side‑effects expected)
        verifyNoInteractions(factoryMock);
    }

    @Test
    void getPropertyNames_returnedSetShouldBeMutable() {
        // GIVEN
        Set<String> propertyNames = configSource.getPropertyNames();
        // WHEN – add a new element
        propertyNames.add("my.custom.key");
        // THEN – the element is present and no UnsupportedOperationException was thrown
        assertTrue(propertyNames.contains("my.custom.key"), "The Set returned by getPropertyNames() must be mutable");
        // No interaction with the factory is expected
        verifyNoInteractions(factoryMock);
    }

    @Test
    void getPropertyNames_eachCallReturnsANewIndependentSet() {
        // GIVEN – first call
        Set<String> firstSet = configSource.getPropertyNames();
        firstSet.add("temp.key");
        // WHEN – second call
        Set<String> secondSet = configSource.getPropertyNames();
        // THEN – the second set must be fresh and empty, proving independence
        assertTrue(secondSet.isEmpty(), "A new call to getPropertyNames() should return a fresh empty Set");
        assertFalse(secondSet.contains("temp.key"), "Modifications to a previously returned Set must not affect a new Set");
        // Verify no factory interaction
        verifyNoInteractions(factoryMock);
    }

    @Test
    void getPropertyNames_returnsConcreteHashSetImplementation() {
        // GIVEN
        Set<String> propertyNames = configSource.getPropertyNames();
        // THEN – the concrete class should be java.util.HashSet
        assertTrue(propertyNames instanceof HashSet, "The concrete implementation returned should be a HashSet");
        // Verify no side‑effects on the factory
        verifyNoInteractions(factoryMock);
    }
}
