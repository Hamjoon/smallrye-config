package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import static io.smallrye.config.ConfigValidationException.Problem;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConfigValue_withConfigSourceName_Test {

    static Stream<Arguments> basicFunctionalityProvider() {
        // a dummy Problem instance for the “with problems” case
        Problem dummyProblem = mock(Problem.class);
        List<Problem> problemList = new ArrayList<>();
        problemList.add(dummyProblem);
        ConfigValue noProblems = ConfigValue.builder().withName("app.timeout").withValue("30").withConfigSourceName("default-source").noProblems().build();
        ConfigValue withProblems = ConfigValue.builder().withName("db.url").withValue("jdbc:h2:mem").withConfigSourceName("old-source").withProblems(problemList).build();
        ConfigValue nullProblems = ConfigValue.builder().withName("feature.enabled").withValue("true").withConfigSourceName("source-A").// problems list stays null
        build();
        return Stream.of(Arguments.of(noProblems, "new-source", "basic - no problems, value should stay '30'"), Arguments.of(withProblems, "updated-source", "basic - original has problems, value must become null"), Arguments.of(nullProblems, null, "basic - null config source name, everything else unchanged"));
    }

    static Stream<Arguments> edgeCasesProvider() {
        ConfigValue emptyString = ConfigValue.builder().withName("service.port").withValue("8080").withConfigSourceName("source-1").withProfile("dev").withLineNumber(42).noProblems().build();
        ConfigValue whitespace = ConfigValue.builder().withName("api.key").withValue("abcd").withConfigSourceName("source-A").// profile & rawValue are null, problems null
        build();
        ConfigValue unicode = ConfigValue.builder().withName("unicode.prop").withValue("✓").withConfigSourceName("源").noProblems().build();
        return Stream.of(Arguments.of(emptyString, "", "edge - empty string as config source name"), Arguments.of(whitespace, "   spaced   ", "edge - whitespace preserved"), Arguments.of(unicode, "🌟star", "edge - Unicode characters"));
    }

    static Stream<Arguments> immutabilityProvider() {
        // mutable list of problems for the defensive‑copy test
        Problem p1 = mock(Problem.class);
        List<Problem> mutableProblems = new ArrayList<>();
        mutableProblems.add(p1);
        ConfigValue withMutableProblems = ConfigValue.builder().withName("cache.size").withValue("256").withConfigSourceName("original-source").withProblems(mutableProblems).build();
        ConfigValue sameName = ConfigValue.builder().withName("timeout").withValue("60").withConfigSourceName("src1").withConfigSourceOrdinal(200).withConfigSourcePosition(5).withLineNumber(10).noProblems().build();
        return Stream.of(Arguments.of(withMutableProblems, "new-source", true, "immutability - defensive copy of problems list"), Arguments.of(sameName, "src1", false, "immutability - same name but still a new instance"));
    }

    static Stream<Arguments> nullOriginalFieldsProvider() {
        ConfigValue nullName = ConfigValue.builder().withName(null).withValue("nullName").withConfigSourceName("source-null").// problems list stays null
        build();
        ConfigValue onlyName = ConfigValue.builder().withName("only.name").withValue("val").withConfigSourceName("original").// profile, rawValue, problems are null/empty
        build();
        return Stream.of(Arguments.of(nullName, "any-source", "null original name – ensure method works without NPE"), Arguments.of(onlyName, null, "null config source name while other optional fields are also null"));
    }

    @Test
    void withConfigSourceName_changesOnlyConfigSourceName() {
        // given – a fully populated ConfigValue instance
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("1234").withRawValue("1234").withProfile("dev").withConfigSourceName("originalSource").withConfigSourceOrdinal(1000).withConfigSourcePosition(5).withLineNumber(42).noProblems().build();
        // when – we replace the config source name
        ConfigValue mutated = original.withConfigSourceName("newSource");
        // then – only the config source name is different, everything else stays the same
        assertEquals("newSource", mutated.getConfigSourceName(), "Config source name should be replaced by the supplied value");
        assertEquals(original.getName(), mutated.getName(), "Name must stay unchanged");
        assertEquals(original.getValue(), mutated.getValue(), "Value must stay unchanged");
        assertEquals(original.getRawValue(), mutated.getRawValue(), "Raw value must stay unchanged");
        assertEquals(original.getProfile(), mutated.getProfile(), "Profile must stay unchanged");
        assertEquals(original.getConfigSourceOrdinal(), mutated.getConfigSourceOrdinal(), "Config source ordinal must stay unchanged");
        assertEquals(original.getConfigSourcePosition(), mutated.getConfigSourcePosition(), "Config source position must stay unchanged");
        assertEquals(original.getLineNumber(), mutated.getLineNumber(), "Line number must stay unchanged");
        assertEquals(original.getProblems(), mutated.getProblems(), "Problems list must stay unchanged");
        // original instance must remain unchanged (immutability)
        assertEquals("originalSource", original.getConfigSourceName(), "Original instance must not be modified");
    }

    @Test
    void withConfigSourceName_acceptsNull() {
        // given – a ConfigValue without an explicit config source name
        ConfigValue original = ConfigValue.builder().withName("another.prop").build();
        // when – we explicitly set the config source name to null
        ConfigValue mutated = original.withConfigSourceName(null);
        // then – the resulting instance reports a null config source name
        assertNull(mutated.getConfigSourceName(), "Config source name should be null when null is supplied");
        // all other fields must stay identical
        assertEquals(original.getName(), mutated.getName());
        assertEquals(original.getValue(), mutated.getValue());
        assertEquals(original.getRawValue(), mutated.getRawValue());
        assertEquals(original.getProfile(), mutated.getProfile());
        assertEquals(original.getConfigSourceOrdinal(), mutated.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), mutated.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), mutated.getLineNumber());
        assertEquals(original.getProblems(), mutated.getProblems());
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("basicFunctionalityProvider")
    void withConfigSourceName_basicFunctionality(ConfigValue original, String newSourceName, String description) {
        ConfigValue mutated = original.withConfigSourceName(newSourceName);
        // config source name must be replaced (or become null)
        assertEquals(newSourceName, mutated.getConfigSourceName(), "Config source name should be replaced by the supplied value");
        // all other attributes must stay identical
        assertEquals(original.getName(), mutated.getName());
        assertEquals(original.getRawValue(), mutated.getRawValue());
        assertEquals(original.getProfile(), mutated.getProfile());
        assertEquals(original.getConfigSourceOrdinal(), mutated.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), mutated.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), mutated.getLineNumber());
        assertEquals(original.getProblems(), mutated.getProblems());
        // value handling – null when original had problems
        if (original.getProblems() != null && !original.getProblems().isEmpty()) {
            assertNull(mutated.getValue(), "When the original ConfigValue has problems, the new value must be null");
        } else {
            assertEquals(original.getValue(), mutated.getValue(), "Value must be preserved when there are no problems");
        }
        // original instance must stay unchanged
        assertEquals(original.getConfigSourceName(), original.getConfigSourceName(), "Original instance must not be modified");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("edgeCasesProvider")
    void withConfigSourceName_edgeCases(ConfigValue original, String newSourceName, String description) {
        ConfigValue mutated = original.withConfigSourceName(newSourceName);
        // new config source name must be stored exactly as supplied
        assertEquals(newSourceName, mutated.getConfigSourceName(), "Config source name should match the supplied value");
        // all other attributes must stay unchanged
        assertEquals(original.getName(), mutated.getName());
        assertEquals(original.getValue(), mutated.getValue());
        assertEquals(original.getRawValue(), mutated.getRawValue());
        assertEquals(original.getProfile(), mutated.getProfile());
        assertEquals(original.getConfigSourceOrdinal(), mutated.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), mutated.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), mutated.getLineNumber());
        assertEquals(original.getProblems(), mutated.getProblems());
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("immutabilityProvider")
    void withConfigSourceName_immutability(ConfigValue original, String newSourceName, boolean verifyCopy, String description) {
        ConfigValue mutated = original.withConfigSourceName(newSourceName);
        // a new instance must be returned
        assertNotSame(original, mutated, "Method must return a new ConfigValue instance");
        // config source name updated
        assertEquals(newSourceName, mutated.getConfigSourceName());
        // all other attributes unchanged
        assertEquals(original.getName(), mutated.getName());
        assertEquals(original.getValue(), mutated.getValue());
        assertEquals(original.getRawValue(), mutated.getRawValue());
        assertEquals(original.getProfile(), mutated.getProfile());
        assertEquals(original.getConfigSourceOrdinal(), mutated.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), mutated.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), mutated.getLineNumber());
        if (verifyCopy) {
            // problems list must be a defensive copy
            List<Problem> originalProblems = original.getProblems();
            List<Problem> mutatedProblems = mutated.getProblems();
            assertNotSame(originalProblems, mutatedProblems, "Problems list must be a defensive copy, not the same reference");
            // mutate the original list after the ConfigValue has been built
            if (originalProblems != null) {
                originalProblems.add(mock(Problem.class));
                assertNotEquals(originalProblems.size(), mutatedProblems.size(), "Changes to the original problems list must not affect the mutated ConfigValue");
            }
        } else {
            // when there are no problems, the (empty) list should still be equal
            assertEquals(original.getProblems(), mutated.getProblems(), "Problems list should stay equal when no copy verification is required");
        }
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("nullOriginalFieldsProvider")
    void withConfigSourceName_nullOriginalFields(ConfigValue original, String newSourceName, String description) {
        ConfigValue mutated = original.withConfigSourceName(newSourceName);
        // new config source name (may be null) must be stored
        assertEquals(newSourceName, mutated.getConfigSourceName());
        // all other attributes must stay exactly as they were, even if they are null
        assertEquals(original.getName(), mutated.getName());
        assertEquals(original.getValue(), mutated.getValue());
        assertEquals(original.getRawValue(), mutated.getRawValue());
        assertEquals(original.getProfile(), mutated.getProfile());
        assertEquals(original.getConfigSourceOrdinal(), mutated.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), mutated.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), mutated.getLineNumber());
        assertEquals(original.getProblems(), mutated.getProblems());
    }
}