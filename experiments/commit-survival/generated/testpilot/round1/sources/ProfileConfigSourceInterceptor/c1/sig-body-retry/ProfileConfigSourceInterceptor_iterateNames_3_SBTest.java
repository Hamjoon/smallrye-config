package io.smallrye.config;

import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;

public class ProfileConfigSourceInterceptor_iterateNames_3_SBTest {

    @Test
    public void testIterateNames() {
        // ---- Arrange ---------------------------------------------------------
        // Mock the ConfigSourceInterceptorContext to return a known iterator of names
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        List<String> originalNames = Arrays.asList("alpha", "beta", "gamma");
        Mockito.when(context.iterateNames()).thenReturn(originalNames.iterator());

        // The interceptor requires a list of active profiles in its constructor.
        // For this test the actual value is irrelevant because we stub the
        // protected activeName method, so we can pass an empty list.
        ProfileConfigSourceInterceptor interceptor =
                Mockito.spy(new ProfileConfigSourceInterceptor(Collections.emptyList()));

        // Stub activeName to prepend "active-" to each incoming name.
        // This mimics the transformation that the real method would perform.
        Mockito.doAnswer(invocation -> {
            String name = invocation.getArgument(0);
            // second argument is the Set<String> profiles – we ignore it for the stub
            return "active-" + name;
        }).when(interceptor).activeName(anyString(), Mockito.<Set<String>>anySet());

        // ---- Act -------------------------------------------------------------
        Iterator<String> resultIterator = interceptor.iterateNames(context);

        // Collect the iterator contents into a Set for easy verification
        Set<String> resultSet = new HashSet<>();
        resultIterator.forEachRemaining(resultSet::add);

        // ---- Assert -----------------------------------------------------------
        // The expected set contains the transformed names, one for each original name
        Set<String> expected = new HashSet<>(Arrays.asList(
                "active-alpha",
                "active-beta",
                "active-gamma"
        ));

        assertEquals("The iterator should return the transformed names", expected, resultSet);

        // Verify that the context's iterateNames method was called exactly once
        Mockito.verify(context, Mockito.times(1)).iterateNames();

        // Verify that activeName was called for each original name (profiles argument can be any Set)
        for (String name : originalNames) {
            Mockito.verify(interceptor, Mockito.times(1)).activeName(eq(name), Mockito.<Set<String>>anySet());
        }
    }
}
