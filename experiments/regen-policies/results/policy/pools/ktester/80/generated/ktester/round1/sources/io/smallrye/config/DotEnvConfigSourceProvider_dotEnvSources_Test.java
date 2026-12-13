import static io.smallrye.config.DotEnvConfigSourceProvider.dotEnvSources;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.Enumeration;
import java.util.List;
import java.util.Properties;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DotEnvConfigSourceProvider_dotEnvSources_Test {

    class LocalSecurityThrowingClassLoader extends ClassLoader {

        @Override
        public Enumeration<URL> getResources(String name) throws IOException {
            throw new SecurityException("Access to resources denied");
        }
    }

    /**
     * Helper class loader that throws a {@link SecurityException} when trying to
     * enumerate resources. Used in one of the tests.
     */
    class SecurityThrowingClassLoader extends ClassLoader {

        @Override
        public Enumeration<URL> getResources(String name) throws IOException {
            throw new SecurityException("Access to resources denied");
        }
    }

    /**
     * Verify that a {@code .env} file that is reachable through the supplied
     * {@link ClassLoader} is turned into a {@link ConfigSource} with the correct
     * values and ordinal (295, as defined by {@code DotEnvConfigSourceProvider}).
     */
    @Test
    void dotEnvSources_withClassLoaderLoadsEnvFile(@TempDir Path tempDir) throws Exception {
        // given: a temporary .env file containing a single property
        Properties env = new Properties();
        env.setProperty("MY_PROP", "1234");
        try (FileOutputStream out = new FileOutputStream(tempDir.resolve(".env").toFile())) {
            env.store(out, null);
        }
        // Create a ClassLoader that points to the temporary directory
        URL[] urls = new URL[] { tempDir.toUri().toURL() };
        try (URLClassLoader cl = new URLClassLoader(urls, getClass().getClassLoader())) {
            // when: the static helper is invoked
            List<ConfigSource> sources = dotEnvSources(cl);
            // then: we obtain exactly one DotEnv config source with the expected data
            assertFalse(sources.isEmpty(), "The list of ConfigSources must not be empty");
            ConfigSource envSource = sources.stream().filter(cs -> cs.getName().endsWith(".env]")).findFirst().orElseThrow(() -> new AssertionError("Expected a .env ConfigSource not found"));
            // The provider normalises keys (upper‑case + '_' → lower‑case + '.')
            assertEquals("1234", envSource.getValue("my.prop"));
            assertEquals("1234", envSource.getValue("MY_PROP"));
            assertEquals(295, envSource.getOrdinal(), "The ordinal for a .env source must be 295 as defined by the provider");
        }
    }

    /**
     * Verify that when no {@code .env} file is present the method returns an
     * empty list and does **not** throw an exception (the default behaviour is
     * to ignore missing files).
     */
    @Test
    void dotEnvSources_withoutEnvFileReturnsEmpty(@TempDir Path emptyDir) throws Exception {
        // given: an empty directory and a ClassLoader that points to it
        URL[] urls = new URL[] { emptyDir.toUri().toURL() };
        try (URLClassLoader cl = new URLClassLoader(urls, getClass().getClassLoader())) {
            // when: the static helper is invoked
            List<ConfigSource> sources = dotEnvSources(cl);
            // then: the result must be empty (no .env file found)
            assertTrue(sources.isEmpty(), "When no .env file exists the provider should return an empty list");
        }
    }

    /**
     * Edge case: passing a {@code null} {@link ClassLoader} must result in a
     * {@link NullPointerException}. The provider does not accept a null argument
     * because it needs a class loader to locate resources.
     */
    @Test
    void dotEnvSources_nullClassLoader_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> dotEnvSources(null), "Calling dotEnvSources with a null ClassLoader should throw NullPointerException");
    }

    /**
     * Edge case: if the supplied {@link ClassLoader} throws a {@link SecurityException}
     * while trying to enumerate resources, the exception should be propagated to the
     * caller. This simulates a security manager restricting resource access.
     */
    @Test
    void dotEnvSources_securityExceptionDuringLoading_propagatesException() {
        // Use the inner SecurityThrowingClassLoader defined above
        ClassLoader throwingCl = new SecurityThrowingClassLoader();
        assertThrows(SecurityException.class, () -> dotEnvSources(throwingCl), "A SecurityException thrown by the ClassLoader should be propagated");
    }
}
