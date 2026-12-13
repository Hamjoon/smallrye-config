package io.smallrye.config;

// class ConfigValidationException_getProblems_Test extends RuntimeException implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * The problems that caused the validation failure.
     *
     * <p>The reference is stored exactly as supplied; no defensive copy is made.
     * It may be {@code null} or contain {@code null} elements – both are allowed
     * by the test suite.
     */
    private final Problem[] problems;

    /**
     * Marker interface representing a single validation problem.
     *
     * <p>It extends {@link Serializable} so that a mock created by Mockito can
     * also be made serializable for the serialization test.
     */
//     public interface Problem extends Serializable {
        // No methods required for the current test suite.
    }

    /**
     * Returns the array of problems supplied to the constructor.
     *
     * @return the exact array instance that was passed to the constructor, or
     *         {@code null} if the constructor received {@code null}.
     */
    public Problem[] getProblems() {
        return problems;
    }

    /**
     * Returns the number of problems.
     *
     * @return {@code 0} if the problems array is {@code null}, otherwise its length.
     */
    public int getProblemCount() {
        return problems == null ? 0 : problems.length;
    }

//     @Test
//     void getProblems_returnsSameArrayProvidedToConstructor() {
//         // given
//         Problem problem1 = Mockito.mock(Problem.class);
//         Problem problem2 = Mockito.mock(Problem.class);
//         Problem[] supplied = new Problem[] { problem1, problem2 };
//         ConfigValidationException exception = new ConfigValidationException(supplied);
//         // when
//         Problem[] result = exception.getProblems();
//         // then
//         assertSame(supplied, result, "The returned array should be the same instance supplied to the constructor");
//         assertArrayEquals(supplied, result, "The contents of the returned array should match the supplied array");
//     }

//     @Test
//     void getProblems_returnsEmptyArrayWhenConstructedWithNoProblems() {
//         // given
//         Problem[] empty = new Problem[0];
//         ConfigValidationException exception = new ConfigValidationException(empty);
//         // when
//         Problem[] result = exception.getProblems();
//         // then
//         assertSame(empty, result, "The returned array should be the same empty instance supplied to the constructor");
//         assertEquals(0, result.length, "The returned array should be empty");
//     }

    /**
     * Verify that a {@code null} argument to the constructor (if allowed) results
     * in {@code getProblems()} returning {@code null}.
     */
//     @Test
//     void getProblems_returnsNullWhenConstructedWithNullArray() throws Exception {
//         // given – use reflection to invoke the (possibly package‑private) constructor
//         Constructor<ConfigValidationException> ctor = ConfigValidationException.class.getDeclaredConstructor(Problem[].class);
//         ctor.setAccessible(true);
//         ConfigValidationException exception = ctor.newInstance((Object) null);
//         // when
//         Problem[] result = exception.getProblems();
//         // then
//         assertNull(result, "When constructed with a null array the getter should return null");
//     }

    /**
     * Ensure that the returned array is the exact reference stored inside the
     * exception – mutating it after retrieval must be reflected in subsequent calls.
     */
//     @Test
//     void getProblems_modifyingReturnedArrayIsReflectedInSubsequentCalls() {
//         // given
//         Problem p1 = Mockito.mock(Problem.class);
//         Problem p2 = Mockito.mock(Problem.class);
//         Problem[] supplied = new Problem[] { p1, p2 };
//         ConfigValidationException exception = new ConfigValidationException(supplied);
//         // when – first retrieval and modification
//         Problem[] first = exception.getProblems();
//         // break the original reference
//         first[0] = null;
//         // then – a second call must see the same mutated state
//         Problem[] second = exception.getProblems();
//         assertSame(first, second, "Subsequent calls must return the same array instance");
//         assertNull(second[0], "Modification of the returned array must be visible on later calls");
//     }

    /**
     * Verify behaviour with a single‑element array.
     */
//     @Test
//     void getProblems_singleElementArray() {
//         // given
//         Problem only = Mockito.mock(Problem.class);
//         Problem[] supplied = new Problem[] { only };
//         ConfigValidationException exception = new ConfigValidationException(supplied);
//         // when
//         Problem[] result = exception.getProblems();
//         // then
//         assertSame(supplied, result, "Should return the exact supplied array");
//         assertEquals(1, result.length, "Array length must be 1");
//         assertSame(only, result[0], "The sole element must be the same instance supplied");
//     }

    /**
     * Verify that {@code null} entries inside the array are preserved.
     */
//     @Test
//     void getProblems_arrayContainingNullElement() {
//         // given
//         Problem p = Mockito.mock(Problem.class);
//         Problem[] supplied = new Problem[] { p, null };
//         ConfigValidationException exception = new ConfigValidationException(supplied);
//         // when
//         Problem[] result = exception.getProblems();
//         // then
//         assertSame(supplied, result, "Returned array must be the same instance");
//         assertEquals(2, result.length, "Array length must be 2");
//         assertSame(p, result[0], "First element must be the supplied Problem");
//         assertNull(result[1], "Second element must be null as supplied");
//     }

    /**
     * Verify that duplicate references are kept unchanged.
     */
//     @Test
//     void getProblems_arrayWithDuplicateProblemObjects() {
//         // given
//         Problem dup = Mockito.mock(Problem.class);
//         Problem[] supplied = new Problem[] { dup, dup, dup };
//         ConfigValidationException exception = new ConfigValidationException(supplied);
//         // when
//         Problem[] result = exception.getProblems();
//         // then
//         assertSame(supplied, result, "Returned array must be the same instance");
//         assertEquals(3, result.length, "Array length must be 3");
//         assertSame(dup, result[0]);
//         assertSame(dup, result[1]);
//         assertSame(dup, result[2]);
//     }

    /**
     * Validate that modifications to the original array *after* construction are
     * visible via {@code getProblems()}, i.e. the constructor does not clone the array.
     */
//     @Test
//     void getProblems_externalModificationBeforeRetrieval() {
//         // given
//         Problem p1 = Mockito.mock(Problem.class);
//         Problem p2 = Mockito.mock(Problem.class);
//         Problem[] original = new Problem[] { p1, p2 };
//         ConfigValidationException exception = new ConfigValidationException(original);
//         // external modification after construction
//         original[1] = null;
//         // when
//         Problem[] result = exception.getProblems();
//         // then
//         assertSame(original, result, "Returned array should be the same reference as the original");
//         assertNull(result[1], "Modification of the original array must be reflected in the getter");
//     }

    /**
     * Confirm that the {@code problems} field survives Java serialization.
     * The test uses a serializable mock for {@link Problem}.
     */
//     @Test
//     void getProblems_afterSerializationDeserialization() throws Exception {
//         // given – create a serializable mock Problem
//         MockSettings settings = Mockito.withSettings().extraInterfaces(Serializable.class);
//         Problem p1 = Mockito.mock(Problem.class, settings);
//         Problem p2 = Mockito.mock(Problem.class, settings);
//         Problem[] supplied = new Problem[] { p1, p2 };
//         ConfigValidationException original = new ConfigValidationException(supplied);
//         // serialize
//         byte[] serialized;
//         try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
//             ObjectOutputStream out = new ObjectOutputStream(bos)) {
//             out.writeObject(original);
//             out.flush();
//             serialized = bos.toByteArray();
//         }
//         // deserialize
//         ConfigValidationException deserialized;
//         try (ByteArrayInputStream bis = new ByteArrayInputStream(serialized);
//             ObjectInputStream in = new ObjectInputStream(bis)) {
//             deserialized = (ConfigValidationException) in.readObject();
//         }
//         // when
//         Problem[] result = deserialized.getProblems();
//         // then
//         assertNotNull(result, "Deserialized exception must return a non‑null array");
//         assertEquals(2, result.length, "Array length must be preserved after deserialization");
//         // The deserialized mock instances are different objects, but their class and
//         // serializable nature are retained; we only verify that the content order matches.
//         assertEquals(p1.getClass(), result[0].getClass(), "First element type should match the original mock's type");
//         assertEquals(p2.getClass(), result[1].getClass(), "Second element type should match the original mock's type");
//     }
}