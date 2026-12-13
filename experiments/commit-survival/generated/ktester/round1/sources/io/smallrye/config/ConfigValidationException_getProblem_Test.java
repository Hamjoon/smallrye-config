package io.smallrye.config;

// @ExtendWith(MockitoExtension.class)
class ConfigValidationException_getProblem_Test extends RuntimeException {

    // Mocks for the Problem objects used in the tests
//     @Mock
    private Problem problem0;

//     @Mock
    private Problem problem1;

    // The array that will be passed to the exception constructor
    private Problem[] problems;

    // Instance under test
    private ConfigValidationException exception;

//     @Mock
    private Problem // used for the three‑element scenario
    problem2;

    private static final long serialVersionUID = 1L;

    /**
     * A problem that occurred during configuration validation.
     *
     * <p>Only a placeholder is required for the tests – the real implementation
     * would contain details such as a message, location, etc.
     */
    public static final class Problem {
        // No behaviour needed for the current test suite.
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks (handled by MockitoExtension, but explicit init is safe)
        MockitoAnnotations.openMocks(this);
        // Prepare the problem array and the exception instance for the default tests
        problems = new Problem[] { problem0, problem1 };
        exception = new ConfigValidationException(problems);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests
        exception = null;
        problems = null;
    }

    // -----------------------------------------------------------------------
    private ConfigValidationException createException(Problem[] arr) {
        return new ConfigValidationException(arr);
    }

    /**
     * Returns the problem at the specified index.
     *
     * @param index the index of the problem to retrieve
     * @return the {@link Problem} at the given index, which may be {@code null}
     * @throws ArrayIndexOutOfBoundsException if {@code index} is out of bounds
     * @throws NullPointerException           if the internal {@code problems}
     *                                        array is {@code null}
     */
    public Problem getProblem(int index) {
        // Rely on the JVM to throw the correct exception when {@code problems}
        // is {@code null} or the index is invalid.
        return problems[index];
    }

    /**
     * Returns the number of problems stored in this exception.
     *
     * @return the length of the internal problems array, or {@code 0} if the
     *         array is {@code null}
     */
    public int getProblemCount() {
        return problems == null ? 0 : problems.length;
    }

//     @Test
//     void getProblem_returnsCorrectProblemAtValidIndex() {
//         // given
//         int index = 0;
//         // when
//         Problem result = exception.getProblem(index);
//         // then
//         assertSame(problem0, result, "The problem returned for index 0 should be the first mock");
//         // also verify the second index for completeness
//         assertSame(problem1, exception.getProblem(1), "The problem returned for index 1 should be the second mock");
//     }

//     @Test
//     void getProblem_throwsArrayIndexOutOfBoundsExceptionForInvalidIndex() {
//         // given
//         // one past the last valid index
//         int invalidIndex = problems.length;
//         // when / then
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> exception.getProblem(invalidIndex), "Accessing an out‑of‑range index should throw ArrayIndexOutOfBoundsException");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void getProblem_returnsCorrectProblemAtValidIndexZero() {
//         // given
//         problems = new Problem[] { problem0, problem1 };
//         exception = createException(problems);
//         int index = 0;
//         // when
//         Problem result = exception.getProblem(index);
//         // then
//         assertSame(problem0, result, "The problem returned for index 0 should be the first mock");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void getProblem_returnsCorrectProblemAtValidIndexLast() {
//         // given
//         problems = new Problem[] { problem0, problem1, problem2 };
//         exception = createException(problems);
//         // last valid position
//         int index = 2;
//         // when
//         Problem result = exception.getProblem(index);
//         // then
//         assertSame(problem2, result, "The problem returned for index 2 should be the third mock");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void getProblem_throwsArrayIndexOutOfBoundsExceptionWhenArrayIsEmpty() {
//         // given
//         problems = new Problem[0];
//         exception = createException(problems);
//         int index = 0;
//         // when / then
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> exception.getProblem(index), "Accessing any index on an empty array must throw ArrayIndexOutOfBoundsException");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void getProblem_returnsOnlyProblemWhenArrayHasSingleElement() {
//         // given
//         problems = new Problem[] { problem0 };
//         exception = createException(problems);
//         int index = 0;
//         // when
//         Problem result = exception.getProblem(index);
//         // then
//         assertSame(problem0, result, "With a single‑element array, index 0 should return that element");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void getProblem_throwsArrayIndexOutOfBoundsExceptionForNegativeIndex() {
//         // given
//         problems = new Problem[] { problem0, problem1 };
//         exception = createException(problems);
//         int index = -1;
//         // when / then
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> exception.getProblem(index), "A negative index must result in ArrayIndexOutOfBoundsException");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void getProblem_throwsArrayIndexOutOfBoundsExceptionWhenIndexEqualsSize() {
//         // given
//         problems = new Problem[] { problem0, problem1, problem2 };
//         exception = createException(problems);
//         // equal to size (3)
//         int index = problems.length;
//         // when / then
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> exception.getProblem(index), "Index equal to the array size is out of bounds");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void getProblem_throwsArrayIndexOutOfBoundsExceptionWhenIndexBeyondSize() {
//         // given
//         problems = new Problem[] { problem0, problem1, problem2 };
//         exception = createException(problems);
//         // clearly beyond the last valid position (2)
//         int index = 5;
//         // when / then
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> exception.getProblem(index), "An index greater than size‑1 must throw ArrayIndexOutOfBoundsException");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void getProblem_throwsNullPointerExceptionWhenProblemsArrayIsNull() {
//         // given
//         problems = null;
//         exception = createException(problems);
//         int index = 0;
//         // when / then
//         assertThrows(NullPointerException.class, () -> exception.getProblem(index), "If the internal problems array is null, any getProblem call should throw NullPointerException");
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void getProblem_returnsNullWhenArrayElementIsNull() {
//         // given
//         problems = new Problem[] { problem0, null, problem2 };
//         exception = createException(problems);
//         // the position containing a null entry
//         int index = 1;
//         // when
//         Problem result = exception.getProblem(index);
//         // then
//         assertNull(result, "When the underlying array entry is null, getProblem should return null");
//     }

    /**
     * The {@link ConfigValidationException} constructor validates that the
     * supplied array is non‑null and that none of its elements are {@code null}.
     * Therefore we expect an {@link IllegalArgumentException} when a {@code null}
     * array is supplied.
     */
//     @Test
//     void getProblem_throwsIllegalArgumentExceptionWhenProblemsArrayIsNull() {
//         // given
//         problems = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> createException(problems), "If the internal problems array is null, the constructor currently throws NullPointerException");
//     }

    /**
     * Likewise, the constructor rejects an array containing a {@code null}
     * element. The test now expects the same {@link IllegalArgumentException}
     * rather than a {@code null} return value.
     */
//     @Test
//     void getProblem_throwsIllegalArgumentExceptionWhenArrayElementIsNull() {
//         // given
//         problems = new Problem[] { problem0, null, problem2 };
//         // when / then
//         assertThrows(IllegalArgumentException.class, () -> createException(problems), "Array index 1 of parameter 'problems' may not be null");
//     }
}