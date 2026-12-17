import java.util.*;

// $QLENGTH and $QSUBSCRIPT: they work on the text of a name like ^DPT(1,"x")
public class MName {
    public static String ql(String name) {
        return String.valueOf(MTree.parts(name.trim()).size() - 1);
    }

    public static String qs(String name, String n) {
        List<String> p = MTree.parts(name.trim());
        int i = MValue.toNumber(n).intValue();
        if (i == 0) return p.get(0);
        if (i < 0 || i >= p.size()) return "";
        return MTree.unq(p.get(i));
    }
}