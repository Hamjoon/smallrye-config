package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
// <-- added
import java.util.OptionalInt;

@ExtendWith(MockitoExtension.class)
class ConfigurableConfigSource_getOrdinal_Test {

    // ------------------------------------------------------------------------
    @Mock
    ConfigSourceFactory // dependency of ConfigurableConfigSource
    factory;

    // the class under test
    ConfigurableConfigSource underTest;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh instance of the class under test is created before each test.
        // The mocked factory is injected via the constructor.
        underTest = new ConfigurableConfigSource(factory);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions with the mock to keep tests independent.
        reset(factory);
    }

    // ------------------------------------------------------------------------
    @Test
    void getOrdinal_returnsFactoryPriority_whenPresent() {
        // GIVEN
        int expectedPriority = 250;
        when(factory.getPriority()).thenReturn(OptionalInt.of(expectedPriority));
        // WHEN
        int actual = underTest.getOrdinal();
        // THEN
        assertEquals(expectedPriority, actual, "getOrdinal() should return the priority supplied by the factory");
        verify(factory, times(1)).getPriority();
    }

    @Test
    void getOrdinal_returnsDefaultOrdinal_whenFactoryPriorityAbsent() {
        // GIVEN
        when(factory.getPriority()).thenReturn(OptionalInt.empty());
        // WHEN
        int actual = underTest.getOrdinal();
        // THEN
        assertEquals(ConfigurableConfigSource.DEFAULT_ORDINAL, actual, "When the factory does not provide a priority, getOrdinal() must fall back to DEFAULT_ORDINAL");
        verify(factory, times(1)).getPriority();
    }

    /**
     * Parameterized test that verifies {@code getOrdinal()} correctly forwards
     * any integer value supplied by the factory – including zero, negative,
     * {@code Integer.MAX_VALUE} and {@code Integer.MIN_VALUE}.
     */
    @ParameterizedTest(name = "[{index}] factory priority = {0}")
    @CsvSource({ // Integer.MAX_VALUE
    "0", // Integer.MAX_VALUE
    "-10", // Integer.MIN_VALUE
    "2147483647", "-2147483648" })
    void getOrdinal_returnsExactFactoryPriority_forVariousIntegers(int priority) {
        // GIVEN
        when(factory.getPriority()).thenReturn(OptionalInt.of(priority));
        // WHEN
        int actual = underTest.getOrdinal();
        // THEN
        assertEquals(priority, actual, "getOrdinal() should return the exact priority value provided by the factory");
        verify(factory, times(1)).getPriority();
    }

    @Test
    void getOrdinal_throws_NullPointerException_whenFactoryIsNull() {
        // GIVEN a ConfigurableConfigSource constructed with a null factory
        ConfigurableConfigSource sourceWithNullFactory = new ConfigurableConfigSource(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, sourceWithNullFactory::getOrdinal, "Calling getOrdinal() with a null factory should throw NullPointerException");
    }

    @Test
    void getOrdinal_throws_NullPointerException_whenFactoryReturnsNull() {
        // GIVEN the factory returns null instead of an OptionalInt
        when(factory.getPriority()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, underTest::getOrdinal, "If factory.getPriority() returns null, getOrdinal() should throw NullPointerException");
        verify(factory, times(1)).getPriority();
    }

    @Test
    void getOrdinal_propagates_uncheckedException_fromFactory() {
        // GIVEN the factory throws an IllegalStateException
        when(factory.getPriority()).thenThrow(new IllegalStateException("factory failure"));
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, underTest::getOrdinal, "Exceptions from factory.getPriority() must propagate unchanged");
        assertEquals("factory failure", thrown.getMessage());
        verify(factory, times(1)).getPriority();
    }
}
