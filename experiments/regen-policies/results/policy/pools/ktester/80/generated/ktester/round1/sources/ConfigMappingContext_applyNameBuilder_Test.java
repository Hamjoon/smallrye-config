package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_applyNameBuilder_Test {

    @Mock
    SmallRyeConfig // injected by MockitoExtension
    mockConfig;

    private ConfigMappingContext context;

    private Map<Class<?>, Set<String>> emptyRoots;

    @BeforeEach
    void setupBeforeEach() {
        // An empty roots map means the constructor will not try to construct any groups.
        emptyRoots = Collections.emptyMap();
        context = new ConfigMappingContext(mockConfig, emptyRoots);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        context = null;
    }

    /**
     * Provides arguments for {@link #testApplyNameBuilderSingleCall}.
     *
     * @return a stream of arguments: rootPath, expectedResult, expectException
     */
    private static Stream<Arguments> applyNameBuilderArguments() {
        return Stream.of(// Standard non‑empty path
        Arguments.of("config.service", "config.service", false), // Empty string – builder should be cleared
        Arguments.of("", "", false), // Whitespace only – builder should keep the whitespace characters
        Arguments.of("  ", "  ", false), // Null argument – should result in NullPointerException
        Arguments.of(null, null, true));
    }

    @Test
    void testApplyNameBuilderReplacesExistingContent() {
        // First call populates the builder
        String firstPath = "first.path";
        StringBuilder sbFirst = context.applyNameBuilder(firstPath);
        assertEquals(firstPath, sbFirst.toString(), "Builder should contain the first path");
        // Second call should replace the previous content
        String secondPath = "second.path";
        StringBuilder sbSecond = context.applyNameBuilder(secondPath);
        assertEquals(secondPath, sbSecond.toString(), "Builder should be replaced with the second path");
        // The same StringBuilder instance must be returned each time
        assertSame(sbFirst, sbSecond, "applyNameBuilder should return the same StringBuilder instance");
    }

    @Test
    void testApplyNameBuilderWithEmptyString() {
        StringBuilder sb = context.applyNameBuilder("");
        assertEquals("", sb.toString(), "Builder should be empty when an empty string is supplied");
    }

    @Test
    void testApplyNameBuilderWithNullThrowsNPE() {
        assertThrows(NullPointerException.class, () -> context.applyNameBuilder(null), "Calling applyNameBuilder with null should throw NullPointerException");
    }

    /**
     * Parameterised test covering the single‑call scenarios:
     * <ul>
     *   <li>standard non‑empty path</li>
     *   <li>empty string</li>
     *   <li>whitespace only</li>
     *   <li>null argument (exception)</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] rootPath=''{0}'' → expected=''{1}''")
    @MethodSource("applyNameBuilderArguments")
    void testApplyNameBuilderSingleCall(String rootPath, String expectedResult, boolean expectException) {
        if (expectException) {
            // Expect a NullPointerException when the argument is null
            assertThrows(NullPointerException.class, () -> context.applyNameBuilder(rootPath), "Calling applyNameBuilder with null should throw NullPointerException");
        } else {
            // Normal execution – the returned StringBuilder should contain exactly the supplied path
            StringBuilder sb = context.applyNameBuilder(rootPath);
            assertEquals(expectedResult, sb.toString(), "Builder content does not match the supplied rootPath");
            // Verify that the same StringBuilder instance is returned on subsequent calls
            StringBuilder sbAgain = context.applyNameBuilder(rootPath);
            assertSame(sb, sbAgain, "applyNameBuilder must return the same StringBuilder instance");
        }
    }

    /**
     * Tests the behaviour when {@code applyNameBuilder} is invoked twice with different values.
     * The internal {@link StringBuilder} must be replaced while the same instance is reused.
     */
    @Test
    void testApplyNameBuilderTwoSuccessiveCalls() {
        // First call populates the builder with "first"
        StringBuilder first = context.applyNameBuilder("first");
        assertEquals("first", first.toString(), "Builder should contain the value from the first call");
        // Second call must replace the content with "second"
        StringBuilder second = context.applyNameBuilder("second");
        assertEquals("second", second.toString(), "Builder should be replaced with the value from the second call");
        // The same StringBuilder instance must be returned for both calls
        assertSame(first, second, "applyNameBuilder should return the same StringBuilder instance across calls");
    }
}