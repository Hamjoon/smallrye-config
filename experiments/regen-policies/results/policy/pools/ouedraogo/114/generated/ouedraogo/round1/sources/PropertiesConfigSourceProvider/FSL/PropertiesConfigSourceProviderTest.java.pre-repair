package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProviderTest {

    /** Helper to write a simple *.properties file and return the file reference. */
    private File createTempPropertiesFile(String content) throws IOException {
        File temp = File.createTempFile("test", ".properties");
        temp.deleteOnExit();
        try (FileWriter writer = new FileWriter(temp)) {
            writer.write(content);
        }
        return temp;
    }

    /** Helper to read a private boolean field named “includeFileSystem”. */
    private boolean getIncludeFileSystem(PropertiesConfigSourceProvider provider) throws Exception {
        Field f = PropertiesConfigSourceProvider.class.getDeclaredField("includeFileSystem");
        f.setAccessible(true);
        return f.getBoolean(provider);
    }

    /** Helper to invoke a protected method via reflection. */
    private Object invokeProtected(Method method, Object instance, Object... args) throws Exception {
        method.setAccessible(true);
        return method.invoke(instance, args);
    }

    @Test
    public void testGetFileExtensions() throws Exception {
        // The method is protected; use reflection.
        Method m = PropertiesConfigSourceProvider.class.getDeclaredMethod("getFileExtensions");
        String[] exts = (String[]) invokeProtected(m, new PropertiesConfigSourceProvider("dummy", getClass().getClassLoader(), false));
        assertNotNull("File extensions array must not be null", exts);
        assertArrayEquals("Only one extension (properties) is expected", new String[]{"properties"}, exts);
    }

    @Test
    public void testResourceAndClassPathResourceFlags() throws Exception {
        PropertiesConfigSourceProvider resourceProvider = PropertiesConfigSourceProvider.resource("any", getClass().getClassLoader());
        PropertiesConfigSourceProvider classPathProvider = PropertiesConfigSourceProvider.classPathResource("any", getClass().getClassLoader());

        assertTrue("resource() must create a provider that includes the file‑system", getIncludeFileSystem(resourceProvider));
        assertFalse("classPathResource() must create a provider that does NOT include the file‑system", getIncludeFileSystem(classPathProvider));
    }

    @Test
    public void testTryFileSystemDisabledReturnsEmptyList() throws Exception {
        // Provider that does NOT include the file‑system.
        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.classPathResource("nonexistent", getClass().getClassLoader());

        Method tryFs = PropertiesConfigSourceProvider.class.getDeclaredMethod("tryFileSystem", URI.class, int.class);
        List<ConfigSource> result = (List<ConfigSource>) invokeProtected(tryFs, provider, new URI("file:///does/not/exist.properties"), 100);
        assertNotNull("Result list must never be null", result);
        assertTrue("When includeFileSystem is false, the list must be empty", result.isEmpty());
    }

    @Test
    public void testTryFileSystemEnabledLoadsFile() throws Exception {
        // Create a real properties file on the file‑system.
        File temp = createTempPropertiesFile("myKey=myValue");
        URI uri = temp.toURI();

        // Provider that includes the file‑system.
        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.resource(uri.getPath(), getClass().getClassLoader());

        Method tryFs = PropertiesConfigSourceProvider.class.getDeclaredMethod("tryFileSystem", URI.class, int.class);
        List<ConfigSource> result = (List<ConfigSource>) invokeProtected(tryFs, provider, uri, 100);

        assertNotNull("Result list must not be null", result);
        assertFalse("When includeFileSystem is true and the file exists, a ConfigSource must be returned", result.isEmpty());

        ConfigSource cs = result.get(0);
        assertTrue("Returned ConfigSource must be an instance of PropertiesConfigSource",
                cs.getClass().getSimpleName().equals("PropertiesConfigSource"));
    }

    @Test
    public void testLoadConfigSourceCreatesPropertiesConfigSource() throws Exception {
        File temp = createTempPropertiesFile("a=1");
        URL url = temp.toURI().toURL();

        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.resource("unused", getClass().getClassLoader());

        Method m = PropertiesConfigSourceProvider.class.getDeclaredMethod("loadConfigSource", URL.class, int.class);
        ConfigSource cs = (ConfigSource) invokeProtected(m, provider, url, 200);

        assertNotNull("loadConfigSource must return a non‑null ConfigSource", cs);
        assertEquals("The ConfigSource returned must be a PropertiesConfigSource",
                "PropertiesConfigSource", cs.getClass().getSimpleName());
    }

    @Test
    public void testGetConfigSourcesReflectsLoadedSources() throws Exception {
        // Create a temporary .properties file and point the provider to it.
        File temp = createTempPropertiesFile("x=y");
        String location = temp.getAbsolutePath(); // AbstractLocationConfigSourceLoader treats a plain path as a file‑system location.

        PropertiesConfigSourceProvider provider = new PropertiesConfigSourceProvider(location, getClass().getClassLoader(), true);
        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());

        assertNotNull("getConfigSources must never return null", sources);
        assertFalse("A valid properties file should result in at least one ConfigSource", sources.isEmpty());

        ConfigSource cs = sources.get(0);
        assertTrue("The loaded ConfigSource must be a PropertiesConfigSource",
                cs.getClass().getSimpleName().equals("PropertiesConfigSource"));
    }

    @Test
    public void testStaticConvenienceMethodsReturnConsistentLists() throws Exception {
        File temp = createTempPropertiesFile("k=v");
        String location = temp.getAbsolutePath();

        List<ConfigSource> viaResource = PropertiesConfigSourceProvider.propertiesSources(location, getClass().getClassLoader());
        List<ConfigSource> viaClassPath = PropertiesConfigSourceProvider.classPathSources(location, getClass().getClassLoader());

        // The “resource” variant includes the file‑system, therefore it must contain at least one source.
        assertNotNull(viaResource);
        assertFalse("propertiesSources() should contain the file‑system source", viaResource.isEmpty());

        // The “classPath” variant does NOT include the file‑system; because the location is a plain file path,
        // it will not be found on the class‑path, thus the list is expected to be empty.
        assertNotNull(viaClassPath);
        assertTrue("classPathSources() should be empty for a plain file‑system location", viaClassPath.isEmpty());
    }
}
