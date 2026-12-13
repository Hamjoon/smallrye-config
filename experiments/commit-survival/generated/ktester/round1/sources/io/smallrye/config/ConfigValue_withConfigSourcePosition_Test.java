package io.smallrye.config;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

class ConfigValue_withConfigSourcePosition_Test{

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
    void withConfigSourcePosition_shouldReplacePositionAndPreserveOtherFields() {
        // given – a ConfigValue built with a known set of attributes
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withProfile("dev")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(123)
                .withConfigSourcePosition(5)
                .withLineNumber(42)
                .withExtendedExpressionHandler("handler")
                .build();

        // when – we request a new ConfigValue with a different source position
        ConfigValue mutated = original.withConfigSourcePosition(10);

        // then – the new instance reflects the new position
        assertEquals(10, mutated.getConfigSourcePosition(),
                "The configSourcePosition should be updated to the supplied value");

        // and – all other properties stay identical
        assertEquals(original.getName(), mutated.getName());
        assertEquals(original.getValue(), mutated.getValue());
        assertEquals(original.getRawValue(), mutated.getRawValue());
        assertEquals(original.getProfile(), mutated.getProfile());
        assertEquals(original.getConfigSourceName(), mutated.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), mutated.getConfigSourceOrdinal());
        assertEquals(original.getLineNumber(), mutated.getLineNumber());
        assertEquals(original.getExtendedExpressionHandler(), mutated.getExtendedExpressionHandler());
        assertEquals(original.getProblems(), mutated.getProblems());
    }

    @Test
    void withConfigSourcePosition_shouldNotMutateOriginalInstance() {
        // given – an original ConfigValue
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withConfigSourcePosition(7)
                .build();

        // when – we create a new instance with a different position
        ConfigValue mutated = original.withConfigSourcePosition(99);

        // then – the original instance keeps its original position
        assertEquals(7, original.getConfigSourcePosition(),
                "Original ConfigValue must remain unchanged");

        // and – the mutated instance has the new position
        assertEquals(99, mutated.getConfigSourcePosition());
    }
}