package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ProfileConfigSourceInterceptor_activeName_Test {

    /**
     * Helper to create an immutable profile list in the order expected by the interceptor
     * (the interceptor reverses the list internally, but the static method works with the
     * provided order directly).
     */
    private static List<String> profiles(String... profiles) {
        return Collections.unmodifiableList(Arrays.asList(profiles));
    }

    /**
     * Supplies all normal (non‑exception) test cases from the JSON description.
     */
    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(// ---- Group: ProfileConfigSourceInterceptor.activeName tests ----
        Arguments.of("application.name", profiles(), "application.name"), Arguments.of("", profiles(), ""), Arguments.of("%nosuffix", profiles("dev"), "%nosuffix"), Arguments.of("%dev.foo.bar", profiles("dev"), "foo.bar"), Arguments.of("%prod.foo.bar", profiles("dev"), "%prod.foo.bar"), Arguments.of("%dev,prod.foo", profiles("prod", "dev"), "foo"), Arguments.of("%dev,prod.foo", profiles("test"), "%dev,prod.foo"), Arguments.of("%dev,prod,stage.foo", profiles("stage"), "foo"), Arguments.of("%dev,prod,stage.foo", profiles(), "%dev,prod,stage.foo"), Arguments.of("%dev,prod,stage.foo", profiles("dev", "prod"), "foo"), // ---- Group: ProfileConfigSourceInterceptor.activeName additional edge cases ----
        Arguments.of("%DEV.foo", profiles("dev"), "%DEV.foo"), Arguments.of("%devfoo.bar", profiles("dev"), "%devfoo.bar"), // remainder after dot is empty
        Arguments.of("%dev.", profiles("dev"), ""), // multiple‑profile ending with dot
        Arguments.of("%dev,prod.", profiles("prod"), ""), // no empty profile to match
        Arguments.of("%.", profiles(), "%."), // empty profile matches
        Arguments.of("%.", profiles(""), ""), // multiple‑profile ending with dot
        Arguments.of("%dev,prod,stage.", profiles("stage"), ""), Arguments.of("%dev,prod,stage.foo", profiles("test", "stage"), "foo"), // no dot delimiter
        Arguments.of("%dev,prod", profiles("dev"), "%dev,prod"), // no dot & empty profiles
        Arguments.of("%dev,prod", profiles(), "%dev,prod"), // just a percent sign
        Arguments.of("%", profiles("any"), "%"), // percent without dot
        Arguments.of("%dev", profiles("dev"), "%dev"), // dot but empty profile list
        Arguments.of("%dev.", profiles(), "%dev."), // duplicate profiles
        Arguments.of("%dev,prod,stage.foo", profiles("dev", "dev"), "foo"));
    }

    /**
     * Supplies all exception‑related test cases from the JSON description.
     */
    private static Stream<Arguments> exceptionCasesProvider() {
        return Stream.of(// name is null
        Arguments.of(null, profiles()), // profiles list is null
        Arguments.of("application.name", null), // profiles list contains a null element (single‑profile branch)
        Arguments.of("%dev.foo", Arrays.asList((String) null)), // profiles list contains a null element (multiple‑profile branch, first element null)
        Arguments.of("%dev,prod.foo", Arrays.asList(null, "dev")), // profiles list contains a null element after a match attempt
        Arguments.of("%dev,prod.foo", Arrays.asList("dev", null)));
    }

    @Test
    void nameWithoutProfilePrefixIsReturnedUnchanged() {
        String name = "my.prop";
        List<String> profiles = profiles("dev");
        assertEquals(name, ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    void singleProfileMatchesAndStripsPrefix() {
        String name = "%dev.my.prop";
        List<String> profiles = profiles("dev");
        assertEquals("my.prop", ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    void singleProfileDoesNotMatchReturnsOriginal() {
        String name = "%test.my.prop";
        List<String> profiles = profiles("dev");
        assertEquals(name, ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    void multipleProfilesFirstMatchStripsPrefix() {
        String name = "%dev,prod.my.prop";
        List<String> profiles = profiles("dev", "prod");
        assertEquals("my.prop", ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    void multipleProfilesSecondMatchStripsPrefix() {
        String name = "%dev,prod.my.prop";
        List<String> profiles = profiles("prod");
        assertEquals("my.prop", ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    void multipleProfilesNoMatchReturnsOriginal() {
        String name = "%dev,prod.my.prop";
        List<String> profiles = profiles("test");
        assertEquals(name, ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    void multipleProfilesWithThreeEntriesMatchThird() {
        String name = "%dev,prod,stage.my.prop";
        List<String> profiles = profiles("stage");
        assertEquals("my.prop", ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    void multipleProfilesWithThreeEntriesMatchMiddle() {
        String name = "%dev,prod,stage.my.prop";
        List<String> profiles = profiles("prod");
        assertEquals("my.prop", ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    void emptyProfilesListReturnsOriginalEvenIfNameStartsWithPercent() {
        String name = "%dev.my.prop";
        List<String> profiles = Collections.emptyList();
        assertEquals(name, ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    void nameStartsWithPercentButHasNoDotReturnsOriginal() {
        String name = "%dev";
        List<String> profiles = profiles("dev");
        // According to the implementation, profilesEnd will be -1, causing the method to fall through.
        assertEquals(name, ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    void nameIsEmptyStringReturnsEmptyString() {
        String name = "";
        List<String> profiles = profiles("dev");
        assertEquals(name, ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    void nameStartsWithPercentAndCommaButNoProfilesEndHandledGracefully() {
        // This is a malformed name: "%,my.prop". The algorithm will treat profilesEnd as -1
        // and therefore return the original name.
        String name = "%,my.prop";
        List<String> profiles = profiles("dev");
        assertEquals(name, ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    /**
     * Parameterised test that verifies the returned name for a wide range of
     * valid inputs (including edge‑cases) matches the expectation defined in the
     * JSON test data.
     */
    @ParameterizedTest(name = "[{index}] name=''{0}'', profiles={1} => expected=''{2}''")
    @MethodSource("normalCasesProvider")
    void activeNameNormalCases(String name, List<String> profiles, String expected) {
        // Act
        String actual = ProfileConfigSourceInterceptor.activeName(name, profiles);
        // Assert
        assertEquals(expected, actual);
    }

    /**
     * Parameterised test that verifies a {@link NullPointerException} is thrown
     * when {@code null} arguments are supplied, as described in the JSON data.
     */
    @ParameterizedTest(name = "[{index}] name=''{0}'', profiles={1} => throws NullPointerException")
    @MethodSource("exceptionCasesProvider")
    void activeNameExceptionScenarios(String name, List<String> profiles) {
        // Act & Assert
        Executable call = () -> ProfileConfigSourceInterceptor.activeName(name, profiles);
        assertThrows(NullPointerException.class, call);
    }
}
