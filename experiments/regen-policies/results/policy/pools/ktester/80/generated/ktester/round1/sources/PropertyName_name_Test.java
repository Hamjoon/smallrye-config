package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PropertyName_name_Test {

    static Stream<Arguments> typicalValidNames() {
        return Stream.of(Arguments.of("application.name", "application.name"), Arguments.of("my-service.port", "my-service.port"));
    }

    static Stream<Arguments> edgeCaseStrings() {
        return Stream.of(// empty string
        Arguments.of("", ""), // three spaces
        Arguments.of("   ", "   "), // numeric string
        Arguments.of("12345", "12345"));
    }

    static Stream<Arguments> equalitySameName() {
        return Stream.of(Arguments.of("config.value"));
    }

    static Stream<Arguments> specialCharacters() {
        return Stream.of(Arguments.of("app$name", "app$name"), Arguments.of("app_name", "app_name"), Arguments.of("app.name!", "app.name!"));
    }

    static Stream<Arguments> unicodeCharacters() {
        return Stream.of(Arguments.of("приложение.имя", "приложение.имя"), Arguments.of("配置.名称", "配置.名称"));
    }

    static Stream<Arguments> boundaryDotHandling() {
        return Stream.of(Arguments.of(".leadingDot", ".leadingDot"), Arguments.of("trailingDot.", "trailingDot."), Arguments.of("multiple..dots", "multiple..dots"));
    }

    static Stream<Arguments> whitespaceWithinName() {
        return Stream.of(Arguments.of("app name", "app name"), Arguments.of("app\tname", "app\tname"), Arguments.of("app\nname", "app\nname"));
    }

    static Stream<Arguments> leadingTrailingWhitespace() {
        return Stream.of(Arguments.of("  app.name  ", "  app.name  "));
    }

    @Test
    void nameCreatesPropertyNameWithExactString() {
        String raw = "my.property";
        PropertyName created = PropertyName.name(raw);
        PropertyName expected = new PropertyName(raw);
        assertEquals(expected, created, "PropertyName.name should produce an object equal to a directly constructed instance");
        assertEquals(expected.hashCode(), created.hashCode(), "Hash codes must match for equal PropertyName instances");
        assertEquals(raw, created.getName(), "The underlying name stored in PropertyName must be the same as the argument");
    }

    @Test
    void nameHandlesWildcardAndArrayNotation() {
        // Wildcard should be considered equal to any concrete segment
        PropertyName wildcard = PropertyName.name("foo.*");
        PropertyName concrete = PropertyName.name("foo.bar");
        assertEquals(wildcard, concrete, "Wildcard segment (*) should be treated as equal to any concrete segment");
        // Array wildcard should match any index
        PropertyName arrayWildcard = PropertyName.name("list[*]");
        PropertyName arrayIndex = PropertyName.name("list[3]");
        assertEquals(arrayWildcard, arrayIndex, "Array wildcard [*] should be treated as equal to any concrete index");
    }

    @Test
    void nameTreatsQuotedSegmentsAsLiteral() {
        PropertyName quoted = PropertyName.name("foo.\"bar.baz\"");
        PropertyName literal = PropertyName.name("foo.bar.baz");
        assertNotEquals(quoted, literal, "Quoted segments should be treated as literals and not match unquoted equivalents");
    }

    @Test
    void nameEqualityIsSymmetricAndConsistent() {
        PropertyName a = PropertyName.name("foo.*.bar");
        PropertyName b = PropertyName.name("foo.bar.bar");
        PropertyName c = PropertyName.name("foo.\"bar\".bar");
        // Symmetry
        assertEquals(a, b);
        assertEquals(b, a);
        // Consistency with other equivalent forms
        assertEquals(a, c);
        assertEquals(c, a);
    }

    @Test
    void nameDoesNotMatchDifferentStructure() {
        PropertyName wildcard = PropertyName.name("foo.*[*]");
        PropertyName different = PropertyName.name("foo.baz[x]");
        assertNotEquals(wildcard, different, "Different structural patterns (wildcard vs non‑numeric index) must not be equal");
    }

    // ---------- Typical valid names ----------
    @ParameterizedTest(name = "[{index}] name=\"{0}\"")
    @MethodSource("typicalValidNames")
    void typicalValidNames(String input, String expected) {
        PropertyName pn = PropertyName.name(input);
        assertEquals(expected, pn.getName(), "Standard dot‑separated property name should be stored unchanged.");
    }

    // ---------- Edge case strings ----------
    @ParameterizedTest(name = "[{index}] edge case \"{0}\"")
    @MethodSource("edgeCaseStrings")
    void edgeCaseStrings(String input, String expected) {
        PropertyName pn = PropertyName.name(input);
        assertEquals(expected, pn.getName(), "Edge case strings must be stored exactly as supplied.");
    }

    // ---------- Null handling ----------
    @Test
    void nullHandling() {
        assertThrows(NullPointerException.class, () -> PropertyName.name(null), "Passing null should cause a NullPointerException");
    }

    // ---------- Equality contract verification ----------
    @ParameterizedTest(name = "[{index}] equality with same name \"{0}\"")
    @MethodSource("equalitySameName")
    void equalitySameName(String name) {
        PropertyName a = PropertyName.name(name);
        PropertyName b = PropertyName.name(name);
        // Different instances
        assertNotSame(a, b, "Each call should create a distinct instance");
        // Logical equality
        assertEquals(a, b, "Instances created with the same name must be equal");
        assertEquals(a.hashCode(), b.hashCode(), "Equal instances must have identical hash codes");
    }

    @Test
    void equalityDifferentNames() {
        PropertyName a = PropertyName.name("config.value");
        PropertyName b = PropertyName.name("config.other");
        assertNotEquals(a, b, "Different names must not be equal");
    }

    // ---------- Special characters ----------
    @ParameterizedTest(name = "[{index}] special char \"{0}\"")
    @MethodSource("specialCharacters")
    void specialCharacters(String input, String expected) {
        PropertyName pn = PropertyName.name(input);
        assertEquals(expected, pn.getName(), "Special characters should be preserved unchanged.");
    }

    // ---------- Unicode characters ----------
    @ParameterizedTest(name = "[{index}] unicode \"{0}\"")
    @MethodSource("unicodeCharacters")
    void unicodeCharacters(String input, String expected) {
        PropertyName pn = PropertyName.name(input);
        assertEquals(expected, pn.getName(), "Unicode characters must be handled correctly.");
    }

    // ---------- Boundary dot handling ----------
    @ParameterizedTest(name = "[{index}] boundary dot \"{0}\"")
    @MethodSource("boundaryDotHandling")
    void boundaryDotHandling(String input, String expected) {
        PropertyName pn = PropertyName.name(input);
        assertEquals(expected, pn.getName(), "Leading, trailing or consecutive dots must be preserved.");
    }

    // ---------- Whitespace within name ----------
    @ParameterizedTest(name = "[{index}] whitespace inside \"{0}\"")
    @MethodSource("whitespaceWithinName")
    void whitespaceWithinName(String input, String expected) {
        PropertyName pn = PropertyName.name(input);
        assertEquals(expected, pn.getName(), "Spaces, tabs and new‑lines inside the name are treated as literals.");
    }

    // ---------- Leading/trailing whitespace ----------
    @ParameterizedTest(name = "[{index}] leading/trailing whitespace \"{0}\"")
    @MethodSource("leadingTrailingWhitespace")
    void leadingTrailingWhitespace(String input, String expected) {
        PropertyName pn = PropertyName.name(input);
        assertEquals(expected, pn.getName(), "Surrounding spaces must be preserved (no trimming).");
    }

    // ---------- Very long name ----------
    @Test
    void veryLongName() {
        // Build a name > 10 000 characters (still reasonable for a unit test)
        StringBuilder sb = new StringBuilder(12000);
        for (int i = 0; i < 12000; i++) {
            sb.append('a' + (i % 26));
            // occasional dot to mimic property structure
            if (i % 100 == 0)
                sb.append('.');
        }
        String longName = sb.toString();
        PropertyName pn = PropertyName.name(longName);
        assertEquals(longName, pn.getName(), "Very long property names must be stored without truncation.");
    }

    // ---------- Reference inequality but logical equality ----------
    @Test
    void referenceInequalitySameLogicalValue() {
        PropertyName a = PropertyName.name("same.name");
        PropertyName b = PropertyName.name("same.name");
        assertNotSame(a, b, "Two calls must return distinct objects");
        assertEquals(a, b, "Distinct objects with same logical name must be equal");
        assertEquals(a.hashCode(), b.hashCode(), "Equal objects must share the same hash code");
    }
}
