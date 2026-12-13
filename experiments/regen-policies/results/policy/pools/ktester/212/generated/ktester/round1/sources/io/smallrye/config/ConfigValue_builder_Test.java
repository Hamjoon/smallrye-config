package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_builder_Test {

    /* --------------------------------------------------------------------- *
     *  1️⃣  Basic builder – no properties set                                 *
     * --------------------------------------------------------------------- */
    @Test
    void builderCreatesEmptyConfigValue() {
        // given
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder();
        // when
        ConfigValue cfg = builder.build();
        // then
        assertNotNull(cfg, "builder().build() must never return null");
        assertNull(cfg.getName(), "Name should be null when not set");
        assertNull(cfg.getValue(), "Value should be null when not set");
        assertNull(cfg.getRawValue(), "Raw value should be null when not set");
        assertNull(cfg.getSourceName(), "Source name should be null when not set");
        assertEquals(0, cfg.getSourceOrdinal(), "Source ordinal defaults to 0");
        assertEquals(Collections.emptyList(), cfg.getProblems(), "Problems list should be empty");
    }

    /* --------------------------------------------------------------------- *
     *  2️⃣  Builder with a full set of properties                              *
     * --------------------------------------------------------------------- */
    @Test
    void builderSetsAllRelevantFields() {
        // given
        String name = "my.prop";
        String value = "1234";
        String rawValue = "raw-1234";
        String profile = "dev";
        String sourceName = "TestSource";
        int sourceOrdinal = 999;
        int sourcePosition = 5;
        int lineNumber = 42;
        List<ConfigValidationException.Problem> problems = Collections.emptyList();
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder().withName(name).withValue(value).withRawValue(rawValue).withProfile(profile).withConfigSourceName(sourceName).withConfigSourceOrdinal(sourceOrdinal).withConfigSourcePosition(sourcePosition).withLineNumber(lineNumber).withProblems(problems);
        // when
        ConfigValue cfg = builder.build();
        // then
        assertEquals(name, cfg.getName());
        assertEquals(value, cfg.getValue());
        assertEquals(rawValue, cfg.getRawValue());
        assertEquals(profile, cfg.getProfile());
        assertEquals(sourceName, cfg.getSourceName());
        assertEquals(sourceOrdinal, cfg.getSourceOrdinal());
        assertEquals(sourcePosition, cfg.getConfigSourcePosition());
        assertEquals(lineNumber, cfg.getLineNumber());
        assertEquals(problems, cfg.getProblems());
    }

    /* --------------------------------------------------------------------- *
     *  3️⃣  Cloning via the `from()` method                                    *
     * --------------------------------------------------------------------- */
    @Test
    void builderFromClonesExistingInstance() {
        // given – original instance
        ConfigValue original = ConfigValue.builder().withName("original.prop").withValue("origValue").withConfigSourceName("OriginalSource").build();
        // when – create a clone and change only the name
        ConfigValue clone = original.from().withName("clone.prop").build();
        // then – the clone must keep all other attributes unchanged
        assertEquals("clone.prop", clone.getName());
        assertEquals(original.getValue(), clone.getValue());
        assertEquals(original.getRawValue(), clone.getRawValue());
        assertEquals(original.getSourceName(), clone.getSourceName());
        assertEquals(original.getSourceOrdinal(), clone.getSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), clone.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), clone.getLineNumber());
        assertEquals(original.getProblems(), clone.getProblems());
        // original must stay untouched
        assertEquals("original.prop", original.getName());
    }

    /* --------------------------------------------------------------------- *
     *  4️⃣  Equality semantics are delegated to ConfigValue itself – we      *
     *      only verify that the builder produces objects that respect those *
     *      semantics (the existing ConfigValueTest already covers this).   *
     * --------------------------------------------------------------------- */
    @Test
    void builderProducesEqualObjectsWhenPropertiesMatch() {
        ConfigValue v1 = ConfigValue.builder().withName("same.prop").build();
        ConfigValue v2 = ConfigValue.builder().withName("same.prop").build();
        assertEquals(v1, v2);
        assertEquals(v1.hashCode(), v2.hashCode());
    }

    /* --------------------------------------------------------------------- *
     *  5️⃣  builder() returns a non‑null ConfigValueBuilder                     *
     * --------------------------------------------------------------------- */
    @Test
    void builderReturnsNonNullBuilderInstance() {
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder();
        assertNotNull(builder, "ConfigValue.builder() must never return null");
    }

    /* --------------------------------------------------------------------- *
     *  6️⃣  Two successive calls return distinct builder objects               *
     * --------------------------------------------------------------------- */
    @Test
    void builderReturnsDistinctInstancesOnRepeatedCalls() {
        ConfigValue.ConfigValueBuilder b1 = ConfigValue.builder();
        ConfigValue.ConfigValueBuilder b2 = ConfigValue.builder();
        assertNotSame(b1, b2, "Each call to builder() should create a new instance");
        assertNotEquals(System.identityHashCode(b1), System.identityHashCode(b2), "Identity hash codes must differ for distinct builder instances");
    }

    /* --------------------------------------------------------------------- *
     *  7️⃣  Verify concrete builder type                                      *
     * --------------------------------------------------------------------- */
    @Test
    void builderReturnsCorrectConcreteType() {
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder();
        assertTrue(builder.getClass().getName().endsWith("ConfigValue$ConfigValueBuilder"), "Builder should be an instance of the static inner class ConfigValueBuilder");
    }

    /* --------------------------------------------------------------------- *
     *  8️⃣  Three calls – all distinct                                         *
     * --------------------------------------------------------------------- */
    @Test
    void threeBuildersAreAllDistinct() {
        ConfigValue.ConfigValueBuilder b1 = ConfigValue.builder();
        ConfigValue.ConfigValueBuilder b2 = ConfigValue.builder();
        ConfigValue.ConfigValueBuilder b3 = ConfigValue.builder();
        Set<Integer> ids = Set.of(System.identityHashCode(b1), System.identityHashCode(b2), System.identityHashCode(b3));
        assertEquals(3, ids.size(), "Each builder instance must have a unique identity");
    }

    /* --------------------------------------------------------------------- *
     *  9️⃣  Independence of state between builders (reflection)               *
     * --------------------------------------------------------------------- */
    @Test
    void builderStateIsIndependentBetweenInstances() throws Exception {
        // Obtain two fresh builders
        ConfigValue.ConfigValueBuilder first = ConfigValue.builder();
        ConfigValue.ConfigValueBuilder second = ConfigValue.builder();
        // Use reflection to modify the *first* declared field (if any)
        Field[] declared = first.getClass().getDeclaredFields();
        assertTrue(declared.length > 0, "Builder should declare at least one field for the test");
        Field targetField = declared[0];
        targetField.setAccessible(true);
        // Determine a non‑default value appropriate for the field type
        Object nonDefault;
        if (targetField.getType().isPrimitive()) {
            if (targetField.getType() == int.class) {
                nonDefault = 42;
            } else if (targetField.getType() == boolean.class) {
                nonDefault = true;
            } else if (targetField.getType() == long.class) {
                nonDefault = 123L;
            } else {
                // fallback for other primitive types
                nonDefault = 1;
            }
        } else {
            nonDefault = "nonDefaultValue";
        }
        // Set the value on the first builder
        targetField.set(first, nonDefault);
        // Read the same field from the second builder – it must retain its default
        Object secondValue = targetField.get(second);
        Object expectedDefault = targetField.getType().isPrimitive() ? (targetField.getType() == boolean.class ? false : 0) : null;
        assertEquals(expectedDefault, secondValue, "State of one builder must not affect another; field '" + targetField.getName() + "' should remain at its default");
    }

    /* --------------------------------------------------------------------- *
     *  🔟  Thread‑safety: each thread receives a distinct builder instance    *
     * --------------------------------------------------------------------- */
    @Test
    void builderIsThreadSafeAndProvidesDistinctInstancesPerThread() throws Exception {
        final int THREAD_COUNT = 5;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        try {
            List<Callable<ConfigValue.ConfigValueBuilder>> tasks = IntStream.range(0, THREAD_COUNT).mapToObj(i -> (Callable<ConfigValue.ConfigValueBuilder>) ConfigValue::builder).collect(Collectors.toList());
            List<Future<ConfigValue.ConfigValueBuilder>> futures = executor.invokeAll(tasks);
            List<ConfigValue.ConfigValueBuilder> builders = new ArrayList<>();
            for (Future<ConfigValue.ConfigValueBuilder> f : futures) {
                builders.add(f.get());
            }
            // Verify all builders are distinct (by identity)
            Set<Integer> ids = builders.stream().map(System::identityHashCode).collect(Collectors.toSet());
            assertEquals(THREAD_COUNT, ids.size(), "Each thread must obtain a unique ConfigValueBuilder instance");
        } finally {
            executor.shutdownNow();
        }
    }
}
