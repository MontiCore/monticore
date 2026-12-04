/* (c) https://github.com/MontiCore/monticore */
package de.monticore;

import de.monticore.gradle.common.AToolAction;
import org.gradle.api.GradleException;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Invokes a MontiTrans TFGenTool (see {@link MontiTransExec}) via its {@code gradleMain} method.
 * <p>
 * The TFGenTool is loaded by a classloader, which only contains the classpath of the tool.
 * The classpath of this Gradle plugin is not added (in contrast to the isolated work queue
 * of the MontiCore generator), as it contains another version of MontiCore (e.g., the runtime
 * with the templates of the transformation generator), which would result in ambiguities.
 * <p>
 * Loading the MontiCore Mill classes is slow, thus the classloaders are cached within
 * the Gradle daemon and reused for all rules and tasks using the same TFGenTool and classpath.
 * As the TFGenTools use static state (e.g., the Mills and the Log), the invocations of
 * a cached TFGenTool are executed sequentially.
 */
public abstract class MontiTransToolAction extends AToolAction {

  /**
   * Maximum number of cached TFGenTool classloaders. Evicted classloaders are closed,
   * which releases the file handles on their classpath (e.g., to the jars of a previous build).
   */
  protected static final int MAX_CACHED_CLASSLOADERS = 4;

  protected static final Map<String, LoadedTFGenTool> cache =
      new LinkedHashMap<>(MAX_CACHED_CLASSLOADERS, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, LoadedTFGenTool> eldest) {
          if (size() > MAX_CACHED_CLASSLOADERS) {
            eldest.getValue().close();
            return true;
          }
          return false;
        }
      };

  @Override
  protected void doRun(String[] args) {
    run(getParameters().getMainClass().get(), getParameters().getExtraClasspathElements().getFiles(), args);
  }

  /**
   * Invokes the TFGenTool with the given arguments.
   * Fails, if the tool throws an exception or logs an error.
   *
   * @param tfGenTool the qualified name of the TFGenTool class
   * @param classPath the classpath of the TFGenTool
   * @param args      the arguments for the TFGenTool
   */
  public static void run(String tfGenTool, Collection<File> classPath, String[] args) {
    LoadedTFGenTool tool = getOrLoad(tfGenTool, classPath);
    synchronized (tool) {
      tool.run(args);
    }
  }

  protected static LoadedTFGenTool getOrLoad(String tfGenTool, Collection<File> classPath) {
    String key = tfGenTool + "|" + fingerprint(classPath);
    synchronized (cache) {
      LoadedTFGenTool tool = cache.get(key);
      if (tool == null) {
        tool = load(tfGenTool, classPath);
        cache.put(key, tool);
      }
      return tool;
    }
  }

  protected static LoadedTFGenTool load(String tfGenTool, Collection<File> classPath) {
    URL[] urls = classPath.stream().map(f -> {
      try {
        return f.toURI().toURL();
      }
      catch (MalformedURLException e) {
        throw new GradleException("Invalid classpath element " + f, e);
      }
    }).toArray(URL[]::new);

    // The platform classloader provides the JDK modules, but no classes of Gradle or this plugin
    URLClassLoader classLoader = new URLClassLoader(urls, ClassLoader.getPlatformClassLoader());
    try {
      Method gradleMain = classLoader.loadClass(tfGenTool).getMethod("gradleMain", String[].class);
      return new LoadedTFGenTool(classLoader, gradleMain);
    }
    catch (ClassNotFoundException e) {
      LoadedTFGenTool.close(classLoader);
      throw new GradleException("Unable to load the TFGenTool " + tfGenTool + " from " + classPath, e);
    }
    catch (NoSuchMethodException e) {
      LoadedTFGenTool.close(classLoader);
      throw new GradleException("The TFGenTool " + tfGenTool + " does not provide a gradleMain method. "
          + "Please regenerate it with the current version of MontiCore.", e);
    }
  }

  /**
   * Returns a fingerprint of the classpath based on the paths, sizes, and modification times of its files.
   * In contrast to hashing the contents of the files, this is cheap enough to be computed for every rule.
   */
  protected static String fingerprint(Collection<File> classPath) {
    long result = 17;
    for (File f : classPath) {
      result = 31 * result + f.getAbsolutePath().hashCode();
      if (f.isDirectory()) {
        try (Stream<Path> files = Files.walk(f.toPath())) {
          for (Path p : (Iterable<Path>) files.filter(Files::isRegularFile).sorted()::iterator) {
            result = 31 * result + fingerprint(p);
          }
        }
        catch (IOException e) {
          throw new UncheckedIOException(e);
        }
      } else if (f.isFile()) {
        result = 31 * result + fingerprint(f.toPath());
      }
    }
    return Long.toHexString(result);
  }

  protected static long fingerprint(Path file) {
    File f = file.toFile();
    return Objects.hash(file.toString(), f.length(), f.lastModified());
  }

  /**
   * A TFGenTool loaded within its own classloader.
   */
  protected static class LoadedTFGenTool {

    protected static final String LOG = "de.se_rwth.commons.logging.Log";

    protected final URLClassLoader classLoader;

    protected final Method gradleMain;

    protected LoadedTFGenTool(URLClassLoader classLoader, Method gradleMain) {
      this.classLoader = classLoader;
      this.gradleMain = gradleMain;
    }

    /**
     * Invokes the gradleMain method of the TFGenTool.
     * Fails, if the tool throws an exception or logs an error
     * (otherwise, Gradle would consider the erroneous outputs to be up-to-date).
     */
    protected void run(String[] args) {
      Thread thread = Thread.currentThread();
      ClassLoader contextClassLoader = thread.getContextClassLoader();
      thread.setContextClassLoader(classLoader);
      try {
        initLog();
        long errorsBefore = getErrorCount();
        try {
          gradleMain.invoke(null, (Object) args);
        }
        catch (InvocationTargetException e) {
          sneakyThrow(e.getCause());
        }
        catch (IllegalAccessException e) {
          throw new GradleException("Unable to invoke the TFGenTool for " + getInput(args), e);
        }
        if (getErrorCount() > errorsBefore) {
          throw new GradleException("The TFGenTool reported errors for " + getInput(args));
        }
      }
      finally {
        thread.setContextClassLoader(contextClassLoader);
      }
    }

    /**
     * (Re-)Initializes the Log of the tool. Fail quick is disabled, as the default error hook
     * of the Log would exit the JVM (i.e., the Gradle daemon).
     * Errors are detected via the error count instead.
     */
    protected void initLog() {
      try {
        Class<?> log = classLoader.loadClass(LOG);
        log.getMethod("init").invoke(null);
        log.getMethod("enableFailQuick", boolean.class).invoke(null, false);
      }
      catch (ReflectiveOperationException ignored) {
        // the tool does not use the (full) Log
      }
    }

    /**
     * @return the error count of the tool's Log, or 0 if the tool does not use it
     */
    protected long getErrorCount() {
      try {
        return (long) classLoader.loadClass(LOG).getMethod("getErrorCount").invoke(null);
      }
      catch (ReflectiveOperationException | ClassCastException e) {
        return 0;
      }
    }

    protected static String getInput(String[] args) {
      int i = List.of(args).indexOf("-i");
      return i >= 0 && i + 1 < args.length ? args[i + 1] : String.join(" ", args);
    }

    protected void close() {
      close(classLoader);
    }

    protected static void close(URLClassLoader classLoader) {
      try {
        classLoader.close();
      }
      catch (IOException ignored) {
        // the classloader is not used anymore
      }
    }

    @SuppressWarnings("unchecked")
    protected static <E extends Throwable> void sneakyThrow(Throwable e) throws E {
      throw (E) e;
    }
  }

}
