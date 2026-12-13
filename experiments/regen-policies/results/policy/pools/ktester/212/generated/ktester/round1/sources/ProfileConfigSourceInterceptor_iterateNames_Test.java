package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link ProfileConfigSourceInterceptor#iterateNames(ConfigSourceInterceptorContext)}.
 *
 * The tests verify that the iterator returned by {@code iterateNames} delegates to the
 * {@link ConfigSourceInterceptorContext#iterateNames()} iterator and transforms each name
 * using {@link ProfileConfigSourceInterceptor#activeName(String, List)} with the
 * interceptor's configured profiles.
 */
@ExtendWith(MockitoExtension.class)
class ProfileConfigSourceInterceptor_iterateNames_Test{

    @Mock
    ConfigSourceInterceptorContext context;

    private AutoCloseable mocks;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources required for these tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (required when not using the @ExtendWith(MockitoExtension) on fields only)
        mocks = org.mockito.MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the Mockito session to avoid leakage between tests.
        mocks.close();
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up.
    }

    /**
     * Verify that the iterator returned by {@code iterateNames} correctly transforms each
     * name using the configured profile list.
     */
    @Test
    void shouldTransformNamesAccordingToProfiles() {
        // GIVEN – an interceptor with a single profile "prod"
        List<String> profiles = List.of("prod");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(profiles);

        // underlying iterator returns a mixture of profiled and unprofiled property names
        List<String> rawNames = List.of("%prod.my.prop", "my.prop", "%dev.other.prop");
        Iterator<String> rawIterator = rawNames.iterator();

        when(context.iterateNames()).thenReturn(rawIterator);

        // WHEN – we obtain the iterator from the interceptor
        Iterator<String> resultIterator = interceptor.iterateNames(context);

        // THEN – each element must be the result of activeName(original, profiles)
        List<String> expected = new ArrayList<>();
        for (String name : rawNames) {
            expected.add(ProfileConfigSourceInterceptor.activeName(name, profiles));
        }

        List<String> actual = new ArrayList<>();
        while (resultIterator.hasNext()) {
            actual.add(resultIterator.next());
        }

        assertEquals(expected, actual, "Transformed names do not match expected values");
        verify(context, times(1)).iterateNames();
    }

    /**
     * When no profiles are configured the interceptor must return the original names
     * unchanged.
     */
    @Test
    void shouldReturnOriginalNamesWhenNoProfiles() {
        // GIVEN – interceptor with an empty profile list
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.emptyList());

        List<String> rawNames = List.of("%prod.my.prop", "plain.prop");
        when(context.iterateNames()).thenReturn(rawNames.iterator());

        // WHEN
        Iterator<String> it = interceptor.iterateNames(context);

        // THEN
        List<String> actual = new ArrayList<>();
        it.forEachRemaining(actual::add);

        // With no profiles the static helper returns the name unchanged
        List<String> expected = new ArrayList<>();
        for (String n : rawNames) {
            expected.add(ProfileConfigSourceInterceptor.activeName(n, Collections.emptyList()));
        }

        assertEquals(expected, actual);
        verify(context, times(1)).iterateNames();
    }

    /**
     * The iterator must correctly report {@code hasNext()} when the underlying iterator is empty.
     */
    @Test
    void shouldHandleEmptyUnderlyingIterator() {
        // GIVEN – any interceptor (profiles irrelevant for an empty iterator)
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("any"));

        when(context.iterateNames()).thenReturn(Collections.emptyIterator());

        // WHEN
        Iterator<String> it = interceptor.iterateNames(context);

        // THEN
        assertFalse(it.hasNext(), "Iterator should report no elements");
        verify(context, times(1)).iterateNames();
    }
}