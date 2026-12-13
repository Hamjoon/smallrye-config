package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConfigValue_withName_Test {

    @Mock
    ConfigValidationException.Problem // a dummy problem, behaviour not needed
    mockProblem;

    /* --------------------------------------------------------------------- */
    private static io.smallrye.config.ConfigValue createBaseConfigValue(List<ConfigValidationException.Problem> problems, int ordinal) {
        return io.smallrye.config.ConfigValue.builder().withName("base.name").withValue("baseValue").withRawValue("baseRaw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(ordinal).withConfigSourcePosition(5).withLineNumber(10).withExtendedExpressionHandler("handler").withProblems(problems).build();
    }

    /**
     * Supplies arguments for {@link #withNameReplacesOnlyName(String, List, String)}.
     *
     * Each {@code Arguments} entry corresponds to a test case from the JSON spec.
     */
    private static Stream<Arguments> nameProvider() {
        // Helper to create a very long string (≈30 000 characters)
        StringBuilder longBuilder = new StringBuilder();
        for (int i = 0; i < 30_000; i++) {
            longBuilder.append('a');
        }
        String veryLongName = longBuilder.toString();
        return Stream.of(// 1. Basic regular name
        Arguments.of("app.timeout", Collections.emptyList(), "Basic case – regular property name"), // 2. Profiled name starting with '%'
        Arguments.of("%dev.app.timeout", Collections.emptyList(), "Profiled name – should be stored verbatim"), // 3. Null name (edge case)
        Arguments.of(null, Collections.emptyList(), "Null name – builder accepts null"), // 4. Empty string
        Arguments.of("", Collections.emptyList(), "Empty string name"), // 5. Whitespace only
        Arguments.of("   ", Collections.emptyList(), "Whitespace‑only name"), // 6. Unicode characters
        Arguments.of("应用.超时", Collections.emptyList(), "Unicode characters in name"), // 7. Very long name (≈30 000 chars)
        Arguments.of(veryLongName, Collections.emptyList(), "Extremely long name – no truncation"), // 8. Same name as original (equality test)
        Arguments.of("base.name", Collections.emptyList(), "Same name – should produce equal but distinct instance"), // 9. Name change when problems are present (value cleared)
        Arguments.of("new.name", Collections.singletonList(null), "Problems present – value must become null"), // 10. Verify profile field is untouched
        Arguments.of("profiled.override", Collections.emptyList(), "Profile field must stay unchanged"), // 11. Max ordinal preservation
        Arguments.of("max.ordinal", Collections.emptyList(), "Preserve Integer.MAX_VALUE ordinal"));
    }

    /**
     * Verify that {@code withName} returns a new {@link ConfigValue}
     * with the supplied name while keeping every other attribute identical.
     */
//     @Test
//     void withNameReplacesOnlyName() {
//         // Build a base ConfigValue (ordinal is a normal positive number)
//         io.smallrye.config.ConfigValue original = createBaseConfigValue(problems, 123);
//         // Invoke the method under test
//         io.smallrye.config.ConfigValue renamed = original.withName(newName);
//         // -----------------------------------------------------------------
//         // 1. Name handling
//         // -----------------------------------------------------------------
//         assertEquals(newName, renamed.getName(), "The new ConfigValue must expose the supplied name verbatim.");
//         // -----------------------------------------------------------------
//         // 2. Preservation of every other attribute
//         // -----------------------------------------------------------------
//         assertEquals(original.getValue(), renamed.getValue(), "Value must be preserved (or cleared by builder rules, see later test).");
//         assertEquals(original.getRawValue(), renamed.getRawValue());
//         assertEquals(original.getProfile(), renamed.getProfile());
//         assertEquals(original.getConfigSourceName(), renamed.getConfigSourceName());
//         assertEquals(original.getConfigSourceOrdinal(), renamed.getConfigSourceOrdinal());
//         assertEquals(original.getConfigSourcePosition(), renamed.getConfigSourcePosition());
//         assertEquals(original.getLineNumber(), renamed.getLineNumber());
//         assertEquals(original.getExtendedExpressionHandler(), renamed.getExtendedExpressionHandler());
//         assertEquals(original.getProblems(), renamed.getProblems(), "Problems list must be preserved (same content).");
//         // -----------------------------------------------------------------
//         // 3. Original instance must stay unchanged
//         // -----------------------------------------------------------------
//         assertEquals("base.name", original.getName(), "Original ConfigValue must not be mutated.");
//         // -----------------------------------------------------------------
//         // 4. Equality / hashCode when name is unchanged
//         // -----------------------------------------------------------------
//         if (original.getName() == null ? newName == null : original.getName().equals(newName)) {
//             // Same logical name → objects should be equal even though they are distinct instances
//             assertEquals(original, renamed, "Instances with identical state must be equal.");
//             assertEquals(original.hashCode(), renamed.hashCode(), "Equal objects must have identical hash codes.");
//         } else {
//             // Different name → objects must not be equal
//             assertNotEquals(original, renamed, "Instances with different names must not be equal.");
//         }
//         // -----------------------------------------------------------------
//         // 5. Builder rule: when problems are present the value is cleared
//         // -----------------------------------------------------------------
//         if (problems != null && !problems.isEmpty()) {
//             assertNull(renamed.getValue(), "When problems are present the builder clears the value.");
//         }
//     }

    /**
     * When the supplied name equals the current name, the returned instance
     * should be equal to the original (the builder does not introduce any
     * difference).
     */
    @Test
    void withNameSameNameYieldsEqualInstance() {
        ConfigValue value = io.smallrye.config.ConfigValue.builder().withName("same.name").withValue("v").build();
        ConfigValue cloned = ((io.smallrye.config.ConfigValue) value).withName("same.name");
        assertEquals(value, cloned);
        // Also verify that the hash codes match (consistent with equals contract)
        assertEquals(value.hashCode(), cloned.hashCode());
    }

    /**
     * Ensure that a {@code ConfigValue} that contains problems still clones
     * correctly when the name is changed.
     */
    @Test
    void withNamePreservesProblems() {
        List<ConfigValidationException.Problem> problems = Collections.singletonList(mockProblem);
        io.smallrye.config.ConfigValue withProblems = io.smallrye.config.ConfigValue.builder().withName("original").withProblems(problems).build();
        io.smallrye.config.ConfigValue renamed = withProblems.withName("renamed");
        assertEquals(problems, renamed.getProblems(), "Problems list must be preserved after renaming");
        assertEquals("renamed", renamed.getName());
    }

    @Test
    @DisplayName("withName must preserve problems list and clear value when problems exist")
    void withNamePreservesProblemsAndClearsValue() {
        List<ConfigValidationException.Problem> problems = new ArrayList<>();
        problems.add(mockProblem);
        io.smallrye.config.ConfigValue original = io.smallrye.config.ConfigValue.builder().withName("original").withValue("someValue").withProblems(problems).build();
        io.smallrye.config.ConfigValue renamed = original.withName("renamed");
        // Problems list must be the same (content‑wise)
        assertEquals(problems, renamed.getProblems(), "Problems must be propagated to the new instance.");
        // Because problems are present, builder nullifies the value
        assertNull(renamed.getValue(), "Value should be null when problems are attached.");
        // Name must be the newly supplied one
        assertEquals("renamed", renamed.getName());
        // Other fields unchanged
        assertEquals(original.getRawValue(), renamed.getRawValue());
        assertEquals(original.getProfile(), renamed.getProfile());
    }

    @Test
    @DisplayName("withName must keep extremely high config source ordinal intact")
    void withNameKeepsMaxOrdinal() {
        io.smallrye.config.ConfigValue original = io.smallrye.config.ConfigValue.builder().withName("original").withConfigSourceOrdinal(Integer.MAX_VALUE).build();
        io.smallrye.config.ConfigValue renamed = original.withName("max.ordinal");
        assertEquals(Integer.MAX_VALUE, renamed.getConfigSourceOrdinal(), "Ordinal Integer.MAX_VALUE must survive the cloning process.");
        assertEquals("max.ordinal", renamed.getName());
    }

    @Test
    @DisplayName("withName returns a distinct instance even when the name does not change")
    void withNameReturnsDistinctInstanceForSameName() {
        io.smallrye.config.ConfigValue original = io.smallrye.config.ConfigValue.builder().withName("same.name").withValue("v").build();
        io.smallrye.config.ConfigValue clone = original.withName("same.name");
        // Different object reference
        assertNotSame(original, clone, "A new instance must be created.");
        // Equality must hold
        assertEquals(original, clone, "Objects with identical state must be equal.");
        // Hash codes must match
        assertEquals(original.hashCode(), clone.hashCode(), "Hash codes must be equal for equal objects.");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Reflection can invoke withName when accessed via Method object")
    void reflectionInvokeWithName() throws Exception {
        io.smallrye.config.ConfigValue original = io.smallrye.config.ConfigValue.builder().withName("reflect").withValue("v").build();
        Method m = io.smallrye.config.ConfigValue.class.getMethod("withName", String.class);
        Object result = m.invoke(original, "reflected");
        assertTrue(result instanceof io.smallrye.config.ConfigValue);
        io.smallrye.config.ConfigValue reflected = (io.smallrye.config.ConfigValue) result;
        assertEquals("reflected", reflected.getName());
    }
}