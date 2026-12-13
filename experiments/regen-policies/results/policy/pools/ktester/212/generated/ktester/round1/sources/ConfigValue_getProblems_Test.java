package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import static io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.config.ConfigValidationException.Problem;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getProblems_Test {

    /**
     * A mock problem used for the "has problems" scenario.
     */
    private Problem mockProblem;

    /**
     * A list containing the mock problem – reused in several tests.
     */
    private List<Problem> problemList;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test to avoid cross‑test interference.
        mockProblem = mock(Problem.class);
        problemList = new ArrayList<>();
        problemList.add(mockProblem);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test tidy.
        mockProblem = null;
        problemList = null;
    }

    /**
     * Supplies non‑empty problem lists for the parameterised test above.
     */
    static Stream<Arguments> nonEmptyProblemsProvider() {
        return Stream.of(Arguments.of(Arrays.asList(new Problem("p1"), new Problem("p2"))), Arguments.of(Collections.singletonList(new Problem("only"))));
    }

    /**
     * When a {@link ConfigValue} is built without any problems, {@code getProblems()}
     * must return the immutable empty list supplied by {@link Collections#emptyList()}.
     */
    @Test
    void getProblemsReturnsEmptyListWhenNoProblems() {
        ConfigValue configValue = ConfigValue.builder().withName("some.prop").build();
        List<Problem> problems = configValue.getProblems();
        // The list should be the canonical empty list.
        assertSame(Collections.emptyList(), problems, "Expected the canonical empty list");
        // The list must be immutable – attempting to add should throw.
        assertThrows(UnsupportedOperationException.class, () -> problems.add(mockProblem));
    }

    /**
     * When a {@link ConfigValue} contains problems, {@code getProblems()} must return an
     * unmodifiable view of the underlying list. The returned list should contain the same
     * elements in the same order, but attempts to modify it must fail.
     */
    @Test
    void getProblemsReturnsUnmodifiableListWhenProblemsPresent() {
        // Use the list prepared in @BeforeEach
        List<Problem> suppliedProblems = problemList;
        ConfigValue configValue = ConfigValue.builder().withName("some.prop").withProblems(suppliedProblems).build();
        List<Problem> returned = configValue.getProblems();
        // The returned list must have the same size and preserve order.
        assertEquals(suppliedProblems.size(), returned.size(), "Returned list size should match the supplied list size");
        for (int i = 0; i < suppliedProblems.size(); i++) {
            assertSame(suppliedProblems.get(i), returned.get(i), "Element at index " + i + " should be the same instance as supplied");
        }
        // The returned list must be unmodifiable.
        assertThrows(UnsupportedOperationException.class, () -> returned.add(mock(Problem.class)), "Modifying the returned list should throw UnsupportedOperationException");
        // Ensure we are not returning the original mutable list (i.e. we have a view).
        assertNotSame(suppliedProblems, returned, "Returned list should not be the same reference as the supplied mutable list");
    }

    /**
     * A ConfigValue built with an explicit empty problems list should still return the
     * immutable empty list (not the mutable list we passed in).
     */
    @Test
    void getProblemsWithExplicitEmptyListReturnsCanonicalEmpty() {
        ConfigValue configValue = ConfigValue.builder().withName("some.prop").withProblems(Collections.emptyList()).build();
        List<Problem> problems = configValue.getProblems();
        // Even though we passed an empty mutable list, the implementation should return the canonical empty list.
        assertSame(Collections.emptyList(), problems, "Expected the canonical empty list even when an empty list is supplied");
    }

    /**
     * When the internal {@code problems} field is {@code null} (i.e. the builder never called
     * {@code withProblems}), {@code getProblems()} must also fall back to the shared immutable empty list.
     */
    @Test
    void getProblemsWhenInternalListIsNullReturnsCanonicalEmpty() {
        ConfigValue configValue = ConfigValue.builder().withName("some.prop").build();
        List<Problem> problems = configValue.getProblems();
        assertSame(Collections.emptyList(), problems, "Expected the canonical empty list when no problems were set");
        assertThrows(UnsupportedOperationException.class, () -> problems.add(mockProblem));
    }
}