package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class SmallRyeConfigBuilder_withProfiles_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        builder = null;
    }

    private static Stream<Arguments> simpleCases() {
        return Stream.of(Arguments.of("Add a single profile", List.of("dev"), List.of("dev")), Arguments.of("Add multiple profiles preserving order", List.of("dev", "test"), List.of("dev", "test")), Arguments.of("Add duplicate profiles (duplicates are kept)", List.of("dev", "dev", "test"), List.of("dev", "dev", "test")), Arguments.of("Accept a null element inside the list", List.of("dev", null, "test"), List.of("dev", null, "test")), Arguments.of("Accept an empty string as a profile", List.of(""), List.of("")));
    }

    @Test
    void withProfilesAddsGivenProfilesAndReturnsSameBuilder() {
        // given
        List<String> inputProfiles = new ArrayList<>();
        inputProfiles.add("dev");
        inputProfiles.add("test");
        // when
        SmallRyeConfigBuilder returned = builder.withProfiles(inputProfiles);
        // then
        assertSame(builder, returned, "withProfiles should return the same builder instance");
        List<String> actualProfiles = builder.getProfiles();
        assertEquals(inputProfiles, actualProfiles, "The builder's profiles list should contain exactly the profiles that were supplied");
    }

    @Test
    void withProfilesAppendsToExistingProfiles() {
        // given
        builder.withProfiles(Collections.singletonList("base"));
        List<String> additional = List.of("feature1", "feature2");
        // when
        builder.withProfiles(additional);
        // then
        List<String> expected = List.of("base", "feature1", "feature2");
        assertEquals(expected, builder.getProfiles(), "Calling withProfiles multiple times should append to the existing profiles list");
    }

    @Test
    void withProfilesHandlesEmptyListGracefully() {
        // given
        List<String> empty = Collections.emptyList();
        // when
        builder.withProfiles(empty);
        // then
        assertTrue(builder.getProfiles().isEmpty(), "Providing an empty list should leave the profiles list empty");
    }

    @Test
    void withProfilesThrowsNPEWhenNullIsPassed() {
        // given
        List<String> nullList = null;
        // when / then
        assertThrows(NullPointerException.class, () -> builder.withProfiles(nullList), "Passing a null list should result in a NullPointerException");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("simpleCases")
    void withProfilesSimpleScenarios(String description, List<String> input, List<String> expected) {
        // Spy on the builder to verify that addDefaultInterceptors() is called.
        SmallRyeConfigBuilder spyBuilder = spy(builder);
        // when
        SmallRyeConfigBuilder returned = spyBuilder.withProfiles(input);
        // then
        assertSame(spyBuilder, returned, "Method should return the same builder instance");
        assertEquals(expected, spyBuilder.getProfiles(), "Profiles list should match the expected content");
        verify(spyBuilder, times(1)).addDefaultInterceptors();
    }

    @Test
    void withProfilesEmptyListDoesNotAlterExistingProfiles() {
        builder.withProfiles(List.of("prod"));
        builder.withProfiles(Collections.emptyList());
        assertEquals(List.of("prod"), builder.getProfiles(), "Passing an empty list should leave existing profiles untouched");
    }

    @Test
    void withProfilesMakesDefensiveCopyOfInputList() {
        List<String> mutable = new ArrayList<>();
        mutable.add("dev");
        builder.withProfiles(mutable);
        // Mutate the original list after the call.
        mutable.add("test");
        // The builder must still contain only the snapshot taken at call time.
        assertEquals(List.of("dev"), builder.getProfiles(), "Builder should not be affected by subsequent modifications of the supplied list");
    }

    @Test
    void withProfilesAcceptsUnmodifiableList() {
        List<String> unmodifiable = Collections.unmodifiableList(List.of("dev"));
        // No exception is expected; the method only reads from the list.
        SmallRyeConfigBuilder returned = builder.withProfiles(unmodifiable);
        assertSame(builder, returned);
        assertEquals(List.of("dev"), builder.getProfiles(), "Unmodifiable input list should be processed correctly");
    }

    @Test
    void withProfilesInvokesAddDefaultInterceptorsOncePerCall() {
        SmallRyeConfigBuilder spyBuilder = spy(new SmallRyeConfigBuilder());
        // First call
        spyBuilder.withProfiles(List.of("first"));
        verify(spyBuilder, times(1)).addDefaultInterceptors();
        // Second call – should invoke again
        spyBuilder.withProfiles(List.of("second"));
        verify(spyBuilder, times(2)).addDefaultInterceptors();
    }
}
