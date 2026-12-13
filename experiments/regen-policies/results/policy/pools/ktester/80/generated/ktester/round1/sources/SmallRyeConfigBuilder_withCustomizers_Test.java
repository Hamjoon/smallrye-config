package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withCustomizers_Test{

    private SmallRyeConfigBuilder builder;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for these tests
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance
        builder = new SmallRyeConfigBuilder();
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
    void withCustomizers_returnsSameBuilderInstance(@Mock SmallRyeConfigBuilderCustomizer customizer) {
        SmallRyeConfigBuilder result = builder.withCustomizers(customizer);
        assertSame(builder, result, "withCustomizers should return the same builder instance");
        // The customizer is not invoked by the builder at this point
        verifyNoInteractions(customizer);
    }

    @Test
    void withCustomizers_addsMultipleCustomizers(@Mock SmallRyeConfigBuilderCustomizer c1,
                                                @Mock SmallRyeConfigBuilderCustomizer c2,
                                                @Mock SmallRyeConfigBuilderCustomizer c3) {
        // Add three customizers in a single call
        SmallRyeConfigBuilder result = builder.withCustomizers(c1, c2, c3);
        assertSame(builder, result, "withCustomizers should return the same builder instance when adding several customizers");
        // Ensure none of the customizers have been used yet
        verifyNoInteractions(c1, c2, c3);
    }

    @Test
    void withCustomizers_canBeCalledMultipleTimes(@Mock SmallRyeConfigBuilderCustomizer first,
                                                 @Mock SmallRyeConfigBuilderCustomizer second) {
        // First call
        SmallRyeConfigBuilder afterFirst = builder.withCustomizers(first);
        assertSame(builder, afterFirst, "First call should return the original builder");

        // Second call
        SmallRyeConfigBuilder afterSecond = builder.withCustomizers(second);
        assertSame(builder, afterSecond, "Second call should also return the original builder");

        // Verify that neither customizer has been interacted with yet
        verifyNoInteractions(first, second);
    }

    @Test
    void withCustomizers_nullArray_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> builder.withCustomizers((SmallRyeConfigBuilderCustomizer[]) null),
                "Passing a null array should result in NullPointerException");
    }
}