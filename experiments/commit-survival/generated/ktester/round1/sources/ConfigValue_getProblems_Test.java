package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getProblems_Test {

    /**
     * When a {@link ConfigValue} has problems, {@code getProblems()} must return
     * an unmodifiable list containing exactly those problems.
     */
    @Test
    void getProblems_returnsUnmodifiableListWhenProblemsExist() {
        // Arrange – create two mock Problem instances
        ConfigValidationException.Problem problem1 = mock(ConfigValidationException.Problem.class);
        ConfigValidationException.Problem problem2 = mock(ConfigValidationException.Problem.class);
        List<ConfigValidationException.Problem> problemList = new ArrayList<>();
        problemList.add(problem1);
        problemList.add(problem2);
        // Build a ConfigValue that holds the problem list
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").withProblems(problemList).build();
        // Act
        List<ConfigValidationException.Problem> returned = ((io.smallrye.config.ConfigValue) configValue).getProblems();
        // Assert – same size and same elements (order must be preserved)
        assertEquals(2, returned.size(), "Returned list should contain the two problems");
        assertSame(problem1, returned.get(0), "First problem should be the same instance");
        assertSame(problem2, returned.get(1), "Second problem should be the same instance");
        // The returned list must be unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> returned.add(mock(ConfigValidationException.Problem.class)), "The list returned by getProblems() must be unmodifiable");
        assertThrows(UnsupportedOperationException.class, () -> returned.remove(0), "The list returned by getProblems() must be unmodifiable");
    }

    /**
     * When a {@link ConfigValue} has no problems, {@code getProblems()} must return
     * {@link Collections#emptyList()} (an immutable empty list).
     */
    @Test
    void getProblems_returnsEmptyListWhenNoProblems() {
        // Arrange – build a ConfigValue without calling withProblems()
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").build();
        // Act
        List<ConfigValidationException.Problem> returned = ((io.smallrye.config.ConfigValue) configValue).getProblems();
        // Assert – the list is empty and is the canonical empty list instance
        assertTrue(returned.isEmpty(), "Returned list should be empty when no problems are present");
        assertSame(Collections.emptyList(), returned, "Returned list should be the shared empty list instance");
    }

    @Test
    void getProblems_emptyListIsImmutable() {
        // Arrange – ConfigValue with no problems (canonical empty list)
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").build();
        // Act
        List<ConfigValidationException.Problem> returned = configValue.getProblems();
        // Assert – modifying the empty list must throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> returned.add(mock(ConfigValidationException.Problem.class)), "Modifying the empty list must throw UnsupportedOperationException");
    }

    @Test
    void getProblems_multipleCallsReturnSameEmptyInstance() {
        // Arrange
        ConfigValue configValue = ConfigValue.builder().withName("test.prop").build();
        // Act
        List<ConfigValidationException.Problem> firstCall = configValue.getProblems();
        List<ConfigValidationException.Problem> secondCall = configValue.getProblems();
        // Assert – both references are identical
        assertSame(firstCall, secondCall, "Subsequent calls should return the same empty list instance");
    }

    @Test
    void getProblems_returnsUnmodifiableEmptyListWhenHasProblemsTrueButListEmpty() {
        // Arrange – build with an explicit empty list
        ConfigValue real = ConfigValue.builder().withName("test.prop").withProblems(Collections.emptyList()).build();
        // Spy to force hasProblems() to return true
        ConfigValue spy = spy(real);
        doReturn(true).when(spy).hasProblems();
        // Act
        List<ConfigValidationException.Problem> returned = spy.getProblems();
        // Assert – list is empty but NOT the shared emptyList instance
        assertTrue(returned.isEmpty(), "Returned list should be empty");
        assertNotSame(Collections.emptyList(), returned, "Returned list should be a distinct unmodifiable wrapper, not the shared emptyList");
        // The wrapper must still be unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> returned.add(mock(ConfigValidationException.Problem.class)), "Modifying the unmodifiable wrapper must throw UnsupportedOperationException");
    }

    @Test
    void getProblems_throwsNPEWhenInternalListIsNullAndHasProblemsTrue() throws Exception {
        // Arrange – create a normal ConfigValue
        ConfigValue real = ConfigValue.builder().withName("test.prop").build();
        // Spy and inject a null 'problems' field via reflection
        ConfigValue spy = spy(real);
        Field problemsField = ConfigValue.class.getDeclaredField("problems");
        problemsField.setAccessible(true);
        // force internal list to null
        problemsField.set(spy, null);
        // Force hasProblems() to return true
        doReturn(true).when(spy).hasProblems();
        // Act & Assert – NPE is expected because unmodifiableList(null) is called
        assertThrows(NullPointerException.class, spy::getProblems, "Calling getProblems() with a null internal list and hasProblems()==true must throw NullPointerException");
    }
}
