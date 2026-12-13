package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config.SmallRyeConfigFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Iterator;
import java.util.ServiceLoader;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#getFactoryFor(ClassLoader, boolean)}.
 */
public class SmallRyeConfigProviderResolver_getFactoryFor_3_SBTest {

    @Test
    public void testGetFactoryFor() {
        // --------------------------------------------------------------------
        // Scenario 1: ServiceLoader finds a custom factory implementation.
        // --------------------------------------------------------------------
        SmallRyeConfigFactory customFactory = Mockito.mock(SmallRyeConfigFactory.class);
        Iterator<SmallRyeConfigFactory> iteratorWithFactory = Collections.singleton(customFactory).iterator();

        // Use the real class‑loader that will be passed to the resolver.
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        // Mock the static ServiceLoader.load method to return a ServiceLoader whose iterator yields the custom factory.
        try (MockedStatic<ServiceLoader> mocked = Mockito.mockStatic(ServiceLoader.class)) {
            ServiceLoader<SmallRyeConfigFactory> mockedLoader = Mockito.mock(ServiceLoader.class);
            Mockito.when(mockedLoader.iterator()).thenReturn(iteratorWithFactory);
            mocked.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, cl))
                  .thenReturn(mockedLoader);

            SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

            SmallRyeConfigFactory result = resolver.getFactoryFor(cl, true);
            assertSame("When a factory is present the resolver must return it", customFactory, result);
        }

        // --------------------------------------------------------------------
        // Scenario 2: ServiceLoader finds no factories, default should be returned.
        // --------------------------------------------------------------------
        Iterator<SmallRyeConfigFactory> emptyIterator = Collections.emptyIterator();

        // Re‑use the same class‑loader for the second scenario.
        try (MockedStatic<ServiceLoader> mocked = Mockito.mockStatic(ServiceLoader.class)) {
            ServiceLoader<SmallRyeConfigFactory> mockedLoader = Mockito.mock(ServiceLoader.class);
            Mockito.when(mockedLoader.iterator()).thenReturn(emptyIterator);
            mocked.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, cl))
                  .thenReturn(mockedLoader);

            SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

            SmallRyeConfigFactory result = resolver.getFactoryFor(cl, true);
            assertSame("When no factory is found the resolver must return the default instance",
                       SmallRyeConfigFactory.Default.INSTANCE, result);
        }
    }
}
