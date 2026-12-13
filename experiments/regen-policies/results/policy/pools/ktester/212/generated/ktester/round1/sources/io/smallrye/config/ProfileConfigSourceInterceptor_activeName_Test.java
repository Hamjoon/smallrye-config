package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ProfileConfigSourceInterceptor_activeName_Test {

    static Stream<Arguments> emptyAndNonProfileNames() {
        return Stream.of(Arguments.of("", Collections.emptyList(), "", "When the name is empty the method should immediately return the empty string."), Arguments.of("application.timeout", Collections.emptyList(), "application.timeout", "Name does not start with '%' – the method must return the name unchanged."), Arguments.of("%profileOnly", Collections.emptyList(), "%profileOnly", "Name starts with '%' but contains no '.'; the method cannot resolve a profile and returns the original name."));
    }

    static Stream<Arguments> singleProfileHandling() {
        return Stream.of(Arguments.of("%dev.database.url", List.of("dev"), "database.url", "Single‑profile syntax – the supplied profile matches the active profile list, so the method returns the part after the dot."), Arguments.of("%dev.database.url", List.of("test"), "%dev.database.url", "Single‑profile syntax – the supplied profile does not match any active profile, the method returns the original name."), Arguments.of("%dev.database.url", Collections.emptyList(), "%dev.database.url", "Single‑profile syntax with an empty profile list – no match, original name is returned."));
    }

    static Stream<Arguments> multipleProfileHandling() {
        return Stream.of(Arguments.of("%dev,prod.database.url", List.of("dev", "prod"), "database.url", "Multiple profiles – the first profile (dev) matches, method returns the suffix after the dot."), Arguments.of("%dev,prod.database.url", List.of("prod"), "database.url", "Multiple profiles – the second profile (prod) matches, method still returns the suffix after the dot."), Arguments.of("%dev,prod.database.url", List.of("test"), "%dev,prod.database.url", "Multiple profiles – none of the supplied profiles match, so the original name is returned."), Arguments.of("%dev,prod.database.url", Collections.emptyList(), "%dev,prod.database.url", "Multiple profiles – empty active profile list, no match possible, original name is returned."));
    }

    static Stream<Arguments> edgeCasesWithDotPosition() {
        return Stream.of(Arguments.of("%.", Collections.emptyList(), "%.", "Name contains '%' followed immediately by a dot; there is no profile segment to match, so the method returns the original name."), Arguments.of("%dev..", List.of("dev"), ".", "Name has a double dot after a single profile. The profile matches, and the method returns the substring after the first dot (which is a single dot)."), Arguments.of("%,dev.database.url", List.of("dev"), "%,dev.database.url", "Name starts with a comma after '%', producing an empty profile token before the real profile. No valid profile token matches, so the original name is returned."));
    }

    static Stream<Arguments> multipleProfilesBeyondTwo() {
        return Stream.of(Arguments.of("%dev,prod,qa.database.url", List.of("qa"), "database.url", "Three profiles are declared; the active profile list contains only the third one. The method finds a match and returns the suffix."), Arguments.of("%dev,prod,qa.database.url", List.of("stage", "prod"), "database.url", "Active profiles contain the second declared profile; the method returns the suffix after the dot."), Arguments.of("%dev,prod,qa.database.url", Collections.emptyList(), "%dev,prod,qa.database.url", "No active profiles are supplied; the method cannot resolve a profile and returns the original name."), Arguments.of("%dev,prod,qa.database.url", List.of("test", "stage"), "%dev,prod,qa.database.url", "Active profiles do not match any of the declared profiles; the original name is returned."), Arguments.of("%dev,prod,qa.database.url", List.of("dev", "dev"), "database.url", "Duplicate active profiles still allow a match on the first declared profile."), Arguments.of("%dev,prod,qa.database.url", List.of("dev", "qa"), "database.url", "Multiple active profiles where more than one matches; the method returns the suffix on the first successful match (dev)."));
    }

    static Stream<Arguments> profileNamePrefixCollisions() {
        return Stream.of(Arguments.of("%dev,prod.database.url", List.of("devtest"), "%dev,prod.database.url", "Active profile 'devtest' shares a prefix with 'dev' but does not equal it; no match occurs."), Arguments.of("%dev,prod.database.url", List.of("devtest", "prod"), "database.url", "Second active profile matches exactly; the method returns the suffix despite the first profile being a prefix collision."), Arguments.of("%dev.database.url", List.of(""), "%dev.database.url", "Active profile list contains an empty string; empty profile cannot match a non‑empty profile token, so the original name is returned."));
    }

    static Stream<Arguments> complexNameStructures() {
        return Stream.of(Arguments.of("%dev..database.url", List.of("dev"), ".database.url", "Name contains two consecutive dots after the profile; after a successful match the method returns everything after the first dot, which begins with another dot."), Arguments.of("%dev,prod..database.url", List.of("prod"), ".database.url", "Multiple profiles with a double dot after the profile list; matching 'prod' yields the suffix starting with a dot."));
    }

    static Stream<Arguments> nullAndInvalidInputs() {
        return Stream.of(// name == null
        Arguments.of(null, Collections.emptyList(), "The method should throw NPE when the name argument is null."), // profiles == null
        Arguments.of("application.timeout", null, "The method should throw NPE when the profiles list is null."), // both null
        Arguments.of(null, null, "Both arguments null – the method must fail with NPE."), // null element inside profiles list
        Arguments.of("%dev.database.url", Arrays.asList(null, "dev"), "A null element inside the profiles list causes NPE when the method accesses profile.length()."), // profiles list containing only a null element
        Arguments.of("%dev.database.url", Arrays.asList((String) null), "Profiles list contains only a null element – iteration over it triggers NPE."));
    }

    @Test
    void nameWithoutPercentIsReturnedUnchanged() {
        String name = "my.prop";
        List<String> profiles = List.of("dev");
        assertEquals(name, ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    void singleProfileMatchesAndStripsPrefix() {
        String name = "%dev.my.prop";
        List<String> profiles = List.of("dev");
        assertEquals("my.prop", ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    void singleProfileDoesNotMatchReturnsOriginal() {
        String name = "%prod.my.prop";
        List<String> profiles = List.of("dev");
        assertEquals(name, ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    void multipleProfilesMatchFirstProfile() {
        String name = "%dev,prod.my.prop";
        List<String> profiles = List.of("dev", "prod");
        assertEquals("my.prop", ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    void multipleProfilesMatchSecondProfile() {
        String name = "%dev,prod.my.prop";
        List<String> profiles = List.of("prod");
        assertEquals("my.prop", ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    void multipleProfilesDoNotMatchReturnsOriginal() {
        String name = "%dev,prod.my.prop";
        List<String> profiles = List.of("test");
        assertEquals(name, ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    void emptyProfileListReturnsOriginal() {
        String name = "%dev.my.prop";
        List<String> profiles = Collections.emptyList();
        assertEquals(name, ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    void profilesLongerThanPropertyDoNotOverflowString() {
        // This mirrors the behaviour verified in the original test suite.
        String name = "%a,b.c.d";
        List<String> profiles = List.of("test-with-native-agent");
        assertEquals("%a,b.c.d", ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    void multipleProfilesWithCommaAndDotParsing() {
        // Name contains two profiles separated by a comma and a dot after the profile list.
        // Expected result is the suffix after the dot when any supplied profile matches.
        String name = "%a,b.c.d";
        List<String> profiles = new ArrayList<>();
        Collections.addAll(profiles, "a", "b");
        assertEquals("c.d", ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    @Test
    void multipleProfilesComplexLooping() {
        // This test forces the inner while‑loop to iterate more than once.
        // The name contains three profiles: %a,b,c.my.prop
        // The supplied profiles list contains only "b". The method should still
        // return the suffix after the dot because "b" matches one of the alternatives.
        String name = "%a,b,c.my.prop";
        List<String> profiles = List.of("b");
        assertEquals("my.prop", ProfileConfigSourceInterceptor.activeName(name, profiles));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("emptyAndNonProfileNames")
    void testEmptyAndNonProfileNames(String name, List<String> profiles, String expected, String description) {
        assertEquals(expected, ProfileConfigSourceInterceptor.activeName(name, profiles), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("singleProfileHandling")
    void testSingleProfileHandling(String name, List<String> profiles, String expected, String description) {
        assertEquals(expected, ProfileConfigSourceInterceptor.activeName(name, profiles), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("multipleProfileHandling")
    void testMultipleProfileHandling(String name, List<String> profiles, String expected, String description) {
        assertEquals(expected, ProfileConfigSourceInterceptor.activeName(name, profiles), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("edgeCasesWithDotPosition")
    void testEdgeCasesWithDotPosition(String name, List<String> profiles, String expected, String description) {
        assertEquals(expected, ProfileConfigSourceInterceptor.activeName(name, profiles), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("multipleProfilesBeyondTwo")
    void testMultipleProfilesBeyondTwo(String name, List<String> profiles, String expected, String description) {
        assertEquals(expected, ProfileConfigSourceInterceptor.activeName(name, profiles), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("profileNamePrefixCollisions")
    void testProfileNamePrefixCollisions(String name, List<String> profiles, String expected, String description) {
        assertEquals(expected, ProfileConfigSourceInterceptor.activeName(name, profiles), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("complexNameStructures")
    void testComplexNameStructures(String name, List<String> profiles, String expected, String description) {
        assertEquals(expected, ProfileConfigSourceInterceptor.activeName(name, profiles), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nullAndInvalidInputs")
    void testNullAndInvalidInputs(String name, List<String> profiles, String description) {
        assertThrows(NullPointerException.class, () -> ProfileConfigSourceInterceptor.activeName(name, profiles), description);
    }
}
