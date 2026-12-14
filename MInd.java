// runtime support for @name and @name@(subscripts): the variable whose name is held in text
public class MInd {
    // ^name lives in the globals, anything else in the locals
    public static MTree store(String name) {
        return name.startsWith("^") ? MStore.db : MStore.loc;
    }

    // key text for a name given as text, with extra subscripts added on the end
    public static String key(String name, String... subs) {
        if (name == null || name.isEmpty()) {
            throw new IllegalStateException("<INDEXTRA> an empty name was used with @");
        }
        java.util.List<String> p = MTree.parts(name);
        for (String s : subs) p.add(MTree.q(s));
        return MTree.rebuild(p);
    }
}