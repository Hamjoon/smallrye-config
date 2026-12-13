package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import java.util.OptionalInt;

@ExtendWith(MockitoExtension.class)
class ConfigurableConfigSource_getOrdinal_Test {

    @Mock
    ConfigSourceFactory factoryMock;

    ConfigurableConfigSource configurableConfigSource;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with a fresh mock before each test
        configurableConfigSource = new ConfigurableConfigSource(factoryMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test interference
        reset(factoryMock);
    }

    private static Stream<Arguments> nonEmptyPriorityProvider() {
        return Stream.of(// regular value
        Arguments.of(OptionalInt.of(250), 250), // extreme values
        Arguments.of(OptionalInt.of(Integer.MIN_VALUE), Integer.MIN_VALUE), Arguments.of(OptionalInt.of(Integer.MAX_VALUE), Integer.MAX_VALUE), // zero and negative values
        Arguments.of(OptionalInt.of(0), 0), Arguments.of(OptionalInt.of(-1), -1));
    }

    @Test
    void getOrdinal_returnsFactoryPriorityWhenPresent() {
        // given
        int expectedPriority = 250;
        when(factoryMock.getPriority()).thenReturn(OptionalInt.of(expectedPriority));
        // when
        int actual = configurableConfigSource.getOrdinal();
        // then
        assertEquals(expectedPriority, actual, "getOrdinal() should return the priority supplied by the factory");
        verify(factoryMock, times(1)).getPriority();
    }

    @Test
    void getOrdinal_returnsDefaultWhenFactoryPriorityAbsent() {
        // given
        when(factoryMock.getPriority()).thenReturn(OptionalInt.empty());
        // when
        int actual = configurableConfigSource.getOrdinal();
        // then
        assertEquals(ConfigurableConfigSource.DEFAULT_ORDINAL, actual, "getOrdinal() should fall back to DEFAULT_ORDINAL when factory priority is empty");
        verify(factoryMock, times(1)).getPriority();
    }

    @Test
    void getOrdinal_throwsNullPointerExceptionWhenFactoryReturnsNull() {
        // given: factory returns null (contract breach)
        when(factoryMock.getPriority()).thenReturn(null);
        // when / then
        assertThrows(NullPointerException.class, () -> configurableConfigSource.getOrdinal(), "A null return from factory.getPriority() should cause NPE");
        verify(factoryMock, times(1)).getPriority();
    }

    @Test
    void getOrdinal_throwsNullPointerExceptionWhenFactoryIsNull() {
        // given: a ConfigurableConfigSource created with a null factory
        ConfigurableConfigSource sourceWithNullFactory = new ConfigurableConfigSource(null);
        // when / then
        assertThrows(NullPointerException.class, sourceWithNullFactory::getOrdinal, "Calling getOrdinal() on a source with a null factory must throw NPE");
    }

    @Test
    void getOrdinal_propagatesRuntimeExceptionFromFactory() {
        // given: factory throws a RuntimeException when getPriority() is invoked
        RuntimeException failure = new RuntimeException("factory failure");
        when(factoryMock.getPriority()).thenThrow(failure);
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> configurableConfigSource.getOrdinal(), "RuntimeException from factory.getPriority() must be propagated");
        assertSame(failure, thrown, "The thrown exception should be the exact one from the factory");
        verify(factoryMock, times(1)).getPriority();
    }
}
