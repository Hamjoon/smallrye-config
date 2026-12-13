package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withProfiles_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a spy so we can verify that addDefaultInterceptors() is invoked
        builder = spy(new SmallRyeConfigBuilder());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid interference between tests
        reset(builder);
    }

    @Test
    void withProfiles_shouldAddGivenProfilesAndInvokeAddDefaultInterceptors() {
        // given
        List<String> profiles = List.of("dev", "test");
        // when
        SmallRyeConfigBuilder returned = builder.withProfiles(profiles);
        // then
        // the method should return the same builder instance (fluent API)
        assertSame(builder, returned, "withProfiles should return the builder itself");
        // verify that the default interceptors were added exactly once
        verify(builder, times(1)).addDefaultInterceptors();
        // the internal profiles list should now contain the supplied profiles in order
        assertEquals(profiles, builder.getProfiles(), "Builder profiles should match the list supplied to withProfiles");
    }

    @Test
    void withProfiles_basic_normalList() {
        // given
        List<String> profiles = List.of("dev", "test");
        // when
        SmallRyeConfigBuilder returned = builder.withProfiles(profiles);
        // then
        assertSame(builder, returned, "Method should return the builder itself");
        verify(builder, times(1)).addDefaultInterceptors();
        assertEquals(profiles, builder.getProfiles(), "Builder profiles should match the supplied list");
    }

    @Test
    void withProfiles_basic_emptyList() {
        // given
        List<String> profiles = List.of();
        // when
        SmallRyeConfigBuilder returned = builder.withProfiles(profiles);
        // then
        assertSame(builder, returned);
        verify(builder, times(1)).addDefaultInterceptors();
        assertTrue(builder.getProfiles().isEmpty(), "Internal profiles list should remain empty");
    }

    @Test
    void withProfiles_basic_nullArgument() {
        // given
        List<String> profiles = null;
        // when / then
        assertThrows(NullPointerException.class, () -> builder.withProfiles(profiles), "Passing null should throw NullPointerException");
        // addDefaultInterceptors() is invoked before the NPE occurs
        verify(builder, times(1)).addDefaultInterceptors();
    }

    @Test
    void withProfiles_basic_duplicateProfiles() {
        // given
        List<String> profiles = List.of("prod", "prod", "prod");
        // when
        SmallRyeConfigBuilder returned = builder.withProfiles(profiles);
        // then
        assertSame(builder, returned);
        verify(builder, times(1)).addDefaultInterceptors();
        assertEquals(profiles, builder.getProfiles(), "Duplicate profile names should be stored as‑is");
    }

    @Test
    void withProfiles_basic_listContainingNull() {
        // given
        List<String> profiles = List.of("stage", null, "qa");
        // when
        SmallRyeConfigBuilder returned = builder.withProfiles(profiles);
        // then
        assertSame(builder, returned);
        verify(builder, times(1)).addDefaultInterceptors();
        assertEquals(profiles, builder.getProfiles(), "List containing a null element should be stored unchanged");
    }

    @Test
    void withProfiles_basic_multipleInvocationsAccumulate() {
        // first call
        builder.withProfiles(List.of("dev"));
        // second call
        SmallRyeConfigBuilder returned = builder.withProfiles(List.of("first"));
        // then
        assertSame(builder, returned);
        verify(builder, times(2)).addDefaultInterceptors();
        List<String> expected = List.of("dev", "first");
        assertEquals(expected, builder.getProfiles(), "Profiles should accumulate across multiple calls");
    }

    @Test
    void withProfiles_unmodifiableList() {
        // given an unmodifiable source list
        List<String> profiles = Collections.unmodifiableList(Arrays.asList("alpha", "beta"));
        // when
        SmallRyeConfigBuilder returned = builder.withProfiles(profiles);
        // then
        assertSame(builder, returned);
        verify(builder, times(1)).addDefaultInterceptors();
        assertEquals(List.of("alpha", "beta"), builder.getProfiles(), "Elements of an unmodifiable list must be copied correctly");
    }

    @Test
    void withProfiles_largeNumberOfProfiles() {
        // generate 1000 distinct profile names
        List<String> profiles = IntStream.range(0, 1000).mapToObj(i -> "profile" + i).collect(Collectors.toList());
        // when
        SmallRyeConfigBuilder returned = builder.withProfiles(profiles);
        // then
        assertSame(builder, returned);
        verify(builder, times(1)).addDefaultInterceptors();
        assertEquals(1000, builder.getProfiles().size(), "Builder should contain exactly 1000 profiles");
        assertEquals(profiles, builder.getProfiles(), "All generated profile names must be present in order");
    }

    @Test
    void withProfiles_originalListMutationDoesNotAffectBuilder() {
        // mutable list passed to the method
        List<String> mutable = new ArrayList<>(Arrays.asList("one", "two"));
        builder.withProfiles(mutable);
        // mutate the original list after the call
        mutable.add("three");
        // the builder must retain the original snapshot
        assertEquals(List.of("one", "two"), builder.getProfiles(), "Subsequent modifications of the argument list must not affect the builder");
        verify(builder, times(1)).addDefaultInterceptors();
    }

    @Test
    void withProfiles_emptyStringProfileName() {
        List<String> profiles = List.of("");
        SmallRyeConfigBuilder returned = builder.withProfiles(profiles);
        assertSame(builder, returned);
        verify(builder, times(1)).addDefaultInterceptors();
        assertEquals(profiles, builder.getProfiles(), "An empty string should be accepted as a profile name");
    }

    @Test
    void withProfiles_duplicateNullEntries() {
        List<String> profiles = Arrays.asList(null, null);
        SmallRyeConfigBuilder returned = builder.withProfiles(profiles);
        assertSame(builder, returned);
        verify(builder, times(1)).addDefaultInterceptors();
        assertEquals(profiles, builder.getProfiles(), "Multiple null entries must be stored preserving order");
    }

    @Test
    void withProfiles_whitespaceOnlyNames() {
        List<String> profiles = List.of(" ", "\t");
        SmallRyeConfigBuilder returned = builder.withProfiles(profiles);
        assertSame(builder, returned);
        verify(builder, times(1)).addDefaultInterceptors();
        assertEquals(profiles, builder.getProfiles(), "Whitespace‑only strings should be treated like any other profile name");
    }

    @Test
    void withProfiles_selfReferenceDuplicatesEntries() {
        // Populate the builder with an initial list
        builder.withProfiles(List.of("a", "b"));
        // Capture the current internal list reference
        List<String> selfReference = builder.getProfiles();
        // Call withProfiles using the same list reference
        SmallRyeConfigBuilder returned = builder.withProfiles(selfReference);
        // then
        assertSame(builder, returned);
        // Two invocations of withProfiles -> two calls to addDefaultInterceptors()
        verify(builder, times(2)).addDefaultInterceptors();
        // Expected result: original entries duplicated
        List<String> expected = List.of("a", "b", "a", "b");
        assertEquals(expected, builder.getProfiles(), "Calling withProfiles with its own list should duplicate the entries safely");
    }
}
