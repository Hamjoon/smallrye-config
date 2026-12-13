package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProfileConfigSourceInterceptor_convertProfile_Test {

    /**
     * Supplies the edge‑case inputs together with the expected list of profile names.
     */
    private static Stream<Arguments> provideConvertProfileEdgeCases() {
        return Stream.of(// whitespace‑only string -> empty list
        Arguments.of("   \t  \n  ", List.of()), // consecutive commas (empty tokens are ignored)
        Arguments.of("dev,,prod", List.of("dev", "prod")), // leading and trailing commas (empty tokens are ignored)
        Arguments.of(",dev,prod,", List.of("dev", "prod")), // duplicate profiles preserved
        Arguments.of("dev,dev,prod", List.of("dev", "dev", "prod")), // special characters retained after trimming
        Arguments.of(" dev! , prod# , test@ ", List.of("dev!", "prod#", "test@")), // mixed whitespace and delimiters (tabs, newlines, spaces)
        Arguments.of("dev,\t prod ,\n test  ,  ", List.of("dev", "prod", "test")));
    }

    @Test
    void convertProfile_nullInput_returnsEmptyList() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile(null);
        assertNotNull(result, "Result should never be null");
        assertTrue(result.isEmpty(), "Result should be empty for null input");
        assertEquals(Collections.emptyList(), result, "Result should equal Collections.emptyList()");
    }

    @Test
    void convertProfile_emptyString_returnsEmptyList() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("");
        assertNotNull(result);
        // The underlying converter treats an empty string as no elements
        assertTrue(result.isEmpty(), "Result should be empty for empty string");
    }

    @Test
    void convertProfile_singleProfile_returnsSingletonList() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("dev");
        assertEquals(List.of("dev"), result);
    }

    @Test
    void convertProfile_multipleProfilesCommaSeparated_returnsListInOrder() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("dev,prod,stage");
        assertEquals(List.of("dev", "prod", "stage"), result);
    }

    @Test
    void convertProfile_profilesWithWhitespace_areTrimmed() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile(" dev ,  prod ,stage  ");
        assertEquals(List.of("dev", "prod", "stage"), result);
    }

    @Test
    void convertProfile_duplicateProfiles_arePreservedInInputOrder() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("dev,dev,prod");
        assertEquals(List.of("dev", "dev", "prod"), result);
    }

    /**
     * Parameterized test that exercises a wide range of edge‑case inputs derived from the
     * JSON test specification.
     */
    @ParameterizedTest(name = "{index} => profile=''{0}'', expected={1}")
    @MethodSource("provideConvertProfileEdgeCases")
    void convertProfile_edgeCases(String profile, List<String> expected) {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile(profile);
        assertNotNull(result, "Result should never be null");
        assertEquals(expected, result, () -> "Unexpected conversion result for input: \"" + profile + "\"");
    }
}