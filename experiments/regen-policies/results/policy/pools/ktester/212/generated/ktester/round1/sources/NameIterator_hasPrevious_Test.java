package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NameIterator_hasPrevious_Test {

    /**
     * Instance used by the majority of tests – a simple two‑segment name.
     */
    private NameIterator iterator;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh iterator for each test to avoid state leakage.
        iterator = new NameIterator("foo.bar");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the GC and makes the intent explicit.
        iterator = null;
    }

    /**
     * Supplies the false‑scenario arguments.
     */
    static Stream<Arguments> falseScenarios() {
        return Stream.of(// 1. New iterator, no movement.
        Arguments.of("a.b.c", (Consumer<NameIterator>) it -> {
        }, /* no action */
        "New iterator at start must have no previous segment"), // 2. Explicit goToStart() on a single‑segment name.
        Arguments.of("single", (Consumer<NameIterator>) NameIterator::goToStart, "goToStart() should keep position at -1, thus hasPrevious() is false"), // 3. Calling previous() while already at start.
        Arguments.of("x.y", (Consumer<NameIterator>) NameIterator::previous, "previous() at start leaves pos = -1, so hasPrevious() stays false"));
    }

    /**
     * Supplies the true‑scenario arguments.
     */
    static Stream<Arguments> trueScenarios() {
        return Stream.of(// 1. Call next() once on a three‑segment name.
        Arguments.of("a.b.c", (Consumer<NameIterator>) NameIterator::next, "After one next() call, iterator is past start → hasPrevious() true"), // 2. Call next() once on a single‑segment name.
        Arguments.of("single", (Consumer<NameIterator>) NameIterator::next, "Even a single‑segment iterator reports true after moving forward"), // 3. Call next() twice on a three‑segment name.
        Arguments.of("x.y.z", (Consumer<NameIterator>) it -> {
            it.next();
            it.next();
        }, "After two next() calls, iterator is not at start → hasPrevious() true"), // 4. Jump directly to the end.
        Arguments.of("a.b", (Consumer<NameIterator>) NameIterator::goToEnd, "goToEnd() positions iterator after last segment → hasPrevious() true"));
    }

    @Test
    void hasPrevious_atStart_isFalse() {
        // By construction the iterator is positioned *before* the first segment.
        assertFalse(iterator.hasPrevious(), "hasPrevious() should be false when the iterator is at the start (pos == -1)");
    }

    @Test
    void hasPrevious_afterNext_isTrue() {
        // Move forward once – now we are after the first delimiter.
        iterator.next();
        assertTrue(iterator.hasPrevious(), "hasPrevious() should be true after moving forward at least once");
    }

    @Test
    void hasPrevious_afterPrevious_returnsToFalse() {
        // Advance, then step back – we should be back at the start.
        // pos points to the '.' after "foo"
        iterator.next();
        // back to start (pos == -1)
        iterator.previous();
        assertFalse(iterator.hasPrevious(), "hasPrevious() should be false after returning to the start position");
    }

    @Test
    void hasPrevious_whenStartedAtEnd_isTrue() {
        // Constructor overload that positions the iterator at the end of the name.
        NameIterator endIterator = new NameIterator("foo.bar", true);
        assertTrue(endIterator.hasPrevious(), "hasPrevious() should be true when the iterator is created at the end of the name");
    }

    @Test
    void hasPrevious_onSingleSegmentName_isFalseAtStartAndTrueAtEnd() {
        NameIterator single = new NameIterator("single");
        // start position
        assertFalse(single.hasPrevious(), "Single‑segment iterator should report false at the start");
        // move to end explicitly
        single.goToEnd();
        assertTrue(single.hasPrevious(), "Single‑segment iterator should report true after moving to the end");
    }

    @Test
    void hasPrevious_afterGoToStart_isFalse() {
        // start at end
        NameIterator it = new NameIterator("foo.bar", true);
        assertTrue(it.hasPrevious(), "Pre‑condition: iterator at end must have previous");
        // should reset to -1
        it.goToStart();
        assertFalse(it.hasPrevious(), "hasPrevious() must be false after goToStart() resets the position");
    }

    @Test
    void hasPrevious_afterGoToEnd_isTrue() {
        // Start at the beginning, then jump to the end.
        iterator.goToEnd();
        assertTrue(iterator.hasPrevious(), "hasPrevious() should be true after goToEnd() moves the iterator past the last segment");
    }

    @Test
    void hasPrevious_withEmptyName_isFalse() {
        NameIterator empty = new NameIterator("");
        assertFalse(empty.hasPrevious(), "An iterator over an empty name should never have a previous segment");
    }

    /**
     * False‑scenario tests – the iterator should report {@code false}
     * for {@link NameIterator#hasPrevious()}.
     */
    @ParameterizedTest(name = "[{index}] name={0} – {2}")
    @MethodSource("falseScenarios")
    void hasPrevious_falseScenarios(String name, Consumer<NameIterator> setup, String description) {
        NameIterator it = new NameIterator(name);
        // Apply the scenario‑specific state manipulation.
        setup.accept(it);
        assertFalse(it.hasPrevious(), description);
    }

    /**
     * True‑scenario tests – the iterator should report {@code true}
     * for {@link NameIterator#hasPrevious()}.
     */
    @ParameterizedTest(name = "[{index}] name={0} – {2}")
    @MethodSource("trueScenarios")
    void hasPrevious_trueScenarios(String name, Consumer<NameIterator> setup, String description) {
        NameIterator it = new NameIterator(name);
        // Apply the scenario‑specific state manipulation.
        setup.accept(it);
        assertTrue(it.hasPrevious(), description);
    }
}