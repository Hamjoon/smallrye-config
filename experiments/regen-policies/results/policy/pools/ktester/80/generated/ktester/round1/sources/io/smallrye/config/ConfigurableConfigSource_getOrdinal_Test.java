package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.OptionalInt;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class ConfigurableConfigSource_getOrdinal_Test {

    @Mock
    ConfigSourceFactory factoryMock;

    ConfigurableConfigSource underTest;

    @BeforeEach
    void setupBeforeEach() {
        // The mock is injected by MockitoExtension, we just create the object under test
        underTest = new ConfigurableConfigSource(factoryMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep each test isolated
        reset(factoryMock);
    }

    @Test
    void getOrdinal_returnsFactoryPriorityWhenPresent() {
        // given
        int expectedPriority = 250;
        when(factoryMock.getPriority()).thenReturn(OptionalInt.of(expectedPriority));
        // when
        int actual = underTest.getOrdinal();
        // then
        assertEquals(expectedPriority, actual, "Ordinal should be the priority supplied by the factory");
        verify(factoryMock, times(1)).getPriority();
    }

    @Test
    void getOrdinal_returnsDefaultWhenFactoryPriorityAbsent() {
        // given
        when(factoryMock.getPriority()).thenReturn(OptionalInt.empty());
        // when
        int actual = underTest.getOrdinal();
        // then
        assertEquals(ConfigSource.DEFAULT_ORDINAL, actual, "Ordinal should fall back to ConfigSource.DEFAULT_ORDINAL when factory priority is absent");
        verify(factoryMock, times(1)).getPriority();
    }

    /**
     * Parameterized test for numeric edge cases: zero, negative and max int values.
     * The factory returns the supplied value wrapped in {@link OptionalInt},
     * and the method should return it unchanged.
     */
    @ParameterizedTest(name = "[{index}] factory returns {0}")
    @CsvSource({ "0", "-10", // Integer.MAX_VALUE
    "2147483647" })
    void getOrdinal_returnsExactValueForEdgeCases(int priority) {
        // given
        when(factoryMock.getPriority()).thenReturn(OptionalInt.of(priority));
        // when
        int actual = underTest.getOrdinal();
        // then
        assertEquals(priority, actual, "Ordinal should equal the exact priority value returned by the factory");
        verify(factoryMock, times(1)).getPriority();
    }

    @Test
    void getOrdinal_propagatesExceptionFromFactory() {
        // given
        RuntimeException boom = new RuntimeException("boom");
        when(factoryMock.getPriority()).thenThrow(boom);
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> underTest.getOrdinal(), "Exception from factory should be propagated unchanged");
        assertSame(boom, thrown, "The thrown exception should be the same instance as produced by the mock");
        verify(factoryMock, times(1)).getPriority();
    }
}
