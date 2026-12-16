import java.io.*;
import java.lang.invoke.MethodHandles;
import java.nio.file.*;
import java.util.*;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

// XECUTE while the program runs: Translator turns the M text into Java, the JDK compiler builds it, then it runs
public class MXec {
    static final Map<String, Class<?>> cache = new HashMap<>();
    static int counter = 0;

    public static void run(String text) {
        if (text == null || text.isBlank()) return;
        Class<?> c = cache.get(text);
        if (c == null) {
            c = build(text);
            cache.put(text, c);
        }
        try {
            c.getMethod("run").invoke(null);
        } catch (java.lang.reflect.InvocationTargetException e) {
            Throwable t = e.getCause();
            if (t instanceof RuntimeException re) throw re;
            if (t instanceof Error er) throw er;
            throw new IllegalStateException("<XECUTE> " + t);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("<XECUTE> cannot start the compiled text: " + e);
        }
    }

    static Class<?> build(String text) {
        String cls = "X_" + (++counter);
        String src = Translator.xecuteSource(cls, text);
        if (src == null) throw new IllegalStateException("<NOTTRANSLATED> XECUTE text not supported yet: " + text);
        JavaCompiler jc = ToolProvider.getSystemJavaCompiler();
        if (jc == null) throw new IllegalStateException("<XECUTE> no Java compiler here (this needs a JDK)");
        Path dir = null;
        try {
            dir = Files.createTempDirectory("mxec");
            Path file = dir.resolve(cls + ".java");
            Files.writeString(file, src);
            ByteArrayOutputStream err = new ByteArrayOutputStream();
            int rc = jc.run(null, null, err, "-proc:none", "-implicit:none",
                "-sourcepath", Path.of("").toAbsolutePath().toString(), "-d", dir.toString(), file.toString());
            if (rc != 0) throw new IllegalStateException("<XECUTE> the translated text did not compile: " + text + "\n" + err);
            byte[] bytes = Files.readAllBytes(dir.resolve(cls + ".class"));
            return MethodHandles.lookup().defineClass(bytes);
        } catch (IOException | IllegalAccessException e) {
            throw new IllegalStateException("<XECUTE> " + e);
        } finally {
            if (dir != null) {
                try (var walk = Files.walk(dir)) {
                    walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
                } catch (IOException ignored) { }
            }
        }
    }
}