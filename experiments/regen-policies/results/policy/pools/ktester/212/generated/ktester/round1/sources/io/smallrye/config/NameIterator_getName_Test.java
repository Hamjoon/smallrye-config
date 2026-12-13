package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for {@link NameIterator#getName()}.
 *
 * The tests verify that the {@code getName()} method returns the exact
 * string that was supplied to the constructor, regardless of which
 * constructor overload is used.
 */
@ExtendWith(MockitoExtension.class)
class NameIterator_getName_Test{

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
    void getName_simpleString() {
        NameIterator iterator = new NameIterator("foo.bar");
        assertEquals("foo.bar", iterator.getName(),
                "getName() should return the original name supplied to the constructor");
    }

    @Test
    void getName_emptyString() {
        NameIterator iterator = new NameIterator("");
        assertEquals("", iterator.getName(),
                "getName() should correctly handle an empty name");
    }

    @Test
    void getName_startAtEndFlag() {
        // The boolean flag only influences the initial cursor position,
        // it must not affect the stored name.
        NameIterator iterator = new NameIterator("one.two.three", true);
        assertEquals("one.two.three", iterator.getName(),
                "getName() must ignore the startAtEnd flag and return the original name");
    }

    @Test
    void getName_explicitPosition_negativeOne() {
        // Position -1 means the iterator starts before the first segment.
        NameIterator iterator = new NameIterator("alpha.beta.gamma", -1);
        assertEquals("alpha.beta.gamma", iterator.getName(),
                "getName() should return the original name when position is -1");
    }

    @Test
    void getName_explicitPosition_atDelimiter() {
        // Position 5 points to the '.' between "alpha" and "beta".
        NameIterator iterator = new NameIterator("alpha.beta.gamma", 5);
        assertEquals("alpha.beta.gamma", iterator.getName(),
                "getName() should return the original name when positioned at a delimiter");
    }

    @Test
    void getName_multipleInstancesIndependence() {
        NameIterator first = new NameIterator("first.second");
        NameIterator second = new NameIterator("second.third");
        assertAll(
                () -> assertEquals("first.second", first.getName()),
                () -> assertEquals("second.third", second.getName())
        );
    }
}