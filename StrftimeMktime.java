public class StrftimeMktime {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: SET e=$&posix.gmtime(951782400,.s,.n,.h,.d,.o,.y,.w,.j,.z)
            loc.set("e", Posix.call(loc, "gmtime", "951782400", loc.ref("s"), loc.ref("n"), loc.ref("h"), loc.ref("d"), loc.ref("o"), loc.ref("y"), loc.ref("w"), loc.ref("j"), loc.ref("z")));
            // M line 2: SET fmt="%A, %d %B %Y %H:%M:%S (day %j)"
            loc.set("fmt", "%A, %d %B %Y %H:%M:%S (day %j)");
            // M line 3: SET e=$&posix.strftime(.fmt,s,n,h,d,o,y,w,j,z,.out)
            loc.set("e", Posix.call(loc, "strftime", loc.ref("fmt"), loc.get("s"), loc.get("n"), loc.get("h"), loc.get("d"), loc.get("o"), loc.get("y"), loc.get("w"), loc.get("j"), loc.get("z"), loc.ref("out")));
            // M line 4: WRITE out,!
            System.out.print(loc.get("out"));
            System.out.println();
            // M line 5: SET f2="%a %b %e %y|%I:%M:%S %p|%j|%F %T|%D|%R|%%"
            loc.set("f2", "%a %b %e %y|%I:%M:%S %p|%j|%F %T|%D|%R|%%");
            // M line 6: SET e=$&posix.strftime(.f2,7,5,13,3,0,124,3,2,0,.out2)
            loc.set("e", Posix.call(loc, "strftime", loc.ref("f2"), "7", "5", "13", "3", "0", "124", "3", "2", "0", loc.ref("out2")));
            // M line 7: WRITE out2,!
            System.out.print(loc.get("out2"));
            System.out.println();
            // M line 8: SET t=$&posix.mktime(0,0,0,1,0,100,0,0,0)
            loc.set("t", Posix.call(loc, "mktime", "0", "0", "0", "1", "0", "100", "0", "0", "0"));
            // M line 9: SET e=$&posix.localtime(t,.s5,.n5,.h5,.d5,.o5,.y5,.w5,.j5,.z5)
            loc.set("e", Posix.call(loc, "localtime", loc.get("t"), loc.ref("s5"), loc.ref("n5"), loc.ref("h5"), loc.ref("d5"), loc.ref("o5"), loc.ref("y5"), loc.ref("w5"), loc.ref("j5"), loc.ref("z5")));
            // M line 10: WRITE y5+1900,"-",o5+1,"-",d5," ",h5,":",n5,":",s5,!
            System.out.print(MValue.add(loc.get("y5"), "1900"));
            System.out.print("-");
            System.out.print(MValue.add(loc.get("o5"), "1"));
            System.out.print("-");
            System.out.print(loc.get("d5"));
            System.out.print(" ");
            System.out.print(loc.get("h5"));
            System.out.print(":");
            System.out.print(loc.get("n5"));
            System.out.print(":");
            System.out.print(loc.get("s5"));
            System.out.println();
            // M line 11: SET t2=$&posix.mktime(0,0,0,32,0,100,0,0,0)
            loc.set("t2", Posix.call(loc, "mktime", "0", "0", "0", "32", "0", "100", "0", "0", "0"));
            // M line 12: SET e=$&posix.localtime(t2,.s6,.n6,.h6,.d6,.o6,.y6,.w6,.j6,.z6)
            loc.set("e", Posix.call(loc, "localtime", loc.get("t2"), loc.ref("s6"), loc.ref("n6"), loc.ref("h6"), loc.ref("d6"), loc.ref("o6"), loc.ref("y6"), loc.ref("w6"), loc.ref("j6"), loc.ref("z6")));
            // M line 13: WRITE o6+1,"-",d6,!
            System.out.print(MValue.add(loc.get("o6"), "1"));
            System.out.print("-");
            System.out.print(loc.get("d6"));
            System.out.println();
            // M line 14: SET fb="%Q"
            loc.set("fb", "%Q");
            // M line 15: SET e=$&posix.strftime(.fb,0,0,0,1,0,100,0,0,0,.bad)
            loc.set("e", Posix.call(loc, "strftime", loc.ref("fb"), "0", "0", "0", "1", "0", "100", "0", "0", "0", loc.ref("bad")));
            // M line 16: WRITE "not reached",!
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
