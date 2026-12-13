package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getExtendedExpressionHandler_Test{

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources required for these tests
    }

    @BeforeEach
    void setupBeforeEach() {
        // No per‑test initialization required
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required
    }

    @Test
    void extendedExpressionHandler_isNullWhenNotSet() {
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .build();

        assertNull(configValue.getExtendedExpressionHandler(),
                "Extended expression handler should be null when it has not been set via the builder");
    }

    @Test
    void extendedExpressionHandler_isReturnedWhenSetViaBuilder() {
        String handler = "my.custom.Handler";
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withExtendedExpressionHandler(handler)
                .build();

        assertEquals(handler, configValue.getExtendedExpressionHandler(),
                "The handler returned by getExtendedExpressionHandler() must match the value supplied to the builder");
    }

    @Test
    void extendedExpressionHandler_isPreservedWhenCloned() {
        String handler = "clone.Handler";
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withExtendedExpressionHandler(handler)
                .build();

        ConfigValue cloned = ((ConfigValue) original).from().build();

        assertEquals(handler, cloned.getExtendedExpressionHandler(),
                "Cloned ConfigValue must retain the original extended expression handler");
        assertEquals(original, cloned,
                "Cloned ConfigValue should be equal to the original (handler participates in equality)");
    }

    @Test
    void withExtendedExpressionHandler_returnsNewInstanceWithGivenHandler() {
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .build();

        String newHandler = "new.Handler";
        ConfigValue mutated = original.withExtendedExpressionHandler(newHandler);

        // Original must stay unchanged
        assertNull(original.getExtendedExpressionHandler(),
                "Original ConfigValue must not be modified by withExtendedExpressionHandler()");

        // New instance must contain the handler
        assertEquals(newHandler, mutated.getExtendedExpressionHandler(),
                "Returned ConfigValue must contain the handler supplied to withExtendedExpressionHandler()");
    }
}