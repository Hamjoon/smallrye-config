package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config.SmallRyeConfigFactory;
import java.util.Iterator;
import java.util.ServiceLoader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.MockedStatic;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#getFactoryFor(ClassLoader, boolean)}.
 */
public class SmallRyeConfigProviderResolver_getFactoryFor_3_SBTest {

    @Test
    public void testGetFactoryFor() {
        // -----------------------------------------------------------------
        // Arrange – mock the ServiceLoader to return a known factory instance
        // -----------------------------------------------------------------
        SmallRyeConfigFactory mockFactory = Mockito.mock(SmallRyeConfigFactory.class);
        @SuppressWarnings("unchecked")
        ServiceLoader<SmallRyeConfigFactory> mockServiceLoader = (ServiceLoader<SmallRyeConfigFactory>) Mockito.mock(ServiceLoader.class);
        @SuppressWarnings("unchecked")
        Iterator<SmallRyeConfigFactory> mockIterator = (Iterator<SmallRyeConfigFactory>) Mockito.mock(Iterator.class);

        Mockito.when(mockServiceLoader.iterator()).thenReturn(mockIterator);
        Mockito.when(mockIterator.hasNext()).thenReturn(true);
        Mockito.when(mockIterator.next()).thenReturn(mockFactory);

        // Mock the static ServiceLoader.load method
        try (MockedStatic<ServiceLoader> mocked = Mockito.mockStatic(ServiceLoader.class)) {
            mocked.when(() -> ServiceLoader.load(SmallRyeConfigFactory.class, Mockito.any(ClassLoader.class)))
                  .thenReturn(mockServiceLoader);

            // -------------------------------------------------------------
            // Arrange – install a non‑null SecurityManager to trigger the
            // privileged branch when privileged == false
            // -------------------------------------------------------------
            SecurityManager originalSm = System.getSecurityManager();
            SecurityManager testSm = new SecurityManager() {
                // No overrides – just a non‑null instance
            };
            System.setSecurityManager(testSm);
            try {
                ClassLoader cl = Thread.currentThread().getContextClassLoader();

                // ---------------------------------------------------------
                // Act – call with privileged = false (should go through
                // AccessController.doPrivileged and then delegate to the
                // privileged path)
                // ---------------------------------------------------------
                SmallRyeConfigFactory resultNonPriv = SmallRyeConfigProviderResolver.INSTANCE
                        .getFactoryFor(cl, false);
                // ---------------------------------------------------------
                // Assert – we receive the mock factory from the ServiceLoader
                // ---------------------------------------------------------
                assertSame("Factory returned for non‑privileged call should be the mock",
                        mockFactory, resultNonPriv);

                // ---------------------------------------------------------
                // Act – call directly with privileged = true (bypasses the
                // SecurityManager check)
                // ---------------------------------------------------------
                SmallRyeConfigFactory resultPriv = SmallRyeConfigProviderResolver.INSTANCE
                        .getFactoryFor(cl, true);
                // ---------------------------------------------------------
                // Assert – same mock factory is returned
                // ---------------------------------------------------------
                assertSame("Factory returned for privileged call should be the mock",
                        mockFactory, resultPriv);
            } finally {
                // Restore original SecurityManager to avoid side effects
                System.setSecurityManager(originalSm);
            }
        }
    }
}
