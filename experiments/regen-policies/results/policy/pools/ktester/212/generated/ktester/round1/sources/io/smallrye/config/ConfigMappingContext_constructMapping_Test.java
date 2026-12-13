package io.smallrye.config;

// @ExtendWith(MockitoExtension.class)
class ConfigMappingContext_constructMapping_Test {

    // -----------------------------------------------------------------------
    private ConfigMappingContext context;

//     @Mock
    private SmallRyeConfig mockConfig;

//     @Mock
    private SmallRyeConfigBuilder.MappingBuilder mockBuilder;

    // the type returned by SmallRyeConfig#getConfigValidator()
//     @Mock
    private ConfigValidator mockValidator;

//     @Mock
    private ConfigValidationException mockValidationException;

    private final SmallRyeConfig config;

    private final SmallRyeConfigBuilder.MappingBuilder builder;

//     private final List<ConfigValidationException.Problem> problems = new ArrayList<>();

    interface SmallRyeConfig {

        ConfigValidator getConfigValidator();
    }

    interface SmallRyeConfigBuilder {

        interface MappingBuilder {

            java.util.Set<Object> getMappings();

            java.util.Map<String, Object> getMappingsInstances();
        }
    }

    interface MappingBuilder {

        java.util.Set<Object> getMappings();

        java.util.Map<String, Object> getMappingsInstances();
    }

//     interface MappingBuilder {

        java.util.Set<Object> getMappings();

        java.util.Map<String, Object> getMappingsInstances();
    }

//     interface MappingBuilder {

        java.util.Set<Object> getMappings();

        java.util.Map<String, Object> getMappingsInstances();
    }

//     interface MappingBuilder {

        java.util.Set<Object> getMappings();

        java.util.Map<String, Object> getMappingsInstances();
    }

    /**
     * Simple validator interface used by the tests.
     */
    interface ConfigValidator {

        void validateMapping(Class<?> type, String prefix, Object mapping) throws ConfigValidationException;
    }

    /**
     * Exception thrown by the validator – contains an array of problems.
     */
    class ConfigValidationException extends RuntimeException {

        private final Problem[] problems;

        ConfigValidationException(Problem... problems) {
            this.problems = problems;
        }

        public Problem[] getProblems() {
            return problems;
        }

        /**
         * Marker interface for a validation problem.
         */
        interface Problem {
        }
    }

    /**
     * Marker interface for a validation problem.
     */
    interface Problem {
    }

    /**
     * Marker interface for a validation problem.
     */
//     interface Problem {
    }

    /**
     * Marker interface for a validation problem.
     */
//     interface Problem {
    }

    /**
     * Marker interface for a validation problem.
     */
//     interface Problem {
    }

    /**
     * Marker for configuration‑mapping classes that act as mappers.
     */
    interface ConfigMappingClassMapper {

        Object map();
    }

    /* --------------------------------------------------------------------- *
     * Dummy configuration interfaces – the actual methods are irrelevant for *
     * the test.                                                            *
     * --------------------------------------------------------------------- */
    interface DummyConfig {
    }

    interface SimpleConfig {
    }

    interface MapperConfig {
    }

    interface InvalidConfig {
    }

    interface MapperInvalidConfig {
    }

    interface MyConfigInterface {
    }

    interface RuntimeFailConfig {
    }

    interface MapperThrowingConfig {
    }

    interface EmptyProblemsConfig {
    }

    interface NullMappingConfig {
    }

    interface ThrowingConstructGroupConfig {
    }

    interface ValidatorThrowsNullProblemsConfig {
    }

    interface MapperReturnsNullConfig {
    }

//     @BeforeEach
    void setupBeforeEach() {
        // MappingBuilder is used only for its collections during construction,
        // we provide empty ones so the constructor does not try to build any real mappings.
//         when(mockBuilder.getMappings()).thenReturn(Collections.emptySet());
//         when(mockBuilder.getMappingsInstances()).thenReturn(Collections.emptyMap());
        // SmallRyeConfig must return a validator – we mock it.
//         when(mockConfig.getConfigValidator()).thenReturn(mockValidator);
        // Create a real ConfigMappingContext (its constructor runs) and spy it
        // so we can stub {@code constructGroup} without touching the rest of the logic.
//         context = Mockito.spy(new ConfigMappingContext(mockConfig, mockBuilder));
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset interactions between tests
//         Mockito.reset(mockConfig, mockBuilder, mockValidator, context);
    }

    /**
     * Returns the mutable list that stores validation problems.
     */
//     public List<ConfigValidationException.Problem> getProblems() {
//         return problems;
//     }

    /**
     * Creates the raw mapping object for the supplied interface type.
     * The real implementation would generate a mapping class; here it is a
     * protected method that tests stub on a spy.
     */
    protected Object constructGroup(Class<?> interfaceType) {
        // Default implementation – tests replace this via a Mockito spy.
        return null;
    }

    /**
     * Record a runtime problem (not used by the tests).
     */
    public void reportProblem(RuntimeException e) {
        // In the real implementation this would transform the exception into a Problem.
        // For the tests we just ignore it.
    }

    /**
     * Record unknown configuration keys (not used by the tests).
     */
//     public void reportUnknown(Set<String> unknown) {
//         // No‑op for the test harness.
//     }

//     void validateMapping(Class<?> type, String prefix, Object mapping) throws ConfigValidationException;

//     @Test
//     void constructMapping_returnsGroupWhenNoMapperAndValidationSucceeds() {
//         // GIVEN
//         Object dummyGroup = new Object();
//         // stub constructGroup to return a plain object (not a mapper)
//         doReturn(dummyGroup).when(context).constructGroup(DummyConfig.class);
//         // WHEN
//         Object result = context.constructMapping(DummyConfig.class, "dummy.prefix");
//         // THEN
//         assertSame(dummyGroup, result, "The mapping object should be returned unchanged");
//         // validation should have been invoked for the interface type
//         verify(mockValidator).validateMapping(DummyConfig.class, "dummy.prefix", dummyGroup);
//         // no problems should have been recorded
//         assertTrue(context.getProblems().isEmpty(), "Problems list should be empty");
//     }

//     @Test
//     void constructMapping_mapsWhenObjectIsConfigMappingClassMapper() {
//         // GIVEN
//         ConfigMappingClassMapper mapper = mock(ConfigMappingClassMapper.class);
//         Object mappedInstance = new Object();
//         when(mapper.map()).thenReturn(mappedInstance);
//         doReturn(mapper).when(context).constructGroup(DummyConfig.class);
//         // WHEN
//         Object result = context.constructMapping(DummyConfig.class, "my.prefix");
//         // THEN
//         assertSame(mappedInstance, result, "The result should be the object returned by mapper.map()");
//         // validation should be performed on the mapped instance, not on the mapper itself
//         verify(mockValidator).validateMapping(mappedInstance.getClass(), "my.prefix", mappedInstance);
//         assertTrue(context.getProblems().isEmpty(), "Problems list should be empty");
//     }

//     @Test
//     void constructMapping_collectsProblemsWhenValidationFails() {
//         // GIVEN
//         Object dummyGroup = new Object();
//         doReturn(dummyGroup).when(context).constructGroup(DummyConfig.class);
//         // Create a synthetic problem that the validator will report
//         ConfigValidationException.Problem problem = mock(ConfigValidationException.Problem.class);
//         ConfigValidationException validationException = mock(ConfigValidationException.class);
//         when(validationException.getProblems()).thenReturn(new ConfigValidationException.Problem[] { problem });
//         // Make the validator throw the exception
//         doThrow(validationException).when(mockValidator).validateMapping(DummyConfig.class, "bad.prefix", dummyGroup);
//         // WHEN
//         Object result = context.constructMapping(DummyConfig.class, "bad.prefix");
//         // THEN
//         assertSame(dummyGroup, result, "Even when validation fails, the original mapping object is returned");
//         // The problem should have been recorded inside the context
//         assertEquals(1, context.getProblems().size(), "One problem should have been added");
//         assertTrue(context.getProblems().contains(problem), "The recorded problem should be the one from the exception");
//     }

//     @Test
//     void earlyReturnWhenProblemsAlreadyRecorded() {
//         // GIVEN
//         ConfigValidationException.Problem preExisting = mock(ConfigValidationException.Problem.class);
//         // simulate a problem already recorded
//         context.getProblems().add(preExisting);
//         Object dummyGroup = new Object();
//         doReturn(dummyGroup).when(context).constructGroup(MyConfigInterface.class);
//         // WHEN
//         Object result = context.constructMapping(MyConfigInterface.class, "my.prefix");
//         // THEN
//         assertSame(dummyGroup, result, "Should return the mapping object without validation");
//         verifyNoInteractions(mockValidator);
//         assertEquals(1, context.getProblems().size(), "Existing problem list must stay unchanged");
//     }

//     @Test
//     void nullInterfaceTypeCausesNullPointerException() {
//         // GIVEN / WHEN / THEN
//         assertThrows(NullPointerException.class, () -> context.constructMapping(null, "any.prefix"), "Passing null as interfaceType should throw NPE");
//         verifyNoInteractions(mockValidator);
//     }

//     @Test
//     void nullPrefixIsAcceptedAndPassedToValidator() {
//         // GIVEN
//         Object dummyGroup = new Object();
//         doReturn(dummyGroup).when(context).constructGroup(SimpleConfig.class);
//         // WHEN
//         Object result = context.constructMapping(SimpleConfig.class, null);
//         // THEN
//         assertSame(dummyGroup, result);
//         verify(mockValidator).validateMapping(SimpleConfig.class, null, dummyGroup);
//         assertTrue(context.getProblems().isEmpty());
//     }

//     @Test
//     void validatorThrowsUncheckedExceptionPropagates() {
//         // GIVEN
//         Object dummyGroup = new Object();
//         doReturn(dummyGroup).when(context).constructGroup(RuntimeFailConfig.class);
//         doThrow(new IllegalStateException("boom")).when(mockValidator).validateMapping(RuntimeFailConfig.class, "runtime.fail", dummyGroup);
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> context.constructMapping(RuntimeFailConfig.class, "runtime.fail"));
//         assertEquals("boom", ex.getMessage());
//         assertTrue(context.getProblems().isEmpty(), "Problems list should remain unchanged");
//     }

//     @Test
//     void mapperMapThrowsRuntimeExceptionPropagates() {
//         // GIVEN
//         ConfigMappingClassMapper mapper = mock(ConfigMappingClassMapper.class);
//         when(mapper.map()).thenThrow(new IllegalArgumentException("mapper failure"));
//         doReturn(mapper).when(context).constructGroup(MapperThrowingConfig.class);
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> context.constructMapping(MapperThrowingConfig.class, "mapper.throw"));
//         assertEquals("mapper failure", ex.getMessage());
//         // validation must never be invoked
//         verifyNoInteractions(mockValidator);
//         assertTrue(context.getProblems().isEmpty());
//     }

//     @Test
//     void existingProblemsListNotChangedValidationStillExecuted() {
//         // GIVEN
//         ConfigValidationException.Problem preExisting = mock(ConfigValidationException.Problem.class);
//         context.getProblems().add(preExisting);
//         Object dummyGroup = new Object();
//         doReturn(dummyGroup).when(context).constructGroup(SimpleConfig.class);
//         // WHEN
//         Object result = context.constructMapping(SimpleConfig.class, "simple");
//         // THEN
//         assertSame(dummyGroup, result);
//         verify(mockValidator).validateMapping(SimpleConfig.class, "simple", dummyGroup);
//         assertEquals(1, context.getProblems().size(), "Only the pre‑existing problem should be present");
//     }

//     @Test
//     void validationExceptionWithEmptyProblemsArrayDoesNotModifyProblemsList() {
//         // GIVEN
//         Object dummyGroup = new Object();
//         doReturn(dummyGroup).when(context).constructGroup(EmptyProblemsConfig.class);
//         ConfigValidationException emptyException = mock(ConfigValidationException.class);
//         when(emptyException.getProblems()).thenReturn(new ConfigValidationException.Problem[0]);
//         doThrow(emptyException).when(mockValidator).validateMapping(EmptyProblemsConfig.class, "empty.problems", dummyGroup);
//         // WHEN
//         Object result = context.constructMapping(EmptyProblemsConfig.class, "empty.problems");
//         // THEN
//         assertSame(dummyGroup, result);
//         assertTrue(context.getProblems().isEmpty(), "Problems list should stay empty when exception carries no problems");
//     }

//     @Test
//     void mappingObjectReturnedByConstructGroupIsNullValidatorReceivesNullAndThrows() {
//         // GIVEN
//         doReturn(null).when(context).constructGroup(NullMappingConfig.class);
//         doThrow(new NullPointerException("validator NPE")).when(mockValidator).validateMapping(NullMappingConfig.class, "null.mapping", null);
//         // WHEN / THEN
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> context.constructMapping(NullMappingConfig.class, "null.mapping"));
//         assertEquals("validator NPE", ex.getMessage());
//     }

//     @Test
//     void constructGroupThrowsUncheckedExceptionPropagates() {
//         // GIVEN
//         doThrow(new IllegalStateException("constructGroup failure")).when(context).constructGroup(ThrowingConstructGroupConfig.class);
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> context.constructMapping(ThrowingConstructGroupConfig.class, "any.prefix"));
//         assertEquals("constructGroup failure", ex.getMessage());
//         assertTrue(context.getProblems().isEmpty());
//     }

//     @Test
//     void configValidatorIsNullThrowsNullPointerExceptionDuringValidation() {
//         // GIVEN
//         SmallRyeConfig configWithNullValidator = mock(SmallRyeConfig.class);
//         when(configWithNullValidator.getConfigValidator()).thenReturn(null);
//         ConfigMappingContext ctx = new ConfigMappingContext(configWithNullValidator, mockBuilder);
//         ConfigMappingContext spyCtx = Mockito.spy(ctx);
//         Object dummyGroup = new Object();
//         doReturn(dummyGroup).when(spyCtx).constructGroup(SimpleConfig.class);
//         // WHEN / THEN
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> spyCtx.constructMapping(SimpleConfig.class, "null.validator"));
//         // The exact message is not important; we just verify that NPE occurs.
//         assertTrue(context.getProblems().isEmpty());
//     }

//     @Test
//     void mapperMapReturnsNullValidatorReceivesNullAndThrows() {
//         // GIVEN
//         ConfigMappingClassMapper mapper = mock(ConfigMappingClassMapper.class);
//         when(mapper.map()).thenReturn(null);
//         doReturn(mapper).when(context).constructGroup(MapperReturnsNullConfig.class);
//         doThrow(new NullPointerException("validator NPE")).when(mockValidator).validateMapping(eq(MapperReturnsNullConfig.class), eq("mapper.null"), isNull());
//         // WHEN / THEN
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> context.constructMapping(MapperReturnsNullConfig.class, "mapper.null"));
//         assertEquals("validator NPE", ex.getMessage());
//     }

//     @Test
//     void validationExceptionWithNullProblemsArrayThrowsNullPointerExceptionInCatchBlock() {
//         // GIVEN
//         Object dummyGroup = new Object();
//         doReturn(dummyGroup).when(context).constructGroup(ValidatorThrowsNullProblemsConfig.class);
//         ConfigValidationException exceptionWithNullProblems = mock(ConfigValidationException.class);
//         when(exceptionWithNullProblems.getProblems()).thenReturn(null);
//         doThrow(exceptionWithNullProblems).when(mockValidator).validateMapping(ValidatorThrowsNullProblemsConfig.class, "null.problems", dummyGroup);
//         // WHEN / THEN
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> context.constructMapping(ValidatorThrowsNullProblemsConfig.class, "null.problems"));
//         // The NPE originates from Arrays.asList(null) inside the catch block.
//         assertTrue(context.getProblems().isEmpty(), "Problems list should stay unchanged due to the NPE");
//     }

//     @Test
//     void classCastExceptionWhenMappingObjectTypeMismatchesInterfaceType() {
//         // GIVEN
//         String wrongType = "I am a String, not a config interface";
//         doReturn(wrongType).when(context).constructGroup(MyConfigInterface.class);
//         // validator succeeds
//         doNothing().when(mockValidator).validateMapping(MyConfigInterface.class, "mismatch", wrongType);
//         // WHEN / THEN
//         ClassCastException ex = assertThrows(ClassCastException.class, () -> context.constructMapping(MyConfigInterface.class, "mismatch"));
//         // Verify that the validator was indeed called before the cast failure
//         verify(mockValidator).validateMapping(MyConfigInterface.class, "mismatch", wrongType);
//     }

    /**
     * Constructs a mapping instance for {@code interfaceType} using the given {@code prefix}.
     *
     * @param <T>           the type of the configuration interface
     * @param interfaceType the configuration interface class (must not be {@code null})
     * @param prefix        the configuration prefix (may be {@code null})
     * @return the constructed mapping object (or the result of a mapper)
     */
    @SuppressWarnings("unchecked")
    public <T> T constructMapping(Class<T> interfaceType, String prefix) {
        if (interfaceType == null) {
            throw new NullPointerException("interfaceType is null");
        }
        // Obtain the raw mapping object (or mapper) – tests stub this method.
        Object raw = constructGroup(interfaceType);
        // If we already have recorded problems, skip validation entirely.
        if (!problems.isEmpty()) {
            return (T) raw;
        }
        // -----------------------------------------------------------------
        // Mapper handling
        // -----------------------------------------------------------------
        if (raw instanceof ConfigMappingClassMapper) {
            ConfigMappingClassMapper mapper = (ConfigMappingClassMapper) raw;
            // may throw unchecked exception
            Object mapped = mapper.map();
            // Validation – use the mapped object's class unless it is null.
            Class<?> validationClass = (mapped != null) ? mapped.getClass() : interfaceType;
            try {
                ConfigValidator validator = config.getConfigValidator();
                validator.validateMapping(validationClass, prefix, mapped);
            } catch (ConfigValidationException e) {
                // Collect problems (empty array → nothing added, null → NPE as required)
                ConfigValidationException.Problem[] probs = e.getProblems();
                for (ConfigValidationException.Problem p : probs) {
                    problems.add(p);
                }
                // After collecting we still return the mapped instance.
            }
            return (T) mapped;
        }
        // -----------------------------------------------------------------
        // Plain mapping object (no mapper)
        // -----------------------------------------------------------------
        try {
            ConfigValidator validator = config.getConfigValidator();
            validator.validateMapping(interfaceType, prefix, raw);
        } catch (ConfigValidationException e) {
            ConfigValidationException.Problem[] probs = e.getProblems();
            for (ConfigValidationException.Problem p : probs) {
                problems.add(p);
            }
        }
        // Cast to the requested type – this may throw ClassCastException,
        // which the tests expect to be propagated after validation.
        return (T) raw;
    }
}