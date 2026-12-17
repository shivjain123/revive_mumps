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
        run(text, null);
    }

    // owner: the class of the routine that runs the text, so the text can call that routine's labels
    public static void run(String text, Class<?> owner) {
        if (text == null || text.isBlank()) return;
        String ck = (owner == null ? "" : owner.getName()) + "|" + text;
        Class<?> c = cache.get(ck);
        if (c == null) {
            c = build(text, owner);
            cache.put(ck, c);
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

    // the owner's labels and their parameter counts (the _NPAR table of a generated class); empty if there is none
    @SuppressWarnings("unchecked")
    static Map<String, Integer> labelsOf(Class<?> owner) {
        if (owner == null) return new HashMap<>();
        try {
            var f = owner.getDeclaredField("_NPAR");
            f.setAccessible(true);
            return (Map<String, Integer>) f.get(null);
        } catch (ReflectiveOperationException e) {
            return new HashMap<>();
        }
    }

    static Class<?> build(String text, Class<?> owner) {
        String cls = "X_" + (++counter);
        String src = Translator.xecuteSourceFor(cls, text, owner == null ? "" : owner.getName(), labelsOf(owner));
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
