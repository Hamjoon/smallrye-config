package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class ConfigValue_from_Test {

    /**
     * Verify that {@code from()} returns a builder that reproduces an equal {@link ConfigValue}
     * when {@link ConfigValue.ConfigValueBuilder#build()} is invoked without any further changes.
     */
    @Test
    void fromCreatesExactClone() {
        // Arrange – create a ConfigValue with a rich set of data, including a problem.
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem("test problem");
        List<ConfigValidationException.Problem> problems = Collections.singletonList(problem);
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("rawValue").withProfile("dev").withConfigSourceName("mySource").withConfigSourceOrdinal(200).withConfigSourcePosition(5).withLineNumber(42).withExtendedExpressionHandler("handler").withProblems(problems).build();
        // Act – obtain a builder from the original and build a new instance.
        ConfigValue clone = original.from().build();
        // Assert – the clone must be equal (but not the same reference) and all getters must match.
        assertEquals(original, clone, "Clone produced by from().build() should be equal to the original");
        assertNotSame(original, clone, "Clone should be a distinct object");
        assertEquals(original.getName(), clone.getName());
        assertEquals(original.getValue(), clone.getValue());
        assertEquals(original.getRawValue(), clone.getRawValue());
        assertEquals(original.getProfile(), clone.getProfile());
        assertEquals(original.getConfigSourceName(), clone.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), clone.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), clone.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), clone.getLineNumber());
        assertEquals(original.getExtendedExpressionHandler(), clone.getExtendedExpressionHandler());
        assertEquals(original.getProblems(), clone.getProblems());
    }

    /**
     * Verify that modifying the builder returned by {@code from()} changes only the fields that are
     * explicitly overridden, leaving the remaining state identical to the original.
     */
    @Test
    void fromAllowsSelectiveModification() {
        // Arrange – a baseline ConfigValue.
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("originalValue").withRawValue("originalRaw").withProfile("prod").withConfigSourceName("sourceA").withConfigSourceOrdinal(300).withConfigSourcePosition(1).withLineNumber(7).withExtendedExpressionHandler("handlerA").noProblems().build();
        // Act – change only the name via the builder returned by from().
        ConfigValue modified = original.from().withName("my.prop.modified").build();
        // Assert – the modified instance must differ from the original only in the name.
        assertNotEquals(original, modified, "Modified instance should not be equal to the original");
        assertEquals("my.prop.modified", modified.getName(), "Name should be the one supplied to the builder");
        // All other properties must stay the same.
        assertEquals(original.getValue(), modified.getValue());
        assertEquals(original.getRawValue(), modified.getRawValue());
        assertEquals(original.getProfile(), modified.getProfile());
        assertEquals(original.getConfigSourceName(), modified.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), modified.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), modified.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), modified.getLineNumber());
        assertEquals(original.getExtendedExpressionHandler(), modified.getExtendedExpressionHandler());
        assertEquals(original.getProblems(), modified.getProblems());
    }

    /**
     * Verify that a {@link ConfigValue} that carries problems has its {@code value}
     * cleared (as per {@link ConfigValue.ConfigValueBuilder#build()}) and that the
     * same behaviour is reproduced when cloning via {@code from()}.
     */
    @Test
    void fromPreservesProblemState() {
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem("invalid");
        ConfigValue withProblem = ConfigValue.builder().withName("my.prop").withValue("shouldBeCleared").addProblem(problem).build();
        // The builder clears the value when problems are present.
        assertNull(withProblem.getValue(), "Value must be null when problems are present");
        ConfigValue cloned = withProblem.from().build();
        assertNull(cloned.getValue(), "Cloned instance must also have a null value");
        assertEquals(withProblem.getProblems(), cloned.getProblems(), "Problems list must be copied");
    }

    /**
     * Helper that extracts the private {@code problems} field from a {@code ConfigValueBuilder}.
     */
    @SuppressWarnings("unchecked")
    private static List<ConfigValidationException.Problem> getBuilderProblems(ConfigValue.ConfigValueBuilder builder) throws Exception {
        Field f = builder.getClass().getDeclaredField("problems");
        f.setAccessible(true);
        return (List<ConfigValidationException.Problem>) f.get(builder);
    }

    /**
     * Basic field propagation when the original {@code ConfigValue} has {@code problems == null}.
     */
    @Test
    void fromBasicFieldPropagation_NoProblems() throws Exception {
        ConfigValue original = ConfigValue.builder().withName("app.timeout").withValue("30").withRawValue("30").withProfile("dev").withConfigSourceName("system-properties").withConfigSourceOrdinal(400).withConfigSourcePosition(1).withLineNumber(-1).withExtendedExpressionHandler(// explicit null to be clear
        null).// no call to withProblems → problems stays null
        build();
        // The builder returned by from() must contain a null problems list.
        ConfigValue.ConfigValueBuilder builder = original.from();
        assertNull(getBuilderProblems(builder), "Builder's problems field must be null when original has no problems");
        ConfigValue clone = builder.build();
        assertEquals(original, clone, "Clone must be equal to the original");
        assertEquals(original.getName(), clone.getName());
        assertEquals(original.getValue(), clone.getValue());
        assertEquals(original.getRawValue(), clone.getRawValue());
        assertEquals(original.getProfile(), clone.getProfile());
        assertEquals(original.getConfigSourceName(), clone.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), clone.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), clone.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), clone.getLineNumber());
        assertEquals(original.getExtendedExpressionHandler(), clone.getExtendedExpressionHandler());
    }

    /**
     * When the original {@code ConfigValue} holds an *empty* problems list,
     * the builder returned by {@code from()} must contain a *non‑null* empty list.
     */
    @Test
    void fromEmptyProblemsList() throws Exception {
        ConfigValue original = ConfigValue.builder().withName("db.url").withValue("jdbc:h2:mem:test").withRawValue("jdbc:h2:mem:test").withProfile(null).withConfigSourceName("application.properties").withConfigSourceOrdinal(100).withConfigSourcePosition(2).withLineNumber(42).withExtendedExpressionHandler("default").withProblems(Collections.emptyList()).build();
        ConfigValue.ConfigValueBuilder builder = original.from();
        List<ConfigValidationException.Problem> builderProblems = getBuilderProblems(builder);
        assertNotNull(builderProblems, "Builder's problems list must be non‑null for empty original list");
        assertEquals(0, builderProblems.size(), "Builder's problems list must be empty");
    }

    /**
     * Non‑empty problems list must be copied into the builder.
     */
    @Test
    void fromNonEmptyProblemsList() throws Exception {
        ConfigValidationException.Problem p1 = new ConfigValidationException.Problem("Invalid URL scheme");
        ConfigValidationException.Problem p2 = new ConfigValidationException.Problem("Missing trailing slash");
        List<ConfigValidationException.Problem> originalProblems = new ArrayList<>();
        originalProblems.add(p1);
        originalProblems.add(p2);
        ConfigValue original = ConfigValue.builder().withName("service.endpoint").withValue("http://localhost").withRawValue("http://localhost").withProfile("prod").withConfigSourceName("env").withConfigSourceOrdinal(300).withConfigSourcePosition(5).withLineNumber(10).withExtendedExpressionHandler("custom").withProblems(originalProblems).build();
        ConfigValue.ConfigValueBuilder builder = original.from();
        List<ConfigValidationException.Problem> builderProblems = getBuilderProblems(builder);
        assertNotNull(builderProblems, "Builder's problems list must not be null");
        assertEquals(2, builderProblems.size(), "Builder must contain both problems");
        assertEquals("Invalid URL scheme", builderProblems.get(0).getMessage());
        assertEquals("Missing trailing slash", builderProblems.get(1).getMessage());
    }

    /**
     * Propagation of a {@code null} problems field – the builder must also have {@code null}.
     */
    @Test
    void fromNullProblemsListPropagation() throws Exception {
        // Build a ConfigValue without ever touching the problems field → it stays null.
        ConfigValue original = ConfigValue.builder().withName("cache.size").withValue("256").withRawValue("256").withProfile(null).withConfigSourceName("application.yaml").withConfigSourceOrdinal(200).withConfigSourcePosition(3).withLineNumber(-1).withExtendedExpressionHandler(null).build();
        ConfigValue.ConfigValueBuilder builder = original.from();
        assertNull(getBuilderProblems(builder), "Builder's problems field must be null when original's is null");
    }

    /**
     * The builder must receive a *new* list instance – modifications to the original list
     * must not affect the builder's copy.
     */
    @Test
    void fromIndependentProblemsList() throws Exception {
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem("Invalid boolean value");
        List<ConfigValidationException.Problem> mutableList = new ArrayList<>();
        mutableList.add(problem);
        ConfigValue original = ConfigValue.builder().withName("feature.toggle").withValue("true").withRawValue("true").withProfile("test").withConfigSourceName("env").withConfigSourceOrdinal(300).withConfigSourcePosition(1).withLineNumber(5).withExtendedExpressionHandler("default").withProblems(mutableList).build();
        ConfigValue.ConfigValueBuilder builder = original.from();
        List<ConfigValidationException.Problem> builderProblems = getBuilderProblems(builder);
        assertNotSame(mutableList, builderProblems, "Builder must hold a separate copy of the problems list");
        assertEquals(1, builderProblems.size());
        assertEquals("Invalid boolean value", builderProblems.get(0).getMessage());
        // Mutate the original list and verify the builder's copy is unaffected.
        mutableList.clear();
        assertEquals(1, builderProblems.size(), "Builder's problems list must remain unchanged after the original list is mutated");
    }

    /**
     * Verify that a profiled property name (starting with '%') is copied verbatim.
     */
    @Test
    void fromNameWithProfilePrefix() {
        ConfigValue original = ConfigValue.builder().withName("%prod.service.port").withValue("8080").withRawValue("8080").withProfile("prod").withConfigSourceName("system-properties").withConfigSourceOrdinal(400).withConfigSourcePosition(2).withLineNumber(-1).withExtendedExpressionHandler(null).build();
        ConfigValue clone = original.from().build();
        assertEquals("%prod.service.port", clone.getName(), "The name containing a profile prefix must be copied unchanged");
        assertEquals("prod", clone.getProfile());
    }

    /**
     * Zero is a legitimate {@code lineNumber} value and must survive a round‑trip via {@code from()}.
     */
    @Test
    void fromLineNumberZeroHandling() {
        ConfigValue original = ConfigValue.builder().withName("logging.level").withValue("INFO").withRawValue("INFO").withProfile(null).withConfigSourceName("application.properties").withConfigSourceOrdinal(100).withConfigSourcePosition(4).withLineNumber(// explicit zero
        0).withExtendedExpressionHandler(null).build();
        ConfigValue clone = original.from().build();
        assertEquals(0, clone.getLineNumber(), "Line number value 0 must be preserved after cloning");
    }

    /**
     * Ensure that mutating the builder returned by {@code from()} does **not**
     * affect the original {@link ConfigValue}.
     */
    @Test
    void fromBuilderImmutabilityOriginalUnchanged() {
        ConfigValue original = ConfigValue.builder().withName("app.timeout").withValue("30").withRawValue("30").withProfile("dev").withConfigSourceName("system-properties").withConfigSourceOrdinal(400).withConfigSourcePosition(1).withLineNumber(-1).withExtendedExpressionHandler(null).build();
        ConfigValue.ConfigValueBuilder builder = original.from().withName("app.timeout.modified").withValue(// change two fields
        "45");
        ConfigValue modified = builder.build();
        // Original must stay exactly as it was.
        assertEquals("app.timeout", original.getName());
        assertEquals("30", original.getValue());
        // Modified must reflect the overrides.
        assertEquals("app.timeout.modified", modified.getName());
        assertEquals("45", modified.getValue());
        // All other fields must be identical.
        assertEquals(original.getRawValue(), modified.getRawValue());
        assertEquals(original.getProfile(), modified.getProfile());
        assertEquals(original.getConfigSourceName(), modified.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), modified.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), modified.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), modified.getLineNumber());
        assertEquals(original.getExtendedExpressionHandler(), modified.getExtendedExpressionHandler());
        assertEquals(original.getProblems(), modified.getProblems());
    }
}
