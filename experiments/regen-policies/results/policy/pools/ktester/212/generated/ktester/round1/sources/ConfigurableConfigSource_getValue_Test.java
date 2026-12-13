package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigurableConfigSource_getValue_Test {

    /**
     * Mocked dependency required by the {@link ConfigurableConfigSource} constructor.
     */
    @Mock
    ConfigSourceFactory factory;

    /**
     * Instance under test.
     */
    ConfigurableConfigSource configSource;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor only stores the factory; no further initialisation is required.
        configSource = new ConfigurableConfigSource(factory);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interference between tests.
        reset(factory);
    }

    /**
     * Provides a stream of {@code propertyName} values taken from the supplied JSON test cases.
     */
    private static Stream<String> propertyNameProvider() {
        return Stream.of(// case: null
        null, // regular property
        "app.timeout", // empty string
        "", // whitespace only
        "   ", // multiple dot separators
        "app.timeout.ms", // hyphens
        "app-timeout", // numeric only
        "12345", // Unicode characters
        "特殊字符", // >100 chars
        "aVeryLongPropertyName_abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789_!@#$%^&*()_+");
    }

    @Test
    void getValue_shouldReturnNull_forArbitraryPropertyName() {
        // given
        String propertyName = "some.property";
        // when
        String result = configSource.getValue(propertyName);
        // then
        assertNull(result, "The getValue method is expected to return null for any property name.");
        // verify that the factory is not interacted with – the current implementation does not use it.
        verifyNoInteractions(factory);
    }

    @Test
    void getValue_shouldReturnNull_forEmptyPropertyName() {
        // given
        String propertyName = "";
        // when
        String result = configSource.getValue(propertyName);
        // then
        assertNull(result, "An empty property name should also yield null.");
        verifyNoInteractions(factory);
    }

    @Test
    void getValue_shouldReturnNull_whenPropertyNameIsNull() {
        // given
        String propertyName = null;
        // when
        String result = configSource.getValue(propertyName);
        // then
        assertNull(result, "A null property name should result in null (no NPE is thrown).");
        verifyNoInteractions(factory);
    }

    @ParameterizedTest(name = "getValue should return null for propertyName=''{0}''")
    @MethodSource("propertyNameProvider")
    void getValue_shouldReturnNull_forVariousPropertyNames(String propertyName) {
        // when
        String result = configSource.getValue(propertyName);
        // then
        assertNull(result, () -> "Expected null for propertyName='" + propertyName + "' but got: " + result);
        // The method must not touch the factory – verify no interactions.
        verifyNoInteractions(factory);
    }
}
