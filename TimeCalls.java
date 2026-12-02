public class TimeCalls {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: SET e=$&posix.gmtime(0,.sec,.min,.hour,.mday,.mon,.year,.wday,.yday,.isdst)
            loc.set("e", Posix.call(loc, "gmtime", "0", loc.ref("sec"), loc.ref("min"), loc.ref("hour"), loc.ref("mday"), loc.ref("mon"), loc.ref("year"), loc.ref("wday"), loc.ref("yday"), loc.ref("isdst")));
            // M line 2: WRITE e," ",year," ",mon+1," ",mday," ",hour,":",min,":",sec," wday=",wday," yday=",yday," dst=",isdst,!
            System.out.print(loc.get("e"));
            System.out.print(" ");
            System.out.print(loc.get("year"));
            System.out.print(" ");
            System.out.print(MValue.add(loc.get("mon"), "1"));
            System.out.print(" ");
            System.out.print(loc.get("mday"));
            System.out.print(" ");
            System.out.print(loc.get("hour"));
            System.out.print(":");
            System.out.print(loc.get("min"));
            System.out.print(":");
            System.out.print(loc.get("sec"));
            System.out.print(" wday=");
            System.out.print(loc.get("wday"));
            System.out.print(" yday=");
            System.out.print(loc.get("yday"));
            System.out.print(" dst=");
            System.out.print(loc.get("isdst"));
            System.out.println();
            // M line 3: SET e=$&posix.gmtime(951782400,.s2,.n2,.h2,.d2,.o2,.y2,.w2,.j2,.z2)
            loc.set("e", Posix.call(loc, "gmtime", "951782400", loc.ref("s2"), loc.ref("n2"), loc.ref("h2"), loc.ref("d2"), loc.ref("o2"), loc.ref("y2"), loc.ref("w2"), loc.ref("j2"), loc.ref("z2")));
            // M line 4: WRITE y2+1900,"-",o2+1,"-",d2," wday=",w2," yday=",j2,!
            System.out.print(MValue.add(loc.get("y2"), "1900"));
            System.out.print("-");
            System.out.print(MValue.add(loc.get("o2"), "1"));
            System.out.print("-");
            System.out.print(loc.get("d2"));
            System.out.print(" wday=");
            System.out.print(loc.get("w2"));
            System.out.print(" yday=");
            System.out.print(loc.get("j2"));
            System.out.println();
            // M line 5: SET e=$&posix.gmtime(86399,.s3,.n3,.h3,.d3,.o3,.y3,.w3,.j3,.z3)
            loc.set("e", Posix.call(loc, "gmtime", "86399", loc.ref("s3"), loc.ref("n3"), loc.ref("h3"), loc.ref("d3"), loc.ref("o3"), loc.ref("y3"), loc.ref("w3"), loc.ref("j3"), loc.ref("z3")));
            // M line 6: WRITE h3,":",n3,":",s3,!
            System.out.print(loc.get("h3"));
            System.out.print(":");
            System.out.print(loc.get("n3"));
            System.out.print(":");
            System.out.print(loc.get("s3"));
            System.out.println();
            // M line 7: SET e=$&posix.localtime($&posix.time(),.s4,.n4,.h4,.d4,.o4,.y4,.w4,.j4,.z4)
            loc.set("e", Posix.call(loc, "localtime", Posix.call(loc, "time"), loc.ref("s4"), loc.ref("n4"), loc.ref("h4"), loc.ref("d4"), loc.ref("o4"), loc.ref("y4"), loc.ref("w4"), loc.ref("j4"), loc.ref("z4")));
            // M line 8: WRITE e," ",y4+1900>2025,!
            System.out.print(loc.get("e"));
            System.out.print(" ");
            System.out.print(MValue.gt(MValue.add(loc.get("y4"), "1900"), "2025"));
            System.out.println();
            // M line 9: SET e=$&posix.gmtime(0,.x)
            loc.set("e", Posix.call(loc, "gmtime", "0", loc.ref("x")));
            // M line 10: WRITE "not reached",!
            System.out.print("not reached");
            System.out.println();
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    public static void main(String[] args) {
        L__start(false);
    }
}
