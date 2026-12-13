package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ProfileConfigSourceInterceptor_activeName_Test {

    static Stream<Arguments> basicPrefixHandlingProvider() {
        return Stream.of(// Empty name
        Arguments.of("", new String[] {}, ""), // No leading '%' → unchanged
        Arguments.of("my.prop", new String[] { "dev" }, "my.prop"), // Starts with '%' but no dot after it (profilesEnd == -1)
        Arguments.of("%devmyprop", new String[] { "dev" }, "%devmyprop"));
    }

    static Stream<Arguments> singleProfileMatchingProvider() {
        return Stream.of(Arguments.of("%dev.foo", new String[] { "dev" }, "foo"), Arguments.of("%production.database.url", new String[] { "production" }, "database.url"), // Property part empty after dot
        Arguments.of("%dev.", new String[] { "dev" }, ""));
    }

    static Stream<Arguments> singleProfileNonMatchingProvider() {
        return Stream.of(Arguments.of("%prod.foo", new String[] { "dev" }, "%prod.foo"), Arguments.of("%devlop.bar", new String[] { "dev" }, "%devlop.bar"));
    }

    static Stream<Arguments> multipleProfilesSingleSplitProvider() {
        return Stream.of(// First profile matches
        Arguments.of("%dev,prod.foo", new String[] { "dev", "prod" }, "foo"), // Matching profile is second
        Arguments.of("%prod,dev.foo.bar", new String[] { "dev", "prod" }, "foo.bar"), // Empty property part after dot
        Arguments.of("%dev,prod.", new String[] { "dev", "prod" }, ""));
    }

    static Stream<Arguments> multipleProfilesMultipleSplitsProvider() {
        return Stream.of(// Matching profile appears after two non‑matching ones
        Arguments.of("%dev,prod,stage.foo", new String[] { "stage" }, "foo"), // More commas, first matching profile wins
        Arguments.of("%test,dev,prod,stage.bar.baz", new String[] { "dev", "stage" }, "bar.baz"));
    }

    static Stream<Arguments> multipleProfilesNonMatchingProvider() {
        return Stream.of(Arguments.of("%test,prod.foo", new String[] { "dev" }, "%test,prod.foo"));
    }

    static Stream<Arguments> emptyProfilesArrayProvider() {
        return Stream.of(Arguments.of("%dev.foo", new String[] {}, "%dev.foo"), Arguments.of("%dev,prod.foo", new String[] {}, "%dev,prod.foo"));
    }

    static Stream<Arguments> profileSubstringProvider() {
        return Stream.of(// Exact match should succeed even when a longer profile is also present
        Arguments.of("%dev.foo", new String[] { "development", "dev" }, "foo"), // Longer profile in name does not match a shorter entry in array
        Arguments.of("%development.foo", new String[] { "dev" }, "%development.foo"));
    }

    static Stream<Arguments> dotHandlingProvider() {
        return Stream.of(// Two consecutive dots after profile list
        Arguments.of("%dev,prod..foo", new String[] { "dev", "prod" }, ".foo"), // Property part contains multiple dots
        Arguments.of("%dev,prod.foo.bar.baz", new String[] { "prod" }, "foo.bar.baz"));
    }

    static Stream<Arguments> nullHandlingProvider() {
        return Stream.of(// null name
        Arguments.of(null, new String[] {}, "NullPointerException"), // null profiles array
        Arguments.of("some.prop", null, "NullPointerException"), // profiles array containing a null element
        Arguments.of("%dev.foo", new String[] { null }, "NullPointerException"));
    }

    @Test
    void nameWithoutProfilePrefixIsReturnedUnchanged() {
        String result = ProfileConfigSourceInterceptor.activeName("my.prop", new String[] { "dev" });
        assertEquals("my.prop", result);
    }

    @Test
    void emptyNameIsReturnedUnchanged() {
        String result = ProfileConfigSourceInterceptor.activeName("", new String[] { "dev" });
        assertEquals("", result);
    }

    @Test
    void singleProfileMatchesAndStripsPrefix() {
        String result = ProfileConfigSourceInterceptor.activeName("%dev.my.prop", new String[] { "dev" });
        assertEquals("my.prop", result);
    }

    @Test
    void singleProfileDoesNotMatchAndReturnsOriginal() {
        String result = ProfileConfigSourceInterceptor.activeName("%prod.my.prop", new String[] { "dev" });
        assertEquals("%prod.my.prop", result);
    }

    @Test
    void multipleProfilesFirstMatchStripsPrefix() {
        String result = ProfileConfigSourceInterceptor.activeName("%dev,prod.my.prop", new String[] { "dev", "prod" });
        assertEquals("my.prop", result);
    }

    @Test
    void multipleProfilesSecondMatchStripsPrefix() {
        String result = ProfileConfigSourceInterceptor.activeName("%dev,prod.my.prop", new String[] { "prod" });
        assertEquals("my.prop", result);
    }

    @Test
    void multipleProfilesNoMatchReturnsOriginal() {
        String result = ProfileConfigSourceInterceptor.activeName("%dev,prod.my.prop", new String[] { "test" });
        assertEquals("%dev,prod.my.prop", result);
    }

    @Test
    void multipleProfilesWithThreeEntriesMatchMiddle() {
        String result = ProfileConfigSourceInterceptor.activeName("%dev,prod,qa.my.prop", new String[] { "prod" });
        assertEquals("my.prop", result);
    }

    @Test
    void multipleProfilesWithThreeEntriesMatchLast() {
        String result = ProfileConfigSourceInterceptor.activeName("%dev,prod,qa.my.prop", new String[] { "qa" });
        assertEquals("my.prop", result);
    }

    @Test
    void nameStartsWithPercentButHasNoDotReturnsOriginal() {
        // According to the implementation, if there is no '.' after the leading '%',
        // the method falls through and returns the original name.
        String result = ProfileConfigSourceInterceptor.activeName("%devmyprop", new String[] { "dev" });
        assertEquals("%devmyprop", result);
    }

    @Test
    void profileListIsEmptyReturnsOriginalEvenIfNameStartsWithPercent() {
        String result = ProfileConfigSourceInterceptor.activeName("%dev.my.prop", new String[] {});
        assertEquals("%dev.my.prop", result);
    }

    @ParameterizedTest(name = "[{index}] name=\"{0}\", profiles={1}")
    @MethodSource("basicPrefixHandlingProvider")
    void activeName_basicPrefixHandling(String name, String[] profiles, String expected) {
        String result = ProfileConfigSourceInterceptor.activeName(name, profiles);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] name=\"{0}\", profiles={1}")
    @MethodSource("singleProfileMatchingProvider")
    void activeName_singleProfileMatching(String name, String[] profiles, String expected) {
        String result = ProfileConfigSourceInterceptor.activeName(name, profiles);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] name=\"{0}\", profiles={1}")
    @MethodSource("singleProfileNonMatchingProvider")
    void activeName_singleProfileNonMatching(String name, String[] profiles, String expected) {
        String result = ProfileConfigSourceInterceptor.activeName(name, profiles);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] name=\"{0}\", profiles={1}")
    @MethodSource("multipleProfilesSingleSplitProvider")
    void activeName_multipleProfilesSingleSplit(String name, String[] profiles, String expected) {
        String result = ProfileConfigSourceInterceptor.activeName(name, profiles);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] name=\"{0}\", profiles={1}")
    @MethodSource("multipleProfilesMultipleSplitsProvider")
    void activeName_multipleProfilesMultipleSplits(String name, String[] profiles, String expected) {
        String result = ProfileConfigSourceInterceptor.activeName(name, profiles);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] name=\"{0}\", profiles={1}")
    @MethodSource("multipleProfilesNonMatchingProvider")
    void activeName_multipleProfilesNonMatching(String name, String[] profiles, String expected) {
        String result = ProfileConfigSourceInterceptor.activeName(name, profiles);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] name=\"{0}\"")
    @MethodSource("emptyProfilesArrayProvider")
    void activeName_emptyProfilesArray(String name, String[] profiles, String expected) {
        String result = ProfileConfigSourceInterceptor.activeName(name, profiles);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] name=\"{0}\", profiles={1}")
    @MethodSource("profileSubstringProvider")
    void activeName_profileSubstring(String name, String[] profiles, String expected) {
        String result = ProfileConfigSourceInterceptor.activeName(name, profiles);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] name=\"{0}\", profiles={1}")
    @MethodSource("dotHandlingProvider")
    void activeName_dotHandling(String name, String[] profiles, String expected) {
        String result = ProfileConfigSourceInterceptor.activeName(name, profiles);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] name={0}, profiles={1}")
    @MethodSource("nullHandlingProvider")
    void activeName_nullHandling(Object nameObj, Object profilesObj, String expectedException) {
        String name = (String) nameObj;
        String[] profiles = (String[]) profilesObj;
        assertThrows(NullPointerException.class, () -> {
            // The method is expected to throw NPE for any null argument
            ProfileConfigSourceInterceptor.activeName(name, profiles);
        });
    }
}
