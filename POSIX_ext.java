public class POSIX_ext {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            return L_posix(_wv);   // M falls through to the next label
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_posix(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 39: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_strerror(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("e", _a0);
            // M line 46: q $s(e:$zm(e),1:"")
            return (MValue.truth(loc.get("e")) ? MValue.zmessage(loc.get("e")) : MValue.truth("1") ? "" : MValue.selectNone());
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_time(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 54: q $&posix.time()
            return Posix.call(loc, "time");
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_localtime(boolean _wv, String _a0, String _a1) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("n", _a0);
            loc.bindParam("t", _a1);
            // M line 57: n q,sec,min,hour,mday,mon,year,wday,yday,isdst
            loc.newVar("q");
            loc.newVar("sec");
            loc.newVar("min");
            loc.newVar("hour");
            loc.newVar("mday");
            loc.newVar("mon");
            loc.newVar("year");
            loc.newVar("wday");
            loc.newVar("yday");
            loc.newVar("isdst");
            // M line 58: k n
            loc.kill("n");
            // M line 59: s errno=$&posix.localtime($g(t,$$time),.sec,.min,.hour,.mday,.mon,.year,.wday,.yday,.isdst)
            loc.set("errno", Posix.call(loc, "localtime", loc.getOr("t", L_time(true)), loc.ref("sec"), loc.ref("min"), loc.ref("hour"), loc.ref("mday"), loc.ref("mon"), loc.ref("year"), loc.ref("wday"), loc.ref("yday"), loc.ref("isdst")));
            // M line 60: s:'errno n("sec")=sec,n("min")=min,n("hour")=hour,n("mday")=mday,n("mon")=mon,n("year")=year,n("wday")=wday,n("yday")=yday,n("isdst")=isdst
            if (MValue.truth(MValue.not(loc.get("errno")))) {
                loc.set(MTree.key("n", "sec"), loc.get("sec"));
                loc.set(MTree.key("n", "min"), loc.get("min"));
                loc.set(MTree.key("n", "hour"), loc.get("hour"));
                loc.set(MTree.key("n", "mday"), loc.get("mday"));
                loc.set(MTree.key("n", "mon"), loc.get("mon"));
                loc.set(MTree.key("n", "year"), loc.get("year"));
                loc.set(MTree.key("n", "wday"), loc.get("wday"));
                loc.set(MTree.key("n", "yday"), loc.get("yday"));
                loc.set(MTree.key("n", "isdst"), loc.get("isdst"));
            }
            // M line 61: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_gmtime(boolean _wv, String _a0, String _a1) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("n", _a0);
            loc.bindParam("t", _a1);
            // M line 64: n sec,min,hour,mday,mon,year,wday,yday,isdst
            loc.newVar("sec");
            loc.newVar("min");
            loc.newVar("hour");
            loc.newVar("mday");
            loc.newVar("mon");
            loc.newVar("year");
            loc.newVar("wday");
            loc.newVar("yday");
            loc.newVar("isdst");
            // M line 65: k n
            loc.kill("n");
            // M line 66: s errno=$&posix.gmtime($g(t,$$time),.sec,.min,.hour,.mday,.mon,.year,.wday,.yday,.isdst)
            loc.set("errno", Posix.call(loc, "gmtime", loc.getOr("t", L_time(true)), loc.ref("sec"), loc.ref("min"), loc.ref("hour"), loc.ref("mday"), loc.ref("mon"), loc.ref("year"), loc.ref("wday"), loc.ref("yday"), loc.ref("isdst")));
            // M line 67: s:'errno n("sec")=sec,n("min")=min,n("hour")=hour,n("mday")=mday,n("mon")=mon,n("year")=year,n("wday")=wday,n("yday")=yday,n("isdst")=isdst
            if (MValue.truth(MValue.not(loc.get("errno")))) {
                loc.set(MTree.key("n", "sec"), loc.get("sec"));
                loc.set(MTree.key("n", "min"), loc.get("min"));
                loc.set(MTree.key("n", "hour"), loc.get("hour"));
                loc.set(MTree.key("n", "mday"), loc.get("mday"));
                loc.set(MTree.key("n", "mon"), loc.get("mon"));
                loc.set(MTree.key("n", "year"), loc.get("year"));
                loc.set(MTree.key("n", "wday"), loc.get("wday"));
                loc.set(MTree.key("n", "yday"), loc.get("yday"));
                loc.set(MTree.key("n", "isdst"), loc.get("isdst"));
            }
            // M line 68: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_clktime(boolean _wv, String _a0, String _a1, String _a2) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("clkid", _a0);
            loc.bindParam("sec", _a1);
            loc.bindParam("nsec", _a2);
            // M line 75: s errno=$&posix.clockgettime(.clkid,.sec,.nsec)
            loc.set("errno", Posix.call(loc, "clockgettime", loc.ref("clkid"), loc.ref("sec"), loc.ref("nsec")));
            // M line 76: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_clkres(boolean _wv, String _a0, String _a1, String _a2) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("clkid", _a0);
            loc.bindParam("sec", _a1);
            loc.bindParam("nsec", _a2);
            // M line 80: s errno=$&posix.clockgetres(.clkid,.sec,.nsec)
            loc.set("errno", Posix.call(loc, "clockgetres", loc.ref("clkid"), loc.ref("sec"), loc.ref("nsec")));
            // M line 81: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_strftime(boolean _wv, String _a0, String _a1) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("fmt", _a0);
            loc.bindParam("n", _a1);
            // M line 87: n s
            loc.newVar("s");
            // M line 88: s errno=$&posix.strftime(.fmt,n("sec"),n("min"),n("hour"),n("mday"),n("mon"),n("year"),n("wday"),n("yday"),n("isdst"),.s)
            loc.set("errno", Posix.call(loc, "strftime", loc.ref("fmt"), loc.get(MTree.key("n", "sec")), loc.get(MTree.key("n", "min")), loc.get(MTree.key("n", "hour")), loc.get(MTree.key("n", "mday")), loc.get(MTree.key("n", "mon")), loc.get(MTree.key("n", "year")), loc.get(MTree.key("n", "wday")), loc.get(MTree.key("n", "yday")), loc.get(MTree.key("n", "isdst")), loc.ref("s")));
            // M line 89: q s
            return loc.get("s");
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_mktime(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("n", _a0);
            // M line 95: q $&posix.mktime(n("sec"),n("min"),n("hour"),n("mday"),n("mon"),n("year"),n("wday"),n("yday"),n("isdst"))
            return Posix.call(loc, "mktime", loc.get(MTree.key("n", "sec")), loc.get(MTree.key("n", "min")), loc.get(MTree.key("n", "hour")), loc.get(MTree.key("n", "mday")), loc.get(MTree.key("n", "mon")), loc.get(MTree.key("n", "year")), loc.get(MTree.key("n", "wday")), loc.get(MTree.key("n", "yday")), loc.get(MTree.key("n", "isdst")));
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_setenv(boolean _wv, String _a0, String _a1, String _a2) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("name", _a0);
            loc.bindParam("value", _a1);
            loc.bindParam("overwrite", _a2);
            // M line 102: d &posix.setenv(.name,.value,$g(overwrite,1))
            Posix.call(loc, "setenv", loc.ref("name"), loc.ref("value"), loc.getOr("overwrite", "1"));
            // M line 103: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_unsetenv(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("name", _a0);
            // M line 106: d &posix.unsetenv(.name)
            Posix.call(loc, "unsetenv", loc.ref("name"));
            // M line 107: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_times(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("n", _a0);
            // M line 113: n utime,stime,cutime,cstime
            loc.newVar("utime");
            loc.newVar("stime");
            loc.newVar("cutime");
            loc.newVar("cstime");
            // M line 114: k n
            loc.kill("n");
            // M line 115: s errno=$&posix.times(.utime,.stime,.cutime,.cstime)
            loc.set("errno", Posix.call(loc, "times", loc.ref("utime"), loc.ref("stime"), loc.ref("cutime"), loc.ref("cstime")));
            // M line 116: s:'errno n("utime")=utime,n("stime")=stime,n("cutime")=cutime,n("cstime")=cstime
            if (MValue.truth(MValue.not(loc.get("errno")))) {
                loc.set(MTree.key("n", "utime"), loc.get("utime"));
                loc.set(MTree.key("n", "stime"), loc.get("stime"));
                loc.set(MTree.key("n", "cutime"), loc.get("cutime"));
                loc.set(MTree.key("n", "cstime"), loc.get("cstime"));
            }
            // M line 117: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_sysinfo(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("n", _a0);
            // M line 120: k n
            loc.kill("n");
            // M line 121: n uptime,load1,load5,load15,totalram,freeram,sharedram,bufferram,totalswap,freeswap,procs,totalhigh,freehigh,unit
            loc.newVar("uptime");
            loc.newVar("load1");
            loc.newVar("load5");
            loc.newVar("load15");
            loc.newVar("totalram");
            loc.newVar("freeram");
            loc.newVar("sharedram");
            loc.newVar("bufferram");
            loc.newVar("totalswap");
            loc.newVar("freeswap");
            loc.newVar("procs");
            loc.newVar("totalhigh");
            loc.newVar("freehigh");
            loc.newVar("unit");
            // M line 122: s errno=$&posix.sysinfo(.uptime,.load1,.load5,.load15,.totalram,.freeram,.sharedram,.bufferram,.totalswap,.freeswap,.procs,.totalhigh,.freehigh,.unit)
            loc.set("errno", Posix.call(loc, "sysinfo", loc.ref("uptime"), loc.ref("load1"), loc.ref("load5"), loc.ref("load15"), loc.ref("totalram"), loc.ref("freeram"), loc.ref("sharedram"), loc.ref("bufferram"), loc.ref("totalswap"), loc.ref("freeswap"), loc.ref("procs"), loc.ref("totalhigh"), loc.ref("freehigh"), loc.ref("unit")));
            // M line 123: s:'errno n("load1")=load1,n("load5")=load5,n("load15")=load15,n("totalram")=totalram,n("freeram")=freeram,n("sharedram")=sharedram,n("bufferram")=bufferram,n("totalswap")=totalswap,n("freeswap")=freeswap,n("procs")=procs,n("totalhigh")=totalhigh,n("freehigh")=freehigh,n("unit")=unit
            if (MValue.truth(MValue.not(loc.get("errno")))) {
                loc.set(MTree.key("n", "load1"), loc.get("load1"));
                loc.set(MTree.key("n", "load5"), loc.get("load5"));
                loc.set(MTree.key("n", "load15"), loc.get("load15"));
                loc.set(MTree.key("n", "totalram"), loc.get("totalram"));
                loc.set(MTree.key("n", "freeram"), loc.get("freeram"));
                loc.set(MTree.key("n", "sharedram"), loc.get("sharedram"));
                loc.set(MTree.key("n", "bufferram"), loc.get("bufferram"));
                loc.set(MTree.key("n", "totalswap"), loc.get("totalswap"));
                loc.set(MTree.key("n", "freeswap"), loc.get("freeswap"));
                loc.set(MTree.key("n", "procs"), loc.get("procs"));
                loc.set(MTree.key("n", "totalhigh"), loc.get("totalhigh"));
                loc.set(MTree.key("n", "freehigh"), loc.get("freehigh"));
                loc.set(MTree.key("n", "unit"), loc.get("unit"));
            }
            // M line 124: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_uname(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("n", _a0);
            // M line 127: n sysname,nodename,release,version,machine
            loc.newVar("sysname");
            loc.newVar("nodename");
            loc.newVar("release");
            loc.newVar("version");
            loc.newVar("machine");
            // M line 128: s errno=$&posix.uname(.sysname,.nodename,.release,.version,.machine)
            loc.set("errno", Posix.call(loc, "uname", loc.ref("sysname"), loc.ref("nodename"), loc.ref("release"), loc.ref("version"), loc.ref("machine")));
            // M line 129: s:'errno n("sysname")=sysname,n("nodename")=nodename,n("release")=release,n("version")=version,n("machine")=machine
            if (MValue.truth(MValue.not(loc.get("errno")))) {
                loc.set(MTree.key("n", "sysname"), loc.get("sysname"));
                loc.set(MTree.key("n", "nodename"), loc.get("nodename"));
                loc.set(MTree.key("n", "release"), loc.get("release"));
                loc.set(MTree.key("n", "version"), loc.get("version"));
                loc.set(MTree.key("n", "machine"), loc.get("machine"));
            }
            // M line 130: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_openlog(boolean _wv, String _a0, String _a1, String _a2) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("ident", _a0);
            loc.bindParam("option", _a1);
            loc.bindParam("facility", _a2);
            // M line 144: s errno=$&posix.openlog(.ident,.option,.facility)
            loc.set("errno", Posix.call(loc, "openlog", loc.ref("ident"), loc.ref("option"), loc.ref("facility")));
            // M line 145: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_syslog(boolean _wv, String _a0, String _a1) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("message", _a0);
            loc.bindParam("priority", _a1);
            // M line 149: d &posix.syslog($g(priority,"NOTICE"),.message)
            Posix.call(loc, "syslog", loc.getOr("priority", "NOTICE"), loc.ref("message"));
            // M line 150: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_mode(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("octal", _a0);
            // M line 156: n n,l,i
            loc.newVar("n");
            loc.newVar("l");
            loc.newVar("i");
            // M line 157: s n=0,l=$l(octal) f i=l:-1:1 s n=n+($e(octal,i)*(8**(l-i)))
            loc.set("n", "0");
            loc.set("l", MValue.length(loc.get("octal")));
            {
                String _step1 = "-1";
                String _end1 = "1";
                loc.set("i", loc.get("l"));
                while (MValue.inRange(loc.get("i"), _step1, _end1)) {
                    loc.set("n", MValue.add(loc.get("n"), MValue.mul(MValue.extract(loc.get("octal"), loc.get("i")), MValue.pow("8", MValue.sub(loc.get("l"), loc.get("i"))))));
                    loc.set("i", MValue.add(loc.get("i"), _step1));
                }
            }
            // M line 158: q n
            return loc.get("n");
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_octal(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("mode", _a0);
            // M line 161: n s,i
            loc.newVar("s");
            loc.newVar("i");
            // M line 162: f i=1:1:4 s $e(s,5-i)=mode#8,mode=mode\8
            {
                String _step2 = "1";
                String _end2 = "4";
                loc.set("i", "1");
                while (MValue.inRange(loc.get("i"), _step2, _end2)) {
                    loc.set("s", MValue.setExtract(loc.getOr("s", ""), MValue.sub("5", loc.get("i")), MValue.mod(loc.get("mode"), "8")));
                    loc.set("mode", MValue.idiv(loc.get("mode"), "8"));
                    loc.set("i", MValue.add(loc.get("i"), _step2));
                }
            }
            // M line 163: q s
            return loc.get("s");
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_chmod(boolean _wv, String _a0, String _a1) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("path", _a0);
            loc.bindParam("mode", _a1);
            // M line 169: s errno=$&posix.chmod(.path,$$mode(.mode))
            loc.set("errno", Posix.call(loc, "chmod", loc.ref("path"), L_mode(true, loc.ref("mode"))));
            // M line 170: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_chown(boolean _wv, String _a0, String _a1, String _a2) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("path", _a0);
            loc.bindParam("uid", _a1);
            loc.bindParam("gid", _a2);
            // M line 174: s errno=$&posix.chown(.path,.uid,.gid)
            loc.set("errno", Posix.call(loc, "chown", loc.ref("path"), loc.ref("uid"), loc.ref("gid")));
            // M line 175: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_lchown(boolean _wv, String _a0, String _a1, String _a2) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("path", _a0);
            loc.bindParam("uid", _a1);
            loc.bindParam("gid", _a2);
            // M line 178: s errno=$&posix.lchown(.path,.uid,.gid)
            loc.set("errno", Posix.call(loc, "lchown", loc.ref("path"), loc.ref("uid"), loc.ref("gid")));
            // M line 179: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_mkdir(boolean _wv, String _a0, String _a1) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("dir", _a0);
            loc.bindParam("mode", _a1);
            // M line 186: s errno=$&posix.mkdir(.dir,$$mode($g(mode,755)))
            loc.set("errno", Posix.call(loc, "mkdir", loc.ref("dir"), L_mode(true, loc.getOr("mode", "755"))));
            // M line 187: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_rmdir(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("dir", _a0);
            // M line 190: s errno=$&posix.rmdir(.dir)
            loc.set("errno", Posix.call(loc, "rmdir", loc.ref("dir")));
            // M line 191: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_unlink(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("path", _a0);
            // M line 194: s errno=$&posix.unlink(.path)
            loc.set("errno", Posix.call(loc, "unlink", loc.ref("path")));
            // M line 195: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_link(boolean _wv, String _a0, String _a1) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("oldpath", _a0);
            loc.bindParam("newpath", _a1);
            // M line 198: s errno=$&posix.link(.oldpath,.newpath)
            loc.set("errno", Posix.call(loc, "link", loc.ref("oldpath"), loc.ref("newpath")));
            // M line 199: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_symlink(boolean _wv, String _a0, String _a1) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("oldpath", _a0);
            loc.bindParam("newpath", _a1);
            // M line 205: s errno=$&posix.symlink(.oldpath,.newpath)
            loc.set("errno", Posix.call(loc, "symlink", loc.ref("oldpath"), loc.ref("newpath")));
            // M line 206: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_readlink(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("path", _a0);
            // M line 209: n p
            loc.newVar("p");
            // M line 210: s errno=$&posix.readlink(.path,.p)
            loc.set("errno", Posix.call(loc, "readlink", loc.ref("path"), loc.ref("p")));
            // M line 211: q p
            return loc.get("p");
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_umask(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("mask", _a0);
            // M line 214: q $$octal($&posix.umask($$mode(.mask)))
            return L_octal(true, Posix.call(loc, "umask", L_mode(true, loc.ref("mask"))));
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_zbit(boolean _wv, String _a0, String _a1) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("n", _a0);
            loc.bindParam("l", _a1);
            // M line 217: n i,b
            loc.newVar("i");
            loc.newVar("b");
            // M line 218: f i=l:-1:1 s $ze(b,i)=$zch(n#256),n=n\256
            {
                String _step3 = "-1";
                String _end3 = "1";
                loc.set("i", loc.get("l"));
                while (MValue.inRange(loc.get("i"), _step3, _end3)) {
                    loc.set("b", MValue.setExtract(loc.getOr("b", ""), loc.get("i"), MValue.zchar(MValue.mod(loc.get("n"), "256"))));
                    loc.set("n", MValue.idiv(loc.get("n"), "256"));
                    loc.set("i", MValue.add(loc.get("i"), _step3));
                }
            }
            // M line 219: q $zch(0)_b
            return MValue.concat(MValue.zchar("0"), loc.get("b"));
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_isflag(boolean _wv, String _a0, String _a1) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("mode", _a0);
            loc.bindParam("flag", _a1);
            // M line 222: n s
            loc.newVar("s");
            // M line 223: s s=$$zbit($$mode(.flag),4)
            loc.set("s", L_zbit(true, L_mode(true, loc.ref("flag")), "4"));
            // M line 224: q $zbitand($$zbit(.mode,4),s)=s
            return MValue.eq(MValue.zbitand(L_zbit(true, loc.ref("mode"), "4"), loc.get("s")), loc.get("s"));
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_isreg(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("mode", _a0);
            // M line 228: q $$isflag(.mode,0100000)
            return L_isflag(true, loc.ref("mode"), "100000");
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_isdir(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("mode", _a0);
            // M line 229: q $$isflag(.mode,0040000)
            return L_isflag(true, loc.ref("mode"), "40000");
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_ischr(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("mode", _a0);
            // M line 230: q $$isflag(.mode,0020000)
            return L_isflag(true, loc.ref("mode"), "20000");
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_isblk(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("mode", _a0);
            // M line 231: q $$isflag(.mode,0060000)
            return L_isflag(true, loc.ref("mode"), "60000");
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_isfifo(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("mode", _a0);
            // M line 232: q $$isflag(.mode,0010000)
            return L_isflag(true, loc.ref("mode"), "10000");
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_islnk(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("mode", _a0);
            // M line 233: q $$isflag(.mode,0120000)
            return L_isflag(true, loc.ref("mode"), "120000");
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_issock(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("mode", _a0);
            // M line 234: q $$isflag(.mode,0140000)
            return L_isflag(true, loc.ref("mode"), "140000");
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_stat(boolean _wv, String _a0, String _a1) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("path", _a0);
            loc.bindParam("n", _a1);
            // M line 242: n dev,ino,mode,nlink,uid,gid,rdev,size,blksize,blocks,atime,mtime,ctime
            loc.newVar("dev");
            loc.newVar("ino");
            loc.newVar("mode");
            loc.newVar("nlink");
            loc.newVar("uid");
            loc.newVar("gid");
            loc.newVar("rdev");
            loc.newVar("size");
            loc.newVar("blksize");
            loc.newVar("blocks");
            loc.newVar("atime");
            loc.newVar("mtime");
            loc.newVar("ctime");
            // M line 243: k n
            loc.kill("n");
            // M line 244: s errno=$&posix.stat(.path,.dev,.ino,.mode,.nlink,.uid,.gid,.rdev,.size,.blksize,.blocks,.atime,.mtime,.ctime)
            loc.set("errno", Posix.call(loc, "stat", loc.ref("path"), loc.ref("dev"), loc.ref("ino"), loc.ref("mode"), loc.ref("nlink"), loc.ref("uid"), loc.ref("gid"), loc.ref("rdev"), loc.ref("size"), loc.ref("blksize"), loc.ref("blocks"), loc.ref("atime"), loc.ref("mtime"), loc.ref("ctime")));
            // M line 245: s:'errno n("dev")=dev,n("ino")=ino,n("mode")=mode,n("nlink")=nlink,n("uid")=uid,n("gid")=gid,n("rdev")=rdev,n("size")=size,n("blksize")=blksize,n("blocks")=blocks,n("atime")=atime,n("mtime")=mtime,n("ctime")=ctime
            if (MValue.truth(MValue.not(loc.get("errno")))) {
                loc.set(MTree.key("n", "dev"), loc.get("dev"));
                loc.set(MTree.key("n", "ino"), loc.get("ino"));
                loc.set(MTree.key("n", "mode"), loc.get("mode"));
                loc.set(MTree.key("n", "nlink"), loc.get("nlink"));
                loc.set(MTree.key("n", "uid"), loc.get("uid"));
                loc.set(MTree.key("n", "gid"), loc.get("gid"));
                loc.set(MTree.key("n", "rdev"), loc.get("rdev"));
                loc.set(MTree.key("n", "size"), loc.get("size"));
                loc.set(MTree.key("n", "blksize"), loc.get("blksize"));
                loc.set(MTree.key("n", "blocks"), loc.get("blocks"));
                loc.set(MTree.key("n", "atime"), loc.get("atime"));
                loc.set(MTree.key("n", "mtime"), loc.get("mtime"));
                loc.set(MTree.key("n", "ctime"), loc.get("ctime"));
            }
            // M line 246: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_lstat(boolean _wv, String _a0, String _a1) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("path", _a0);
            loc.bindParam("n", _a1);
            // M line 249: n dev,ino,mode,nlink,uid,gid,rdev,size,blksize,blocks,atime,mtime,ctime
            loc.newVar("dev");
            loc.newVar("ino");
            loc.newVar("mode");
            loc.newVar("nlink");
            loc.newVar("uid");
            loc.newVar("gid");
            loc.newVar("rdev");
            loc.newVar("size");
            loc.newVar("blksize");
            loc.newVar("blocks");
            loc.newVar("atime");
            loc.newVar("mtime");
            loc.newVar("ctime");
            // M line 250: k n
            loc.kill("n");
            // M line 251: s errno=$&posix.lstat(.path,.dev,.ino,.mode,.nlink,.uid,.gid,.rdev,.size,.blksize,.blocks,.atime,.mtime,.ctime)
            loc.set("errno", Posix.call(loc, "lstat", loc.ref("path"), loc.ref("dev"), loc.ref("ino"), loc.ref("mode"), loc.ref("nlink"), loc.ref("uid"), loc.ref("gid"), loc.ref("rdev"), loc.ref("size"), loc.ref("blksize"), loc.ref("blocks"), loc.ref("atime"), loc.ref("mtime"), loc.ref("ctime")));
            // M line 252: s:'errno n("dev")=dev,n("ino")=ino,n("mode")=mode,n("nlink")=nlink,n("uid")=uid,n("gid")=gid,n("rdev")=rdev,n("size")=size,n("blksize")=blksize,n("blocks")=blocks,n("atime")=atime,n("mtime")=mtime,n("ctime")=ctime
            if (MValue.truth(MValue.not(loc.get("errno")))) {
                loc.set(MTree.key("n", "dev"), loc.get("dev"));
                loc.set(MTree.key("n", "ino"), loc.get("ino"));
                loc.set(MTree.key("n", "mode"), loc.get("mode"));
                loc.set(MTree.key("n", "nlink"), loc.get("nlink"));
                loc.set(MTree.key("n", "uid"), loc.get("uid"));
                loc.set(MTree.key("n", "gid"), loc.get("gid"));
                loc.set(MTree.key("n", "rdev"), loc.get("rdev"));
                loc.set(MTree.key("n", "size"), loc.get("size"));
                loc.set(MTree.key("n", "blksize"), loc.get("blksize"));
                loc.set(MTree.key("n", "blocks"), loc.get("blocks"));
                loc.set(MTree.key("n", "atime"), loc.get("atime"));
                loc.set(MTree.key("n", "mtime"), loc.get("mtime"));
                loc.set(MTree.key("n", "ctime"), loc.get("ctime"));
            }
            // M line 253: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_opendir(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("path", _a0);
            // M line 260: n dir
            loc.newVar("dir");
            // M line 261: s errno=$&posix.opendir(.path,.dir)
            loc.set("errno", Posix.call(loc, "opendir", loc.ref("path"), loc.ref("dir")));
            // M line 262: q dir
            return loc.get("dir");
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_readdir(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("dir", _a0);
            // M line 265: n name
            loc.newVar("name");
            // M line 266: s errno=$&posix.readdir(.dir,.name)
            loc.set("errno", Posix.call(loc, "readdir", loc.ref("dir"), loc.ref("name")));
            // M line 267: q name
            return loc.get("name");
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_closedir(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("dir", _a0);
            // M line 270: s errno=$&posix.closedir(.dir)
            loc.set("errno", Posix.call(loc, "closedir", loc.ref("dir")));
            // M line 271: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_mkpath(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("path", _a0);
            // M line 275: n l,i,s
            loc.newVar("l");
            loc.newVar("i");
            loc.newVar("s");
            // M line 276: s l=$l(path,"/") f i=1:1:l s s=$p(path,"/",1,i) d:s'=""
            loc.set("l", MValue.pieces(loc.get("path"), "/"));
            {
                String _step4 = "1";
                String _end4 = loc.get("l");
                loc.set("i", "1");
                while (MValue.inRange(loc.get("i"), _step4, _end4)) {
                    loc.set("s", MValue.piece(loc.get("path"), "/", "1", loc.get("i")));
                    if (MValue.truth(MValue.not(MValue.eq(loc.get("s"), "")))) {
                        _blk1: {
                            boolean _tst1 = MValue.test;
                            loc.pushFrame();
                            try {
                                // M line 277: d stat(s)
                                L_stat(false, loc.get("s"), null);
                                // M line 278: d:errno mkdir($p(path,"/",1,i)) q:errno
                                if (MValue.truth(loc.get("errno"))) {
                                    L_mkdir(false, MValue.piece(loc.get("path"), "/", "1", loc.get("i")), null);
                                }
                                if (MValue.truth(loc.get("errno"))) {
                                    break _blk1;
                                }
                            } finally {
                                loc.popFrame();
                                MValue.test = _tst1;
                            }
                        }
                    }
                    loc.set("i", MValue.add(loc.get("i"), _step4));
                }
            }
            // M line 279: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_rmpath(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("path", _a0);
            // M line 283: n n,s
            loc.newVar("n");
            loc.newVar("s");
            // M line 284: d lstat(path,.n) q:errno
            L_lstat(false, loc.get("path"), loc.ref("n"));
            if (MValue.truth(loc.get("errno"))) {
                return "";
            }
            // M line 285: i $$isdir(n("mode")) d  q:errno
            MValue.test = MValue.truth(L_isdir(true, loc.get(MTree.key("n", "mode"))));
            if (MValue.test) {
                _blk2: {
                    boolean _tst2 = MValue.test;
                    loc.pushFrame();
                    try {
                        // M line 286: n d
                        loc.newVar("d");
                        // M line 287: s d=$$opendir(.path) q:errno
                        loc.set("d", L_opendir(true, loc.ref("path")));
                        if (MValue.truth(loc.get("errno"))) {
                            break _blk2;
                        }
                        // M line 288: f  s s=$$readdir(.d) q:s=""  d:s'="."&(s'="..") rmpath(path_"/"_s) q:errno
                        while (true) {
                            loc.set("s", L_readdir(true, loc.ref("d")));
                            if (MValue.truth(MValue.eq(loc.get("s"), ""))) {
                                break;
                            }
                            if (MValue.truth(MValue.and(MValue.not(MValue.eq(loc.get("s"), ".")), MValue.not(MValue.eq(loc.get("s"), ".."))))) {
                                L_rmpath(false, MValue.concat(MValue.concat(loc.get("path"), "/"), loc.get("s")));
                            }
                            if (MValue.truth(loc.get("errno"))) {
                                break;
                            }
                        }
                        // M line 289: d closedir(.d)
                        L_closedir(false, loc.ref("d"));
                        // M line 290: d rmdir(.path)
                        L_rmdir(false, loc.ref("path"));
                    } finally {
                        loc.popFrame();
                        MValue.test = _tst2;
                    }
                }
                if (MValue.truth(loc.get("errno"))) {
                    return "";
                }
            }
            // M line 291: e  d:'errno unlink(.path)
            if (!MValue.test) {
                if (MValue.truth(MValue.not(loc.get("errno")))) {
                    L_unlink(false, loc.ref("path"));
                }
            }
            // M line 292: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_getpwnam(boolean _wv, String _a0, String _a1) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("user", _a0);
            loc.bindParam("n", _a1);
            // M line 301: n name,passwd,uid,gid,gecos,dir,shell
            loc.newVar("name");
            loc.newVar("passwd");
            loc.newVar("uid");
            loc.newVar("gid");
            loc.newVar("gecos");
            loc.newVar("dir");
            loc.newVar("shell");
            // M line 302: k n
            loc.kill("n");
            // M line 303: s errno=$&posix.getpwnam(.user,.name,.passwd,.uid,.gid,.gecos,.dir,.shell)
            loc.set("errno", Posix.call(loc, "getpwnam", loc.ref("user"), loc.ref("name"), loc.ref("passwd"), loc.ref("uid"), loc.ref("gid"), loc.ref("gecos"), loc.ref("dir"), loc.ref("shell")));
            // M line 304: s:'errno n("name")=name,n("passwd")=passwd,n("uid")=uid,n("gid")=gid,n("dir")=dir,n("shell")=shell,n("gecos","fullname")=$p(gecos,",",1),n("gecos","office")=$p(gecos,",",2),n("gecos","workphone")=$p(gecos,",",3),n("gecos","homephone")=$p(gecos,",",4)
            if (MValue.truth(MValue.not(loc.get("errno")))) {
                loc.set(MTree.key("n", "name"), loc.get("name"));
                loc.set(MTree.key("n", "passwd"), loc.get("passwd"));
                loc.set(MTree.key("n", "uid"), loc.get("uid"));
                loc.set(MTree.key("n", "gid"), loc.get("gid"));
                loc.set(MTree.key("n", "dir"), loc.get("dir"));
                loc.set(MTree.key("n", "shell"), loc.get("shell"));
                loc.set(MTree.key("n", "gecos", "fullname"), MValue.piece(loc.get("gecos"), ",", "1"));
                loc.set(MTree.key("n", "gecos", "office"), MValue.piece(loc.get("gecos"), ",", "2"));
                loc.set(MTree.key("n", "gecos", "workphone"), MValue.piece(loc.get("gecos"), ",", "3"));
                loc.set(MTree.key("n", "gecos", "homephone"), MValue.piece(loc.get("gecos"), ",", "4"));
            }
            // M line 305: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_getpwuid(boolean _wv, String _a0, String _a1) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("id", _a0);
            loc.bindParam("n", _a1);
            // M line 308: n name,passwd,uid,gid,gecos,dir,shell,errno
            loc.newVar("name");
            loc.newVar("passwd");
            loc.newVar("uid");
            loc.newVar("gid");
            loc.newVar("gecos");
            loc.newVar("dir");
            loc.newVar("shell");
            loc.newVar("errno");
            // M line 309: k n
            loc.kill("n");
            // M line 310: s errno=$&posix.getpwuid(.id,.name,.passwd,.uid,.gid,.gecos,.dir,.shell)
            loc.set("errno", Posix.call(loc, "getpwuid", loc.ref("id"), loc.ref("name"), loc.ref("passwd"), loc.ref("uid"), loc.ref("gid"), loc.ref("gecos"), loc.ref("dir"), loc.ref("shell")));
            // M line 311: s:'errno n("name")=name,n("passwd")=passwd,n("uid")=uid,n("gid")=gid,n("dir")=dir,n("shell")=shell,n("gecos","fullname")=$p(gecos,",",1),n("gecos","office")=$p(gecos,",",2),n("gecos","workphone")=$p(gecos,",",3),n("gecos","homephone")=$p(gecos,",",4)
            if (MValue.truth(MValue.not(loc.get("errno")))) {
                loc.set(MTree.key("n", "name"), loc.get("name"));
                loc.set(MTree.key("n", "passwd"), loc.get("passwd"));
                loc.set(MTree.key("n", "uid"), loc.get("uid"));
                loc.set(MTree.key("n", "gid"), loc.get("gid"));
                loc.set(MTree.key("n", "dir"), loc.get("dir"));
                loc.set(MTree.key("n", "shell"), loc.get("shell"));
                loc.set(MTree.key("n", "gecos", "fullname"), MValue.piece(loc.get("gecos"), ",", "1"));
                loc.set(MTree.key("n", "gecos", "office"), MValue.piece(loc.get("gecos"), ",", "2"));
                loc.set(MTree.key("n", "gecos", "workphone"), MValue.piece(loc.get("gecos"), ",", "3"));
                loc.set(MTree.key("n", "gecos", "homephone"), MValue.piece(loc.get("gecos"), ",", "4"));
            }
            // M line 312: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_getgrnam(boolean _wv, String _a0, String _a1) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("group", _a0);
            loc.bindParam("n", _a1);
            // M line 315: n name,passwd,gid,mem
            loc.newVar("name");
            loc.newVar("passwd");
            loc.newVar("gid");
            loc.newVar("mem");
            // M line 316: k n
            loc.kill("n");
            // M line 317: s errno=$&posix.getgrnam(.group,.name,.passwd,.gid,.mem)
            loc.set("errno", Posix.call(loc, "getgrnam", loc.ref("group"), loc.ref("name"), loc.ref("passwd"), loc.ref("gid"), loc.ref("mem")));
            // M line 318: s:'errno n("name")=name,n("passwd")=passwd,n("gid")=gid,n("mem")=mem
            if (MValue.truth(MValue.not(loc.get("errno")))) {
                loc.set(MTree.key("n", "name"), loc.get("name"));
                loc.set(MTree.key("n", "passwd"), loc.get("passwd"));
                loc.set(MTree.key("n", "gid"), loc.get("gid"));
                loc.set(MTree.key("n", "mem"), loc.get("mem"));
            }
            // M line 319: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_getgrgid(boolean _wv, String _a0, String _a1) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("id", _a0);
            loc.bindParam("n", _a1);
            // M line 322: n name,passwd,gid,mem
            loc.newVar("name");
            loc.newVar("passwd");
            loc.newVar("gid");
            loc.newVar("mem");
            // M line 323: k n
            loc.kill("n");
            // M line 324: s errno=$&posix.getgrgid(.id,.name,.passwd,.gid,.mem)
            loc.set("errno", Posix.call(loc, "getgrgid", loc.ref("id"), loc.ref("name"), loc.ref("passwd"), loc.ref("gid"), loc.ref("mem")));
            // M line 325: s:'errno n("name")=name,n("passwd")=passwd,n("gid")=gid,n("mem")=mem
            if (MValue.truth(MValue.not(loc.get("errno")))) {
                loc.set(MTree.key("n", "name"), loc.get("name"));
                loc.set(MTree.key("n", "passwd"), loc.get("passwd"));
                loc.set(MTree.key("n", "gid"), loc.get("gid"));
                loc.set(MTree.key("n", "mem"), loc.get("mem"));
            }
            // M line 326: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_getgrouplist(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("user", _a0);
            // M line 331: n list
            loc.newVar("list");
            // M line 332: s errno=$&posix.getgrouplist(.user,.list)
            loc.set("errno", Posix.call(loc, "getgrouplist", loc.ref("user"), loc.ref("list")));
            // M line 333: q list
            return loc.get("list");
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    public static void main(String[] args) {
        L__start(false);
    }
}
