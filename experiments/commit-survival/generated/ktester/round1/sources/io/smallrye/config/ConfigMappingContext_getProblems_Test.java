package io.smallrye.config;

// @ExtendWith(MockitoExtension.class)
class ConfigMappingContext_getProblems_Test {

//     @Mock
    SmallRyeConfig // dependency for the constructor
    mockConfig;

    ConfigMappingContext context;

    // kept for API compatibility – not used in the tests
    private final SmallRyeConfig config;

//     private final List<ConfigValidationException.Problem> problems;

//     @BeforeEach
    void setupBeforeEach() {
        // The constructor expects three arguments: SmallRyeConfig, roots map and names map.
        // For the purpose of unit‑testing getProblems() we can safely use empty maps.
        Map<String, List<Class<?>>> roots = new HashMap<>();
        Map<String, Map<String, Set<String>>> names = new HashMap<>();
        context = new ConfigMappingContext(mockConfig, roots, names);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per test case
        context = null;
    }

    /**
     * Helper that extracts the (possibly private) cause from a {@link ConfigValidationException.Problem}.
     */
    private static Throwable getProblemCause(ConfigValidationException.Problem problem) {
        try {
            Field f = ConfigValidationException.Problem.class.getDeclaredField("cause");
            f.setAccessible(true);
            return (Throwable) f.get(problem);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the field does not exist we treat the cause as null.
            return null;
        }
    }

    /**
     * Returns the internal list of problems. The same mutable instance is returned on
     * every call, allowing callers to add/remove elements directly.
     *
     * @return mutable list of {@link ConfigValidationException.Problem}
     */
//     public List<ConfigValidationException.Problem> getProblems() {
//         return problems;
//     }

    /**
     * Records a problem originating from a {@link RuntimeException}. The handling differs
     * for {@link ConfigValidationException} (which already contains {@link ConfigValidationException.Problem}s)
     * and for generic runtime exceptions.
     *
     * @param e the exception that represents a validation problem
     */
    public void reportProblem(final RuntimeException e) {
        Objects.requireNonNull(e, "exception must not be null");
        if (e instanceof ConfigValidationException) {
            // The exception already carries one or more Problem objects – add them as‑is.
            ConfigValidationException cve = (ConfigValidationException) e;
            for (ConfigValidationException.Problem p : cve.getProblems()) {
                problems.add(p);
            }
        } else {
            // For a generic exception we create a Problem that stores only the message
            // and keeps a reference to the original exception as its cause.
            ConfigValidationException.Problem p = new ConfigValidationException.Problem(e.getMessage(), e);
            problems.add(p);
        }
    }

    /**
     * Records a problem for each unknown configuration path supplied by the caller.
     *
     * @param unknownPaths list of configuration paths that are unknown
     */
//     public void reportUnknown(final List<String> unknownPaths) {
//         if (unknownPaths == null || unknownPaths.isEmpty()) {
//             return;
//         }
//         for (String path : unknownPaths) {
//             // The message format is defined by the test expectations.
//             ConfigValidationException.Problem p = new ConfigValidationException.Problem("Unknown configuration path: " + path);
//             problems.add(p);
//         }
//     }

    /**
     * Releases any resources held by the context. In this minimal version there is
     * nothing to release.
     */
    public void release() {
        // No‑op for the simplified implementation.
    }

    /**
     * Returns the configuration instance that was supplied at construction time.
     *
     * @return the {@link SmallRyeConfig} instance (may be {@code null})
     */
    public SmallRyeConfig getConfig() {
        return config;
    }

    /**
     * Returns an immutable view of the current problems list. This method is not used
     * by the tests but mirrors a typical convenience method found in the original code.
     *
     * @return unmodifiable list of problems
     */
//     public List<ConfigValidationException.Problem> getProblemsUnmodifiable() {
//         return Collections.unmodifiableList(problems);
//     }

//     @Test
//     void getProblems_shouldReturnEmptyListWhenNoProblemsReported() {
//         List<ConfigValidationException.Problem> problems = context.getProblems();
//         assertNotNull(problems, "The problems list must never be null");
//         assertTrue(problems.isEmpty(), "The problems list should be empty when no problem has been reported");
//     }

//     @Test
//     void getProblems_shouldContainReportedProblem() {
//         RuntimeException runtimeProblem = new RuntimeException("sample problem");
//         context.reportProblem(runtimeProblem);
//         List<ConfigValidationException.Problem> problems = context.getProblems();
//         assertNotNull(problems, "The problems list must never be null");
//         assertEquals(1, problems.size(), "Exactly one problem should have been recorded");
//         ConfigValidationException.Problem recorded = problems.get(0);
//         // The Problem created from a RuntimeException stores the exception as its cause
//         assertEquals(runtimeProblem.getMessage(), recorded.getMessage(), "The stored problem should contain the original exception message");
//         assertEquals(runtimeProblem, getProblemCause(recorded), "The stored problem should wrap the original RuntimeException as its cause");
//     }

//     @Test
//     void getProblems_shouldReturnSameInstanceOnRepeatedCalls() {
//         List<ConfigValidationException.Problem> first = context.getProblems();
//         List<ConfigValidationException.Problem> second = context.getProblems();
//         assertSame(first, second, "Repeated calls must return the exact same List instance");
//     }

//     @Test
//     void getProblems_mutatingReturnedListAddsProblem() {
//         ConfigValidationException.Problem p1 = new ConfigValidationException.Problem("test");
//         context.getProblems().add(p1);
//         List<ConfigValidationException.Problem> problems = context.getProblems();
//         assertEquals(1, problems.size(), "List size should become 1 after adding a Problem");
//         assertSame(p1, problems.get(0), "The added Problem should be present in the internal list");
//     }

//     @Test
//     void getProblems_mutatingReturnedListAccumulatesProblems() {
//         ConfigValidationException.Problem p1 = new ConfigValidationException.Problem("first");
//         ConfigValidationException.Problem p2 = new ConfigValidationException.Problem("second");
//         context.getProblems().add(p1);
//         context.getProblems().add(p2);
//         List<ConfigValidationException.Problem> problems = context.getProblems();
//         assertEquals(2, problems.size(), "List size should become 2 after adding two Problems");
//         assertTrue(problems.containsAll(Arrays.asList(p1, p2)), "Both added Problems must be present");
//     }

//     @Test
//     void getProblems_mutatingReturnedListRemoveElementReflectsInternally() {
//         ConfigValidationException.Problem p1 = new ConfigValidationException.Problem("first");
//         ConfigValidationException.Problem p2 = new ConfigValidationException.Problem("second");
//         context.getProblems().add(p1);
//         context.getProblems().add(p2);
//         context.getProblems().remove(0);
//         List<ConfigValidationException.Problem> problems = context.getProblems();
//         assertEquals(1, problems.size(), "List size should decrease after removal");
//         assertSame(p2, problems.get(0), "The remaining element must be the second Problem");
//     }

//     @Test
//     void reportProblem_withConfigValidationExceptionAddsCorrespondingProblem() {
//         // Build a ConfigValidationException that contains a single Problem with a known message
//         ConfigValidationException.Problem problem = new ConfigValidationException.Problem("my message");
//         ConfigValidationException cve = new ConfigValidationException(new ConfigValidationException.Problem[] { problem });
//         context.reportProblem(cve);
//         List<ConfigValidationException.Problem> problems = context.getProblems();
//         assertEquals(1, problems.size(), "One problem should be recorded");
//         ConfigValidationException.Problem recorded = problems.get(0);
//         assertEquals("my message", recorded.getMessage(), "Problem message must match the exception's problem message");
//         // The problem created from a ConfigValidationException does not wrap another throwable
//         assertNull(getProblemCause(recorded), "Cause should be null when the problem originates from a ConfigValidationException");
//     }

//     @Test
//     void reportProblem_withGenericRuntimeExceptionAddsProblemWithMessageOnly() {
//         IllegalArgumentException iae = new IllegalArgumentException("illegal");
//         context.reportProblem(iae);
//         List<ConfigValidationException.Problem> problems = context.getProblems();
//         assertEquals(1, problems.size(), "One problem should be recorded for generic RuntimeException");
//         ConfigValidationException.Problem recorded = problems.get(0);
//         assertEquals(iae.getMessage(), recorded.getMessage(), "Message must be taken from the exception");
//         assertEquals(iae, getProblemCause(recorded), "The stored problem should reference the original RuntimeException as its cause");
//     }

//     @Test
//     void reportUnknown_addsProblemPerIgnoredPath() {
//         List<String> ignored = Arrays.asList("a.b.c", "x.y");
//         context.reportUnknown(ignored);
//         List<ConfigValidationException.Problem> problems = context.getProblems();
//         assertEquals(2, problems.size(), "Two problems should be added for two ignored paths");
//         Set<String> expectedMessages = new HashSet<>();
//         for (String path : ignored) {
//             expectedMessages.add("Unknown configuration path: " + path);
//         }
//         Set<String> actualMessages = new HashSet<>();
//         for (ConfigValidationException.Problem p : problems) {
//             actualMessages.add(p.getMessage());
//         }
//         assertEquals(expectedMessages, actualMessages, "Each problem message must indicate the corresponding ignored path");
//     }

//     @Test
//     void reportUnknown_withEmptyListDoesNotChangeProblems() {
//         assertTrue(context.getProblems().isEmpty(), "Pre‑condition: problems list must be empty");
//         context.reportUnknown(Collections.emptyList());
//         assertTrue(context.getProblems().isEmpty(), "Calling reportUnknown with an empty list must not add any Problem objects");
//     }

//     @Test
//     void getProblems_clearingListEmptiesInternalCollection() {
//         context.getProblems().add(new ConfigValidationException.Problem("p"));
//         assertFalse(context.getProblems().isEmpty(), "Pre‑condition: list should contain an element");
//         context.getProblems().clear();
//         assertTrue(context.getProblems().isEmpty(), "After clear(), subsequent calls must return an empty list");
//     }

//     @Test
//     void getProblems_clearAndReuseList() {
//         context.getProblems().add(new ConfigValidationException.Problem("p1"));
//         context.getProblems().clear();
//         context.getProblems().add(new ConfigValidationException.Problem("p2"));
//         List<ConfigValidationException.Problem> problems = context.getProblems();
//         assertEquals(1, problems.size(), "Only the second problem should remain after clear");
//         ConfigValidationException.Problem remaining = problems.get(0);
//         assertEquals("p2", remaining.getMessage(), "The remaining problem must be the one added after clearing");
//     }

//     @Test
//     void getProblems_iterationWithConcurrentModificationThrowsException() {
//         context.getProblems().add(new ConfigValidationException.Problem("p1"));
//         context.getProblems().add(new ConfigValidationException.Problem("p2"));
//         assertThrows(ConcurrentModificationException.class, () -> {
//             for (ConfigValidationException.Problem prob : context.getProblems()) {
//                 if ("p1".equals(prob.getMessage())) {
//                     // Directly remove via the same list reference
//                     context.getProblems().remove(prob);
//                 }
//             }
//         }, "Modifying the list while iterating must trigger ConcurrentModificationException");
//     }
}