package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Supplier;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class ConfigValue_hasProblems_Test {

    @Mock
    ConfigValidationException.Problem // a dummy problem instance
    mockProblem;

    /**
     * Helper list implementation that throws a supplied exception from {@code isEmpty()}.
     */
    private static class ThrowingList<E> extends AbstractList<E> {

        private final Supplier<? extends RuntimeException> exceptionSupplier;

        ThrowingList(Supplier<? extends RuntimeException> exceptionSupplier) {
            this.exceptionSupplier = exceptionSupplier;
        }

        @Override
        public E get(int index) {
            throw new UnsupportedOperationException("get not supported");
        }

        @Override
        public int size() {
            // size is irrelevant – isEmpty() will be called first
            return 1;
        }

        @Override
        public boolean isEmpty() {
            throw exceptionSupplier.get();
        }
    }

    @Test
    void hasProblems_returnsFalseWhenProblemsIsNull() {
        // Build a ConfigValue without calling withProblems()
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").build();
        assertFalse(configValue.hasProblems(), "hasProblems() should return false when the internal problems list is null");
    }

    @Test
    void hasProblems_returnsFalseWhenProblemsIsEmpty() {
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(Collections.emptyList()).build();
        assertFalse(configValue.hasProblems(), "hasProblems() should return false when the problems list is empty");
    }

    @Test
    void hasProblems_returnsTrueWhenProblemsIsNonEmpty() {
        List<ConfigValidationException.Problem> problemList = Collections.singletonList(mockProblem);
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(problemList).build();
        assertTrue(configValue.hasProblems(), "hasProblems() should return true when the problems list contains at least one element");
    }

    @Test
    void hasProblems_returnsTrueWhenListContainsNullElement() {
        // List with a single null entry – still non‑empty
        List<ConfigValidationException.Problem> listWithNull = Arrays.asList((ConfigValidationException.Problem) null);
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(listWithNull).build();
        assertTrue(configValue.hasProblems(), "hasProblems() should return true when the list contains a null element (list is not empty)");
    }

    @Test
    void hasProblems_returnsTrueWhenMultipleProblemsPresent() {
        ConfigValidationException.Problem p1 = new ConfigValidationException.Problem("key1");
        ConfigValidationException.Problem p2 = new ConfigValidationException.Problem("key2");
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(Arrays.asList(p1, p2)).build();
        assertTrue(configValue.hasProblems(), "hasProblems() should return true when multiple Problem instances are present");
    }

    @Test
    void hasProblems_returnsTrueWhenProblemsListIsUnmodifiable() {
        ConfigValidationException.Problem p = new ConfigValidationException.Problem("key");
        List<ConfigValidationException.Problem> unmodifiable = Collections.unmodifiableList(Arrays.asList(p));
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(unmodifiable).build();
        assertTrue(configValue.hasProblems(), "hasProblems() should return true when the problems list is unmodifiable but non‑empty");
    }

    @Test
    void hasProblems_returnsFalseAfterNoProblems() {
        // Builder#noProblems() clears any problems (internally sets the list to null)
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(// start with a problem
        Arrays.asList(mockProblem)).// clear it
        noProblems().build();
        assertFalse(configValue.hasProblems(), "hasProblems() should return false after calling noProblems()");
    }

    @Test
    void hasProblems_propagatesIllegalStateExceptionFromList() {
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(new ThrowingList<>(IllegalStateException::new)).build();
        IllegalStateException ex = assertThrows(IllegalStateException.class, configValue::hasProblems, "hasProblems() should propagate IllegalStateException thrown by the underlying list");
        assertNotNull(ex);
    }

    @Test
    void hasProblems_propagatesNullPointerExceptionFromList() {
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(new ThrowingList<>(NullPointerException::new)).build();
        NullPointerException ex = assertThrows(NullPointerException.class, configValue::hasProblems, "hasProblems() should propagate NullPointerException thrown by the underlying list");
        assertNotNull(ex);
    }

    @Test
    void hasProblems_propagatesUnsupportedOperationExceptionFromList() {
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(new ThrowingList<>(UnsupportedOperationException::new)).build();
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, configValue::hasProblems, "hasProblems() should propagate UnsupportedOperationException thrown by the underlying list");
        assertNotNull(ex);
    }
}
