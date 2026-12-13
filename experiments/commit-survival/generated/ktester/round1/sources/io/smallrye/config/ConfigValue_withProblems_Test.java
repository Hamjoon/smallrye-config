package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.jupiter.api.extension.ExtendWith;
// import java.util.concurrent.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class ConfigValue_withProblems_Test {

    /**
     * A {@link List} implementation that throws the supplied {@link RuntimeException}
     * when its iterator is used. This is used to verify exception propagation.
     */
    private static class ThrowingList<E> implements List<E> {

        private final RuntimeException toThrow;

        ThrowingList(RuntimeException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    throw toThrow;
                }

                @Override
                public E next() {
                    throw toThrow;
                }

                @Override
                public void remove() {
                    throw new UnsupportedOperationException();
                }
            };
        }

        // The remaining methods delegate to an empty list – they are never used
        // by the builder except for size()/isEmpty() which are safe.
        private final List<E> delegate = Collections.emptyList();

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return delegate.contains(o);
        }

        @Override
        public Object[] toArray() {
            return delegate.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return delegate.toArray(a);
        }

        @Override
        public boolean add(E e) {
            return delegate.add(e);
        }

        @Override
        public boolean remove(Object o) {
            return delegate.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return delegate.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return delegate.addAll(c);
        }

        @Override
        public boolean addAll(int index, Collection<? extends E> c) {
            return delegate.addAll(index, c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return delegate.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return delegate.retainAll(c);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public E get(int index) {
            return delegate.get(index);
        }

        @Override
        public E set(int index, E element) {
            return delegate.set(index, element);
        }

        @Override
        public void add(int index, E element) {
            delegate.add(index, element);
        }

        @Override
        public E remove(int index) {
            return delegate.remove(index);
        }

        @Override
        public int indexOf(Object o) {
            return delegate.indexOf(o);
        }

        @Override
        public int lastIndexOf(Object o) {
            return delegate.lastIndexOf(o);
        }

        @Override
        public ListIterator<E> listIterator() {
            return delegate.listIterator();
        }

        @Override
        public ListIterator<E> listIterator(int index) {
            return delegate.listIterator(index);
        }

        @Override
        public List<E> subList(int fromIndex, int toIndex) {
            return delegate.subList(fromIndex, toIndex);
        }
    }

    /**
     * Simple factory for a {@link Problem} with only a message.
     */
    private static Problem problem(String message) {
        // The Problem class only has a single‑argument constructor (message)
        return new ConfigValidationException.Problem(message);
    }

    /**
     * Supplies different RuntimeExceptions wrapped in a ThrowingList.
     */
    private static Stream<Arguments> exceptionThrowingLists() {
        return Stream.of(Arguments.of(new NullPointerException("iteration NPE")), Arguments.of(new IllegalArgumentException("iteration IAE")), Arguments.of(new ConcurrentModificationException("iteration CME")));
    }

    @Test
    void withProblemsAddsProblemsAndNullsValue() {
        // given – a ConfigValue with a non‑null value and no problems
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("original").build();
        // a couple of dummy Problem instances
        ConfigValidationException.Problem p1 = new ConfigValidationException.Problem("p1");
        ConfigValidationException.Problem p2 = new ConfigValidationException.Problem("p2");
        List<ConfigValidationException.Problem> problems = new ArrayList<>();
        problems.add(p1);
        problems.add(p2);
        // when – we create a new ConfigValue that carries those problems
        ConfigValue withProblems = original.withProblems(problems);
        // then – the new instance contains the problems
        assertNotSame(original, withProblems, "withProblems should return a new instance");
        assertEquals(original.getName(), withProblems.getName(), "Name must be preserved");
        assertNull(withProblems.getValue(), "Value must be cleared when problems are present");
        assertEquals(problems, withProblems.getProblems(), "Problems list must be attached");
        // and – the original instance stays untouched
        assertEquals("original", original.getValue(), "Original value must stay unchanged");
        assertTrue(original.getProblems().isEmpty(), "Original must have no problems");
    }

    @Test
    void withProblemsNullOrEmptyDoesNotChangeValue() {
        // given – a ConfigValue with a value
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("keep-me").build();
        // when – null is supplied
        ConfigValue resultNull = original.withProblems(null);
        // and – an empty list is supplied
        ConfigValue resultEmpty = original.withProblems(Collections.emptyList());
        // then – both results are equal to the original (value is kept, no problems)
        assertEquals(original.getName(), resultNull.getName());
        assertEquals("keep-me", resultNull.getValue());
        assertTrue(resultNull.getProblems().isEmpty());
        assertEquals(original.getName(), resultEmpty.getName());
        assertEquals("keep-me", resultEmpty.getValue());
        assertTrue(resultEmpty.getProblems().isEmpty());
        // also verify that the original instance itself is unchanged
        assertEquals("keep-me", original.getValue());
        assertTrue(original.getProblems().isEmpty());
    }

    @Test
    void withProblemsIsIdempotentWhenCalledMultipleTimes() {
        // given – a ConfigValue without problems
        ConfigValue base = ConfigValue.builder().withName("my.prop").withValue("base").build();
        ConfigValidationException.Problem p = new ConfigValidationException.Problem("p");
        List<ConfigValidationException.Problem> list = Collections.singletonList(p);
        // when – we call withProblems twice
        ConfigValue first = base.withProblems(list);
        ConfigValue second = first.withProblems(list);
        // then – the second call adds the same problem again (builder addsAll)
        // The contract of ConfigValue does not deduplicate, so we expect two entries.
        assertEquals(2, second.getProblems().size(), "Calling withProblems twice should accumulate problems");
        assertNull(second.getValue(), "Value must stay null once problems exist");
    }

    @Test
    void withProblemsAddsSingleProblemAndClearsValue() {
        ConfigValue original = ConfigValue.builder().withName("single.problem").withValue("original").build();
        Problem p = problem("invalid format");
        ConfigValue result = original.withProblems(Collections.singletonList(p));
        assertNotSame(original, result, "A new ConfigValue instance must be returned");
        assertEquals("single.problem", result.getName());
        assertTrue(result.hasProblems(), "hasProblems() must be true");
        assertEquals(1, result.getProblems().size(), "Exactly one problem should be attached");
        assertEquals(p, result.getProblems().get(0), "The stored problem must equal the supplied one");
        assertNull(result.getValue(), "Value must be cleared when problems are present");
        // original stays untouched
        assertEquals("original", original.getValue());
        assertFalse(original.hasProblems());
    }

    @Test
    void withProblemsAddsMultipleProblemsAndClearsValue() {
        ConfigValue original = ConfigValue.builder().withName("multiple.problems").withValue("original").build();
        Problem p1 = problem("missing");
        Problem p2 = problem("type mismatch");
        List<Problem> list = Arrays.asList(p1, p2);
        ConfigValue result = original.withProblems(list);
        assertNotSame(original, result);
        assertEquals("multiple.problems", result.getName());
        assertTrue(result.hasProblems());
        assertEquals(2, result.getProblems().size());
        assertEquals(p1, result.getProblems().get(0));
        assertEquals(p2, result.getProblems().get(1));
        assertNull(result.getValue());
        // original unchanged
        assertEquals("original", original.getValue());
        assertFalse(original.hasProblems());
    }

    @Test
    void withProblemsListContainingNullElement() {
        ConfigValue original = ConfigValue.builder().withName("null.element").withValue("original").build();
        List<Problem> listWithNull = Collections.singletonList(null);
        ConfigValue result = original.withProblems(listWithNull);
        assertNotSame(original, result);
        assertTrue(result.hasProblems());
        assertEquals(1, result.getProblems().size());
        assertNull(result.getProblems().get(0), "The stored element should be null");
        assertNull(result.getValue());
    }

    @Test
    void withProblemsChainsOnAlreadyProblemLadenConfigValue() {
        // Build a ConfigValue that already contains one problem
        Problem first = problem("first");
        ConfigValue base = ConfigValue.builder().withName("chained").withValue("original").addProblem(// builder adds the problem, value will be cleared because problems exist
        first).build();
        assertTrue(base.hasProblems());
        assertEquals(1, base.getProblems().size());
        assertNull(base.getValue());
        // Add another problem via withProblems()
        Problem second = problem("second");
        ConfigValue chained = base.withProblems(Collections.singletonList(second));
        // The new instance must contain both problems (builder addsAll)
        assertNotSame(base, chained);
        assertTrue(chained.hasProblems());
        assertEquals(2, chained.getProblems().size());
        assertEquals(first, chained.getProblems().get(0));
        assertEquals(second, chained.getProblems().get(1));
        assertNull(chained.getValue());
        // Original stays the same
        assertEquals(1, base.getProblems().size());
        assertNull(base.getValue());
    }

    @ParameterizedTest(name = "{index} ⇒ throws {0}")
    @MethodSource("exceptionThrowingLists")
    void withProblemsPropagatesExceptionFromProblemList(RuntimeException expected) {
        ConfigValue original = ConfigValue.builder().withName("exception.test").withValue("original").build();
        List<Problem> throwingList = new ThrowingList<>(expected);
        RuntimeException thrown = assertThrows(expected.getClass(), () -> original.withProblems(throwingList), "The exception from the supplied list must propagate");
        assertEquals(expected.getMessage(), thrown.getMessage(), "Exception message should be preserved");
    }

    @Test
    void withProblemsDoesNotMutateOriginalInstance() {
        ConfigValue original = ConfigValue.builder().withName("immutable").withValue("stay").build();
        Problem p = problem("error");
        ConfigValue result = original.withProblems(Collections.singletonList(p));
        // original must stay exactly the same
        assertEquals("immutable", original.getName());
        assertEquals("stay", original.getValue());
        assertTrue(original.getProblems().isEmpty());
        assertFalse(original.hasProblems());
        // result reflects the new problem
        assertTrue(result.hasProblems());
        assertEquals(1, result.getProblems().size());
        assertNull(result.getValue());
    }
}