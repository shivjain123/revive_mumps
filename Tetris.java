public class Tetris {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            return L_mumtris(_wv);   // M falls through to the next label
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_mumtris(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 34: n ansi,e,n,w,h,gr,fl,hl,sc,lv,lc,sb,st,ml,dh,dw,mx,my,mt,r,y,x,t10m,c,ne,i,q
            loc.newVar("ansi");
            loc.newVar("e");
            loc.newVar("n");
            loc.newVar("w");
            loc.newVar("h");
            loc.newVar("gr");
            loc.newVar("fl");
            loc.newVar("hl");
            loc.newVar("sc");
            loc.newVar("lv");
            loc.newVar("lc");
            loc.newVar("sb");
            loc.newVar("st");
            loc.newVar("ml");
            loc.newVar("dh");
            loc.newVar("dw");
            loc.newVar("mx");
            loc.newVar("my");
            loc.newVar("mt");
            loc.newVar("r");
            loc.newVar("y");
            loc.newVar("x");
            loc.newVar("t10m");
            loc.newVar("c");
            loc.newVar("ne");
            loc.newVar("i");
            loc.newVar("q");
            // M line 36: s ansi=1
            loc.set("ansi", "1");
            // M line 37: s w=10
            loc.set("w", "10");
            // M line 38: s h=22
            loc.set("h", "22");
            // M line 39: s gr=1
            loc.set("gr", "1");
            // M line 40: s fl=1
            loc.set("fl", "1");
            // M line 41: s hl=1
            loc.set("hl", "1");
            // M line 42: s sc=0
            loc.set("sc", "0");
            // M line 43: s lv=1
            loc.set("lv", "1");
            // M line 44: s lc=0
            loc.set("lc", "0");
            // M line 45: s sb=70
            loc.set("sb", "70");
            // M line 46: s st=$$step
            loc.set("st", L_step(true));
            // M line 47: s ml=3
            loc.set("ml", "3");
            // M line 49: d dev
            L_dev(false);
            // M line 50: s h=dh-2
            loc.set("h", MValue.sub(loc.get("dh"), "2"));
            // M line 51: s mx=dw/2-(3*w/2)
            loc.set("mx", MValue.sub(MValue.div(loc.get("dw"), "2"), MValue.div(MValue.mul("3", loc.get("w")), "2")));
            // M line 52: s my=dh/2-(h/2)-1
            loc.set("my", MValue.sub(MValue.sub(MValue.div(loc.get("dh"), "2"), MValue.div(loc.get("h"), "2")), "1"));
            // M line 53: s mt="3 5_9 8 2_9 .2_02 /5 \2 2_ 2_2 6_/2 |8_|2_| 6_0 /2 \ /2 \|2 |2 \/5 \3 2_\_2 2_ \2 |/2 3_/0/4 Y4 \2 |2 /2 Y Y2 \2 |2 |2 | \/2 |\3_ \0\4_|2_2 /4_/|2_|_|2 /2_|2 |2_|2 |2_/4_2 >08 \/9 3 \/9 9 2 \/0"
            loc.set("mt", "3 5_9 8 2_9 .2_02 /5 \\2 2_ 2_2 6_/2 |8_|2_| 6_0 /2 \\ /2 \\|2 |2 \\/5 \\3 2_\\_2 2_ \\2 |/2 3_/0/4 Y4 \\2 |2 /2 Y Y2 \\2 |2 |2 | \\/2 |\\3_ \\0\\4_|2_2 /4_/|2_|_|2 /2_|2 |2_|2 |2_/4_2 >08 \\/9 3 \\/9 9 2 \\/0");
            // M line 55: u $p:noecho
            Terminal.echo(false);
            // M line 56: u $p:escape
            Terminal.escape(true);
            // M line 57: d cls
            L_cls(false);
            // M line 59: d intro
            L_intro(false);
            // M line 61: d elements
            L_elements(false);
            // M line 62: s ne=$r(e)+1
            loc.set("ne", MValue.add(MValue.random(loc.get("e")), "1"));
            // M line 63: d change,new(),preview
            L_change(false);
            L_new(false);
            L_preview(false);
            // M line 64: d score(),help,redraw
            L_score(false, null, null);
            L_help(false);
            L_redraw(false);
            // M line 66: s (i,q)=0
            {
                String _v = "0";
                loc.set("i", _v);
                loc.set("q", _v);
            }
            // M line 67: f  q:q  d
            while (true) {
                if (MValue.truth(loc.get("q"))) {
                    break;
                }
                _blk1: {
                    boolean _tst1 = MValue.test;
                    loc.pushFrame();
                    try {
                        // M line 68: d pos(0,0)
                        L_pos(false, "0", "0", null);
                        // M line 69: s c=$$key
                        loc.set("c", L_key(true));
                        // M line 70: i c=1 d exit s q=1 q
                        MValue.test = MValue.truth(MValue.eq(loc.get("c"), "1"));
                        if (MValue.test) {
                            L_exit(false);
                            loc.set("q", "1");
                            break _blk1;
                        }
                        // M line 71: s i=$s('c:0,1:i+1)
                        loc.set("i", (MValue.truth(MValue.not(loc.get("c"))) ? "0" : MValue.truth("1") ? MValue.add(loc.get("i"), "1") : MValue.selectNone()));
                        // M line 72: s:i'<ml (i,c)=0
                        if (MValue.truth(MValue.not(MValue.lt(loc.get("i"), loc.get("ml"))))) {
                            {
                                String _v = "0";
                                loc.set("i", _v);
                                loc.set("c", _v);
                            }
                        }
                        // M line 73: i c'=3,$$fall d lock,clear,change,preview i $$new d over,exit s q=1 q
                        MValue.test = MValue.truth(MValue.not(MValue.eq(loc.get("c"), "3"))) && MValue.truth(L_fall(true, null));
                        if (MValue.test) {
                            L_lock(false);
                            L_clear(false);
                            L_change(false);
                            L_preview(false);
                            MValue.test = MValue.truth(L_new(true));
                            if (MValue.test) {
                                L_over(false);
                                L_exit(false);
                                loc.set("q", "1");
                                break _blk1;
                            }
                        }
                        // M line 74: d redraw
                        L_redraw(false);
                    } finally {
                        loc.popFrame();
                        MValue.test = _tst1;
                    }
                }
            }
            // M line 75: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_key(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 78: n q,c,d,ex,hd
            loc.newVar("q");
            loc.newVar("c");
            loc.newVar("d");
            loc.newVar("ex");
            loc.newVar("hd");
            // M line 79: s (q,d,ex,hd)=0
            {
                String _v = "0";
                loc.set("q", _v);
                loc.set("d", _v);
                loc.set("ex", _v);
                loc.set("hd", _v);
            }
            // M line 80: n i
            loc.newVar("i");
            // M line 81: n l s l=1
            loc.newVar("l");
            loc.set("l", "1");
            // M line 82: f  q:q  d
            while (true) {
                if (MValue.truth(loc.get("q"))) {
                    break;
                }
                _blk2: {
                    boolean _tst2 = MValue.test;
                    loc.pushFrame();
                    try {
                        // M line 83: r *c:0
                        loc.set("c", Terminal.readChar("0"));
                        // M line 84: i c<0&'d d
                        MValue.test = MValue.truth(MValue.and(MValue.lt(loc.get("c"), "0"), MValue.not(loc.get("d"))));
                        if (MValue.test) {
                            _blk3: {
                                boolean _tst3 = MValue.test;
                                loc.pushFrame();
                                try {
                                    // M line 85: f i=1:1:st*t10m r *c:0 q:c>-1  i $h
                                    {
                                        String _step1 = "1";
                                        String _end1 = MValue.mul(loc.get("st"), loc.get("t10m"));
                                        loc.set("i", "1");
                                        while (MValue.inRange(loc.get("i"), _step1, _end1)) {
                                            loc.set("c", Terminal.readChar("0"));
                                            if (MValue.truth(MValue.gt(loc.get("c"), "-1"))) {
                                                break;
                                            }
                                            MValue.test = MValue.truth(MValue.horolog());
                                            loc.set("i", MValue.add(loc.get("i"), _step1));
                                        }
                                    }
                                } finally {
                                    loc.popFrame();
                                    MValue.test = _tst3;
                                }
                            }
                        }
                        // M line 86: i c<0 s q=1 q
                        MValue.test = MValue.truth(MValue.lt(loc.get("c"), "0"));
                        if (MValue.test) {
                            loc.set("q", "1");
                            break _blk2;
                        }
                        // M line 87: s d=2
                        loc.set("d", "2");
                        // M line 88: i c=27 d  q:q
                        MValue.test = MValue.truth(MValue.eq(loc.get("c"), "27"));
                        if (MValue.test) {
                            _blk4: {
                                boolean _tst4 = MValue.test;
                                loc.pushFrame();
                                try {
                                    // M line 89: i $l($zb)=1 s (q,ex)=1 q
                                    MValue.test = MValue.truth(MValue.eq(MValue.length(Terminal.zb()), "1"));
                                    if (MValue.test) {
                                        {
                                            String _v = "1";
                                            loc.set("q", _v);
                                            loc.set("ex", _v);
                                        }
                                        break _blk4;
                                    }
                                    // M line 90: s c=$a($e($zb,3))
                                    loc.set("c", MValue.ascii(MValue.extract(Terminal.zb(), "3")));
                                    // M line 91: d:c=65 rotate
                                    if (MValue.truth(MValue.eq(loc.get("c"), "65"))) {
                                        L_rotate(false);
                                    }
                                    // M line 92: d:c=66 fall(1)
                                    if (MValue.truth(MValue.eq(loc.get("c"), "66"))) {
                                        L_fall(false, "1");
                                    }
                                    // M line 93: d:c=67 right
                                    if (MValue.truth(MValue.eq(loc.get("c"), "67"))) {
                                        L_right(false);
                                    }
                                    // M line 94: d:c=68 left
                                    if (MValue.truth(MValue.eq(loc.get("c"), "68"))) {
                                        L_left(false);
                                    }
                                } finally {
                                    loc.popFrame();
                                    MValue.test = _tst4;
                                }
                            }
                            if (MValue.truth(loc.get("q"))) {
                                break _blk2;
                            }
                        }
                        // M line 95: i c=70!(c=102) s fl=fl+1#3 d preview
                        MValue.test = MValue.truth(MValue.or(MValue.eq(loc.get("c"), "70"), MValue.eq(loc.get("c"), "102")));
                        if (MValue.test) {
                            loc.set("fl", MValue.mod(MValue.add(loc.get("fl"), "1"), "3"));
                            L_preview(false);
                        }
                        // M line 96: s:c=71!(c=103) gr='gr
                        if (MValue.truth(MValue.or(MValue.eq(loc.get("c"), "71"), MValue.eq(loc.get("c"), "103")))) {
                            loc.set("gr", MValue.not(loc.get("gr")));
                        }
                        // M line 97: i c=72!(c=104) s hl='hl d help
                        MValue.test = MValue.truth(MValue.or(MValue.eq(loc.get("c"), "72"), MValue.eq(loc.get("c"), "104")));
                        if (MValue.test) {
                            loc.set("hl", MValue.not(loc.get("hl")));
                            L_help(false);
                        }
                        // M line 98: d:c=73!(c=105) rotate
                        if (MValue.truth(MValue.or(MValue.eq(loc.get("c"), "73"), MValue.eq(loc.get("c"), "105")))) {
                            L_rotate(false);
                        }
                        // M line 99: d:c=74!(c=106) left
                        if (MValue.truth(MValue.or(MValue.eq(loc.get("c"), "74"), MValue.eq(loc.get("c"), "106")))) {
                            L_left(false);
                        }
                        // M line 100: d:c=75!(c=107) fall(1)
                        if (MValue.truth(MValue.or(MValue.eq(loc.get("c"), "75"), MValue.eq(loc.get("c"), "107")))) {
                            L_fall(false, "1");
                        }
                        // M line 101: d:c=76!(c=108) right
                        if (MValue.truth(MValue.or(MValue.eq(loc.get("c"), "76"), MValue.eq(loc.get("c"), "108")))) {
                            L_right(false);
                        }
                        // M line 102: s:c=81!(c=113) (q,ex)=1
                        if (MValue.truth(MValue.or(MValue.eq(loc.get("c"), "81"), MValue.eq(loc.get("c"), "113")))) {
                            {
                                String _v = "1";
                                loc.set("q", _v);
                                loc.set("ex", _v);
                            }
                        }
                        // M line 103: i c=32 d drop s hd=1
                        MValue.test = MValue.truth(MValue.eq(loc.get("c"), "32"));
                        if (MValue.test) {
                            L_drop(false);
                            loc.set("hd", "1");
                        }
                    } finally {
                        loc.popFrame();
                        MValue.test = _tst2;
                    }
                }
            }
            // M line 104: q $s(ex:1,hd:2,d:3,1:0)
            return (MValue.truth(loc.get("ex")) ? "1" : MValue.truth(loc.get("hd")) ? "2" : MValue.truth(loc.get("d")) ? "3" : MValue.truth("1") ? "0" : MValue.selectNone());
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_redraw(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 107: d matrix
            L_matrix(false);
            // M line 108: d stack
            L_stack(false);
            // M line 109: d draw(n,r,y,x)
            L_draw(false, loc.get("n"), loc.get("r"), loc.get("y"), loc.get("x"), null);
            // M line 110: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_ticks(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 113: n x,h,b,e,q
            loc.newVar("x");
            loc.newVar("h");
            loc.newVar("b");
            loc.newVar("e");
            loc.newVar("q");
            // M line 114: s h=$h,(b,e,q)=0 f i=1:1:1000000000 r *x:0 i h'=$h s h=$h d  q:q
            loc.set("h", MValue.horolog());
            {
                String _v = "0";
                loc.set("b", _v);
                loc.set("e", _v);
                loc.set("q", _v);
            }
            {
                String _step2 = "1";
                String _end2 = "1000000000";
                loc.set("i", "1");
                while (MValue.inRange(loc.get("i"), _step2, _end2)) {
                    loc.set("x", Terminal.readChar("0"));
                    MValue.test = MValue.truth(MValue.not(MValue.eq(loc.get("h"), MValue.horolog())));
                    if (MValue.test) {
                        loc.set("h", MValue.horolog());
                        _blk5: {
                            boolean _tst5 = MValue.test;
                            loc.pushFrame();
                            try {
                                // M line 115: i 'b s b=i
                                MValue.test = MValue.truth(MValue.not(loc.get("b")));
                                if (MValue.test) {
                                    loc.set("b", loc.get("i"));
                                }
                                // M line 116: e  s e=i,q=1
                                if (!MValue.test) {
                                    loc.set("e", loc.get("i"));
                                    loc.set("q", "1");
                                }
                            } finally {
                                loc.popFrame();
                                MValue.test = _tst5;
                            }
                        }
                        if (MValue.truth(loc.get("q"))) {
                            break;
                        }
                    }
                    loc.set("i", MValue.add(loc.get("i"), _step2));
                }
            }
            // M line 117: s t10m=(e-b)\100
            loc.set("t10m", MValue.idiv(MValue.sub(loc.get("e"), loc.get("b")), "100"));
            // M line 118: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_change(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 121: s n=ne
            loc.set("n", loc.get("ne"));
            // M line 122: s ne=$r(e)+1
            loc.set("ne", MValue.add(MValue.random(loc.get("e")), "1"));
            // M line 123: s x=0,y=0,r=1
            loc.set("x", "0");
            loc.set("y", "0");
            loc.set("r", "1");
            // M line 124: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_new(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 127: s r=1,x=w/2-2,y=1-e(n,r)
            loc.set("r", "1");
            loc.set("x", MValue.sub(MValue.div(loc.get("w"), "2"), "2"));
            loc.set("y", MValue.sub("1", loc.get(MTree.key("e", loc.get("n"), loc.get("r")))));
            // M line 128: q:$q $$collision(r,y,x) q
            if (MValue.truth((_wv ? "1" : "0"))) {
                return L_collision(true, loc.get("r"), loc.get("y"), loc.get("x"));
            }
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_drop(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 131: n i
            loc.newVar("i");
            // M line 132: s i=0 f  q:$$fall  s i=i+2
            loc.set("i", "0");
            while (true) {
                if (MValue.truth(L_fall(true, null))) {
                    break;
                }
                loc.set("i", MValue.add(loc.get("i"), "2"));
            }
            // M line 133: d score(i)
            L_score(false, loc.get("i"), null);
            // M line 134: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_rotate(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 137: n k
            loc.newVar("k");
            // M line 138: s k=r#e(n)+1
            loc.set("k", MValue.add(MValue.mod(loc.get("r"), loc.get(MTree.key("e", loc.get("n")))), "1"));
            // M line 139: q:$$collision(k,y,x)
            if (MValue.truth(L_collision(true, loc.get("k"), loc.get("y"), loc.get("x")))) {
                return "";
            }
            // M line 140: s r=k
            loc.set("r", loc.get("k"));
            // M line 141: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_fall(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("k", _a0);
            // M line 144: n c
            loc.newVar("c");
            // M line 145: i $$collision(r,y+1,x) q:$q 1 q
            MValue.test = MValue.truth(L_collision(true, loc.get("r"), MValue.add(loc.get("y"), "1"), loc.get("x")));
            if (MValue.test) {
                if (MValue.truth((_wv ? "1" : "0"))) {
                    return "1";
                }
                return "";
            }
            // M line 146: s y=y+1
            loc.set("y", MValue.add(loc.get("y"), "1"));
            // M line 147: d:$g(k) score(1)
            if (MValue.truth(loc.getOr("k", ""))) {
                L_score(false, "1", null);
            }
            // M line 148: q:$q 0 q
            if (MValue.truth((_wv ? "1" : "0"))) {
                return "0";
            }
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_right(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 150: q:$$collision(r,y,x+1)  s x=x+1 q
            if (MValue.truth(L_collision(true, loc.get("r"), loc.get("y"), MValue.add(loc.get("x"), "1")))) {
                return "";
            }
            loc.set("x", MValue.add(loc.get("x"), "1"));
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_left(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 151: q:$$collision(r,y,x-1)  s x=x-1 q
            if (MValue.truth(L_collision(true, loc.get("r"), loc.get("y"), MValue.sub(loc.get("x"), "1")))) {
                return "";
            }
            loc.set("x", MValue.sub(loc.get("x"), "1"));
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_collision(boolean _wv, String _a0, String _a1, String _a2) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("r", _a0);
            loc.bindParam("y", _a1);
            loc.bindParam("x", _a2);
            // M line 154: n i,j,q
            loc.newVar("i");
            loc.newVar("j");
            loc.newVar("q");
            // M line 155: s q=0
            loc.set("q", "0");
            // M line 156: f i=1:1:4 q:q  f j=1:1:4 q:q  s:$g(e(n,r,j,i))&($g(n(y+j,x+i))!(y+j>h!(x+i>w!(x+i<1)))) q=1
            {
                String _step4 = "1";
                String _end4 = "4";
                loc.set("i", "1");
                while (MValue.inRange(loc.get("i"), _step4, _end4)) {
                    if (MValue.truth(loc.get("q"))) {
                        break;
                    }
                    {
                        String _step3 = "1";
                        String _end3 = "4";
                        loc.set("j", "1");
                        while (MValue.inRange(loc.get("j"), _step3, _end3)) {
                            if (MValue.truth(loc.get("q"))) {
                                break;
                            }
                            if (MValue.truth(MValue.and(loc.getOr(MTree.key("e", loc.get("n"), loc.get("r"), loc.get("j"), loc.get("i")), ""), MValue.or(loc.getOr(MTree.key("n", MValue.add(loc.get("y"), loc.get("j")), MValue.add(loc.get("x"), loc.get("i"))), ""), MValue.or(MValue.gt(MValue.add(loc.get("y"), loc.get("j")), loc.get("h")), MValue.or(MValue.gt(MValue.add(loc.get("x"), loc.get("i")), loc.get("w")), MValue.lt(MValue.add(loc.get("x"), loc.get("i")), "1"))))))) {
                                loc.set("q", "1");
                            }
                            loc.set("j", MValue.add(loc.get("j"), _step3));
                        }
                    }
                    loc.set("i", MValue.add(loc.get("i"), _step4));
                }
            }
            // M line 157: q q
            return loc.get("q");
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_lock(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 160: n i,j
            loc.newVar("i");
            loc.newVar("j");
            // M line 161: f i=1:1:4 q:q  f j=1:1:4 q:q  s:$g(e(n,r,j,i)) n(y+j,x+i)=1
            {
                String _step6 = "1";
                String _end6 = "4";
                loc.set("i", "1");
                while (MValue.inRange(loc.get("i"), _step6, _end6)) {
                    if (MValue.truth(loc.get("q"))) {
                        break;
                    }
                    {
                        String _step5 = "1";
                        String _end5 = "4";
                        loc.set("j", "1");
                        while (MValue.inRange(loc.get("j"), _step5, _end5)) {
                            if (MValue.truth(loc.get("q"))) {
                                break;
                            }
                            if (MValue.truth(loc.getOr(MTree.key("e", loc.get("n"), loc.get("r"), loc.get("j"), loc.get("i")), ""))) {
                                loc.set(MTree.key("n", MValue.add(loc.get("y"), loc.get("j")), MValue.add(loc.get("x"), loc.get("i"))), "1");
                            }
                            loc.set("j", MValue.add(loc.get("j"), _step5));
                        }
                    }
                    loc.set("i", MValue.add(loc.get("i"), _step6));
                }
            }
            // M line 162: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_clear(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 165: n c,i,j,q
            loc.newVar("c");
            loc.newVar("i");
            loc.newVar("j");
            loc.newVar("q");
            // M line 166: s c=0
            loc.set("c", "0");
            // M line 167: f j=h:-1:1 d
            {
                String _step9 = "-1";
                String _end9 = "1";
                loc.set("j", loc.get("h"));
                while (MValue.inRange(loc.get("j"), _step9, _end9)) {
                    _blk6: {
                        boolean _tst6 = MValue.test;
                        loc.pushFrame();
                        try {
                            // M line 168: s q=0
                            loc.set("q", "0");
                            // M line 169: f i=1:1:w i '$g(n(j,i)) s q=1 q
                            {
                                String _step7 = "1";
                                String _end7 = loc.get("w");
                                loc.set("i", "1");
                                while (MValue.inRange(loc.get("i"), _step7, _end7)) {
                                    MValue.test = MValue.truth(MValue.not(loc.getOr(MTree.key("n", loc.get("j"), loc.get("i")), "")));
                                    if (MValue.test) {
                                        loc.set("q", "1");
                                        break;
                                    }
                                    loc.set("i", MValue.add(loc.get("i"), _step7));
                                }
                            }
                            // M line 170: q:q
                            if (MValue.truth(loc.get("q"))) {
                                break _blk6;
                            }
                            // M line 171: f i=j:-1:1 k n(i) m n(i)=n(i-1)
                            {
                                String _step8 = "-1";
                                String _end8 = "1";
                                loc.set("i", loc.get("j"));
                                while (MValue.inRange(loc.get("i"), _step8, _end8)) {
                                    loc.kill(MTree.key("n", loc.get("i")));
                                    loc.merge(MTree.key("n", loc.get("i")), MTree.key("n", MValue.sub(loc.get("i"), "1")));
                                    loc.set("i", MValue.add(loc.get("i"), _step8));
                                }
                            }
                            // M line 172: s j=j+1,c=c+1
                            loc.set("j", MValue.add(loc.get("j"), "1"));
                            loc.set("c", MValue.add(loc.get("c"), "1"));
                            // M line 173: d redraw
                            L_redraw(false);
                        } finally {
                            loc.popFrame();
                            MValue.test = _tst6;
                        }
                    }
                    loc.set("j", MValue.add(loc.get("j"), _step9));
                }
            }
            // M line 174: i c d
            MValue.test = MValue.truth(loc.get("c"));
            if (MValue.test) {
                _blk7: {
                    boolean _tst7 = MValue.test;
                    loc.pushFrame();
                    try {
                        // M line 175: d score($s(c=4:800,1:i*200-100*lv))
                        L_score(false, (MValue.truth(MValue.eq(loc.get("c"), "4")) ? "800" : MValue.truth("1") ? MValue.mul(MValue.sub(MValue.mul(loc.get("i"), "200"), "100"), loc.get("lv")) : MValue.selectNone()), null);
                        // M line 176: s lc=lc+c
                        loc.set("lc", MValue.add(loc.get("lc"), loc.get("c")));
                        // M line 177: i lv*10'>lc d score(,1) s lc=0
                        MValue.test = MValue.truth(MValue.not(MValue.gt(MValue.mul(loc.get("lv"), "10"), loc.get("lc"))));
                        if (MValue.test) {
                            L_score(false, null, "1");
                            loc.set("lc", "0");
                        }
                    } finally {
                        loc.popFrame();
                        MValue.test = _tst7;
                    }
                }
            }
            // M line 178: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_exit(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 181: n s
            loc.newVar("s");
            // M line 182: s s=mt_"09  Piotr Koper <piotr.koper@gmail.com>09 8 h2tps:2/github.com/pkoper"
            loc.set("s", MValue.concat(loc.get("mt"), "09  Piotr Koper <piotr.koper@gmail.com>09 8 h2tps:2/github.com/pkoper"));
            // M line 183: d cls d write(.s,dh/2-3,dw/2-24) h 1 r *s:0 r *s:4
            L_cls(false);
            L_write(false, loc.ref("s"), MValue.sub(MValue.div(loc.get("dh"), "2"), "3"), MValue.sub(MValue.div(loc.get("dw"), "2"), "24"));
            Terminal.hang("1");
            loc.set("s", Terminal.readChar("0"));
            loc.set("s", Terminal.readChar("4"));
            // M line 184: d cls u $p:echo
            L_cls(false);
            Terminal.echo(true);
            // M line 185: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_intro(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 188: n s
            loc.newVar("s");
            // M line 189: s s=mt_"9 9 8 Mumtris for GT.M0"
            loc.set("s", MValue.concat(loc.get("mt"), "9 9 8 Mumtris for GT.M0"));
            // M line 190: d cls h 1 d write(.s,dh/2-3,dw/2-24) h 1
            L_cls(false);
            Terminal.hang("1");
            L_write(false, loc.ref("s"), MValue.sub(MValue.div(loc.get("dh"), "2"), "3"), MValue.sub(MValue.div(loc.get("dw"), "2"), "24"));
            Terminal.hang("1");
            // M line 191: d ticks
            L_ticks(false);
            // M line 192: d cls
            L_cls(false);
            // M line 193: r s:0
            loc.set("s", Terminal.readLine("0"));
            // M line 194: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_cls(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 197: d pos(0,0,1)
            L_pos(false, "0", "0", "1");
            // M line 198: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_pos(boolean _wv, String _a0, String _a1, String _a2) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("y", _a0);
            loc.bindParam("x", _a1);
            loc.bindParam("c", _a2);
            // M line 201: i ansi d
            MValue.test = MValue.truth(loc.get("ansi"));
            if (MValue.test) {
                _blk8: {
                    boolean _tst8 = MValue.test;
                    loc.pushFrame();
                    try {
                        // M line 203: w $c(27)_"[1;1f",!,$c(27)_"["_(y\1+1)_";"_(x\1+1)_"f"
                        System.out.print(MValue.concat(MValue.chr("27"), "[1;1f"));
                        System.out.println();
                        System.out.print(MValue.concat(MValue.concat(MValue.concat(MValue.concat(MValue.concat(MValue.chr("27"), "["), MValue.add(MValue.idiv(loc.get("y"), "1"), "1")), ";"), MValue.add(MValue.idiv(loc.get("x"), "1"), "1")), "f"));
                        // M line 204: w:$g(c) $c(27)_"[2J"
                        if (MValue.truth(loc.getOr("c", ""))) {
                            System.out.print(MValue.concat(MValue.chr("27"), "[2J"));
                        }
                    } finally {
                        loc.popFrame();
                        MValue.test = _tst8;
                    }
                }
            }
            // M line 205: e  d
            if (!MValue.test) {
                _blk9: {
                    boolean _tst9 = MValue.test;
                    loc.pushFrame();
                    try {
                        // M line 206: u $p:(x=x:y=y)
                        Terminal.moveTo(loc.get("x"), loc.get("y"));
                        // M line 207: u:$g(c) $p:clearscreen
                        if (MValue.truth(loc.getOr("c", ""))) {
                            Terminal.clearScreen();
                        }
                    } finally {
                        loc.popFrame();
                        MValue.test = _tst9;
                    }
                }
            }
            // M line 208: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_over(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 211: n s
            loc.newVar("s");
            // M line 212: s s="2 8_9 9 6 8_0 /2 5_/5_4 5_3 4_3 \5_2 \3_2 2_ 9_2_0/3 \2 3_\2_2 \2 /5 \_/ 2_ \3 /3 |3 \2 \/ 2/ 2_ \_2 2_ \0\4 \_\2 \/ 2_ \|2 Y Y2 \2 3_/2 /4 |4 \3 /\2 3_/|2 | \/0 \6_2 (4_2 /2_|_|2 /\3_2 > \7_2 /\_/2 \3_2 >2_|08 \/5 \/6 \/5 \/9  \/9  \/0"
            loc.set("s", "2 8_9 9 6 8_0 /2 5_/5_4 5_3 4_3 \\5_2 \\3_2 2_ 9_2_0/3 \\2 3_\\2_2 \\2 /5 \\_/ 2_ \\3 /3 |3 \\2 \\/ 2/ 2_ \\_2 2_ \\0\\4 \\_\\2 \\/ 2_ \\|2 Y Y2 \\2 3_/2 /4 |4 \\3 /\\2 3_/|2 | \\/0 \\6_2 (4_2 /2_|_|2 /\\3_2 > \\7_2 /\\_/2 \\3_2 >2_|08 \\/5 \\/6 \\/5 \\/9  \\/9  \\/0");
            // M line 213: d cls,write(.s,dh/2-3,dw/2-32) h 1 r *s:0 r *s:2
            L_cls(false);
            L_write(false, loc.ref("s"), MValue.sub(MValue.div(loc.get("dh"), "2"), "3"), MValue.sub(MValue.div(loc.get("dw"), "2"), "32"));
            Terminal.hang("1");
            loc.set("s", Terminal.readChar("0"));
            loc.set("s", Terminal.readChar("2"));
            // M line 214: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_write(boolean _wv, String _a0, String _a1, String _a2) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("s", _a0);
            loc.bindParam("y", _a1);
            loc.bindParam("x", _a2);
            // M line 217: n i,j,l,c,d
            loc.newVar("i");
            loc.newVar("j");
            loc.newVar("l");
            loc.newVar("c");
            loc.newVar("d");
            // M line 218: d pos(y,x)
            L_pos(false, loc.get("y"), loc.get("x"), null);
            // M line 219: s l=$l(s) f i=1:1:l d
            loc.set("l", MValue.length(loc.get("s")));
            {
                String _step11 = "1";
                String _end11 = loc.get("l");
                loc.set("i", "1");
                while (MValue.inRange(loc.get("i"), _step11, _end11)) {
                    _blk10: {
                        boolean _tst10 = MValue.test;
                        loc.pushFrame();
                        try {
                            // M line 220: s c=$e(s,i)
                            loc.set("c", MValue.extract(loc.get("s"), loc.get("i")));
                            // M line 221: i c?1N d
                            MValue.test = MValue.truth(MValue.matches(loc.get("c"), "(?s)(?:[0-9]){1}"));
                            if (MValue.test) {
                                _blk11: {
                                    boolean _tst11 = MValue.test;
                                    loc.pushFrame();
                                    try {
                                        // M line 222: i 'c s y=y+1 d pos(y,x) q
                                        MValue.test = MValue.truth(MValue.not(loc.get("c")));
                                        if (MValue.test) {
                                            loc.set("y", MValue.add(loc.get("y"), "1"));
                                            L_pos(false, loc.get("y"), loc.get("x"), null);
                                            break _blk11;
                                        }
                                        // M line 223: s d=$e(s,i+1) f j=1:1:c w d
                                        loc.set("d", MValue.extract(loc.get("s"), MValue.add(loc.get("i"), "1")));
                                        {
                                            String _step10 = "1";
                                            String _end10 = loc.get("c");
                                            loc.set("j", "1");
                                            while (MValue.inRange(loc.get("j"), _step10, _end10)) {
                                                System.out.print(loc.get("d"));
                                                loc.set("j", MValue.add(loc.get("j"), _step10));
                                            }
                                        }
                                        // M line 224: s i=i+1
                                        loc.set("i", MValue.add(loc.get("i"), "1"));
                                    } finally {
                                        loc.popFrame();
                                        MValue.test = _tst11;
                                    }
                                }
                            }
                            // M line 225: e  w c
                            if (!MValue.test) {
                                System.out.print(loc.get("c"));
                            }
                        } finally {
                            loc.popFrame();
                            MValue.test = _tst10;
                        }
                    }
                    loc.set("i", MValue.add(loc.get("i"), _step11));
                }
            }
            // M line 226: d pos(0,0)
            L_pos(false, "0", "0", null);
            // M line 227: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_help(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 230: n i,x,l,j
            loc.newVar("i");
            loc.newVar("x");
            loc.newVar("l");
            loc.newVar("j");
            // M line 231: s i=9 f x="MOVE: LEFT, RIGHT","TURN: UP","DROP: SPACE","","FILL: F","GRID: G","HELP: H","","QUIT: ESC, Q" d pos(dh/2-(h/2)+i,dw/2+(3*w/2+3)) d  s i=i+1
            loc.set("i", "9");
            for (String _val13 : new String[] { "MOVE: LEFT, RIGHT", "TURN: UP", "DROP: SPACE", "", "FILL: F", "GRID: G", "HELP: H", "", "QUIT: ESC, Q" }) {
                loc.set("x", _val13);
                L_pos(false, MValue.add(MValue.sub(MValue.div(loc.get("dh"), "2"), MValue.div(loc.get("h"), "2")), loc.get("i")), MValue.add(MValue.div(loc.get("dw"), "2"), MValue.add(MValue.div(MValue.mul("3", loc.get("w")), "2"), "3")), null);
                _blk12: {
                    boolean _tst12 = MValue.test;
                    loc.pushFrame();
                    try {
                        // M line 232: i hl w x
                        MValue.test = MValue.truth(loc.get("hl"));
                        if (MValue.test) {
                            System.out.print(loc.get("x"));
                        }
                        // M line 233: e  s l=$l(x) f j=1:1:l w " "
                        if (!MValue.test) {
                            loc.set("l", MValue.length(loc.get("x")));
                            {
                                String _step12 = "1";
                                String _end12 = loc.get("l");
                                loc.set("j", "1");
                                while (MValue.inRange(loc.get("j"), _step12, _end12)) {
                                    System.out.print(" ");
                                    loc.set("j", MValue.add(loc.get("j"), _step12));
                                }
                            }
                        }
                    } finally {
                        loc.popFrame();
                        MValue.test = _tst12;
                    }
                }
                loc.set("i", MValue.add(loc.get("i"), "1"));
            }
            // M line 234: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_fill(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 236: q $s(fl=1:"[#]",fl=2:"[+]",1:"[ ]")
            return (MValue.truth(MValue.eq(loc.get("fl"), "1")) ? "[#]" : MValue.truth(MValue.eq(loc.get("fl"), "2")) ? "[+]" : MValue.truth("1") ? "[ ]" : MValue.selectNone());
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_draw(boolean _wv, String _a0, String _a1, String _a2, String _a3, String _a4) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("n", _a0);
            loc.bindParam("r", _a1);
            loc.bindParam("y", _a2);
            loc.bindParam("x", _a3);
            loc.bindParam("o", _a4);
            // M line 239: n i,j
            loc.newVar("i");
            loc.newVar("j");
            // M line 240: s x=3*x+mx+1,y=y+my
            loc.set("x", MValue.add(MValue.add(MValue.mul("3", loc.get("x")), loc.get("mx")), "1"));
            loc.set("y", MValue.add(loc.get("y"), loc.get("my")));
            // M line 241: f i=1:1:4 i y+i>my f j=1:1:4 d pos(y+i-1,3*(j-1)+x) w $s($g(e(n,r,i,j)):$$fill,$g(o):"   ",1:"")
            {
                String _step15 = "1";
                String _end15 = "4";
                loc.set("i", "1");
                while (MValue.inRange(loc.get("i"), _step15, _end15)) {
                    MValue.test = MValue.truth(MValue.gt(MValue.add(loc.get("y"), loc.get("i")), loc.get("my")));
                    if (MValue.test) {
                        {
                            String _step14 = "1";
                            String _end14 = "4";
                            loc.set("j", "1");
                            while (MValue.inRange(loc.get("j"), _step14, _end14)) {
                                L_pos(false, MValue.sub(MValue.add(loc.get("y"), loc.get("i")), "1"), MValue.add(MValue.mul("3", MValue.sub(loc.get("j"), "1")), loc.get("x")), null);
                                System.out.print((MValue.truth(loc.getOr(MTree.key("e", loc.get("n"), loc.get("r"), loc.get("i"), loc.get("j")), "")) ? L_fill(true) : MValue.truth(loc.getOr("o", "")) ? "   " : MValue.truth("1") ? "" : MValue.selectNone()));
                                loc.set("j", MValue.add(loc.get("j"), _step14));
                            }
                        }
                    }
                    loc.set("i", MValue.add(loc.get("i"), _step15));
                }
            }
            // M line 242: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_step(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 244: q 0.85**lv*sb+(0.1*lv)
            return MValue.add(MValue.mul(MValue.pow(".85", loc.get("lv")), loc.get("sb")), MValue.mul(".1", loc.get("lv")));
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_score(boolean _wv, String _a0, String _a1) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("s", _a0);
            loc.bindParam("l", _a1);
            // M line 247: s:$g(s) sc=sc+s
            if (MValue.truth(loc.getOr("s", ""))) {
                loc.set("sc", MValue.add(loc.get("sc"), loc.get("s")));
            }
            // M line 248: i $g(l) s lv=lv+l,st=$$step
            MValue.test = MValue.truth(loc.getOr("l", ""));
            if (MValue.test) {
                loc.set("lv", MValue.add(loc.get("lv"), loc.get("l")));
                loc.set("st", L_step(true));
            }
            // M line 249: d pos(dh/2-(h/2)+2,dw/2+(3*w/2+3)) w "SCORE: ",sc
            L_pos(false, MValue.add(MValue.sub(MValue.div(loc.get("dh"), "2"), MValue.div(loc.get("h"), "2")), "2"), MValue.add(MValue.div(loc.get("dw"), "2"), MValue.add(MValue.div(MValue.mul("3", loc.get("w")), "2"), "3")), null);
            System.out.print("SCORE: ");
            System.out.print(loc.get("sc"));
            // M line 250: d pos(dh/2-(h/2)+3,dw/2+(3*w/2+3)) w "LEVEL: ",lv
            L_pos(false, MValue.add(MValue.sub(MValue.div(loc.get("dh"), "2"), MValue.div(loc.get("h"), "2")), "3"), MValue.add(MValue.div(loc.get("dw"), "2"), MValue.add(MValue.div(MValue.mul("3", loc.get("w")), "2"), "3")), null);
            System.out.print("LEVEL: ");
            System.out.print(loc.get("lv"));
            // M line 251: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_preview(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 254: d draw(ne,1,4-e(ne,1),-5,1)
            L_draw(false, loc.get("ne"), "1", MValue.sub("4", loc.get(MTree.key("e", loc.get("ne"), "1"))), "-5", "1");
            // M line 255: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_stack(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 258: n i,j,x,y
            loc.newVar("i");
            loc.newVar("j");
            loc.newVar("x");
            loc.newVar("y");
            // M line 259: s x=mx+1,y=my
            loc.set("x", MValue.add(loc.get("mx"), "1"));
            loc.set("y", loc.get("my"));
            // M line 260: f i=1:1:h f j=1:1:w i $g(n(i,j)) d pos(y+i-1,3*(j-1)+x) w $$fill
            {
                String _step17 = "1";
                String _end17 = loc.get("h");
                loc.set("i", "1");
                while (MValue.inRange(loc.get("i"), _step17, _end17)) {
                    {
                        String _step16 = "1";
                        String _end16 = loc.get("w");
                        loc.set("j", "1");
                        while (MValue.inRange(loc.get("j"), _step16, _end16)) {
                            MValue.test = MValue.truth(loc.getOr(MTree.key("n", loc.get("i"), loc.get("j")), ""));
                            if (MValue.test) {
                                L_pos(false, MValue.sub(MValue.add(loc.get("y"), loc.get("i")), "1"), MValue.add(MValue.mul("3", MValue.sub(loc.get("j"), "1")), loc.get("x")), null);
                                System.out.print(L_fill(true));
                            }
                            loc.set("j", MValue.add(loc.get("j"), _step16));
                        }
                    }
                    loc.set("i", MValue.add(loc.get("i"), _step17));
                }
            }
            // M line 261: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_matrix(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 264: n i,j
            loc.newVar("i");
            loc.newVar("j");
            // M line 265: f i=0:1:h-1 d
            {
                String _step19 = "1";
                String _end19 = MValue.sub(loc.get("h"), "1");
                loc.set("i", "0");
                while (MValue.inRange(loc.get("i"), _step19, _end19)) {
                    _blk13: {
                        boolean _tst13 = MValue.test;
                        loc.pushFrame();
                        try {
                            // M line 266: d pos(my+i,mx) w "|" f j=1:1:w w $s(gr:" . ",1:"   ")
                            L_pos(false, MValue.add(loc.get("my"), loc.get("i")), loc.get("mx"), null);
                            System.out.print("|");
                            {
                                String _step18 = "1";
                                String _end18 = loc.get("w");
                                loc.set("j", "1");
                                while (MValue.inRange(loc.get("j"), _step18, _end18)) {
                                    System.out.print((MValue.truth(loc.get("gr")) ? " . " : MValue.truth("1") ? "   " : MValue.selectNone()));
                                    loc.set("j", MValue.add(loc.get("j"), _step18));
                                }
                            }
                            // M line 267: w "|"
                            System.out.print("|");
                        } finally {
                            loc.popFrame();
                            MValue.test = _tst13;
                        }
                    }
                    loc.set("i", MValue.add(loc.get("i"), _step19));
                }
            }
            // M line 268: d pos(my+h,mx) w "|" f j=1:1:w*3 w "~"
            L_pos(false, MValue.add(loc.get("my"), loc.get("h")), loc.get("mx"), null);
            System.out.print("|");
            {
                String _step20 = "1";
                String _end20 = MValue.mul(loc.get("w"), "3");
                loc.set("j", "1");
                while (MValue.inRange(loc.get("j"), _step20, _end20)) {
                    System.out.print("~");
                    loc.set("j", MValue.add(loc.get("j"), _step20));
                }
            }
            // M line 269: w "|",!
            System.out.print("|");
            System.out.println();
            // M line 270: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_dev(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 273: n x,i
            loc.newVar("x");
            loc.newVar("i");
            // M line 274: zsh "d":x
            loc.kill(MTree.key("x", "D"));
            loc.set(MTree.key("x", "D", "1"), Terminal.zshowDevice());
            // M line 275: s i="" f  s i=$o(x("D",i)) q:i=""  d:(x("D",i)[$p)
            loc.set("i", "");
            while (true) {
                loc.set("i", loc.order(MTree.key("x", "D", loc.get("i"))));
                if (MValue.truth(MValue.eq(loc.get("i"), ""))) {
                    break;
                }
                if (MValue.truth(MValue.contains(loc.get(MTree.key("x", "D", loc.get("i"))), Terminal.principal()))) {
                    _blk14: {
                        boolean _tst14 = MValue.test;
                        loc.pushFrame();
                        try {
                            // M line 276: s dw=$p($p(x("D",i),"WIDTH=",2)," ",1),dh=$p($p(x("D",i),"LENG=",2)," ",1)
                            loc.set("dw", MValue.piece(MValue.piece(loc.get(MTree.key("x", "D", loc.get("i"))), "WIDTH=", "2"), " ", "1"));
                            loc.set("dh", MValue.piece(MValue.piece(loc.get(MTree.key("x", "D", loc.get("i"))), "LENG=", "2"), " ", "1"));
                        } finally {
                            loc.popFrame();
                            MValue.test = _tst14;
                        }
                    }
                }
            }
            // M line 277: q
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_elements(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 285: s e=7
            loc.set("e", "7");
            // M line 287: s e(1)=2,e(1,1)=2
            loc.set(MTree.key("e", "1"), "2");
            loc.set(MTree.key("e", "1", "1"), "2");
            // M line 288: s (e(1,1,2,1),e(1,1,2,2),e(1,1,2,3),e(1,1,2,4))=1
            {
                String _v = "1";
                loc.set(MTree.key("e", "1", "1", "2", "1"), _v);
                loc.set(MTree.key("e", "1", "1", "2", "2"), _v);
                loc.set(MTree.key("e", "1", "1", "2", "3"), _v);
                loc.set(MTree.key("e", "1", "1", "2", "4"), _v);
            }
            // M line 289: s (e(1,2,1,2),e(1,2,2,2),e(1,2,3,2),e(1,2,4,2))=1
            {
                String _v = "1";
                loc.set(MTree.key("e", "1", "2", "1", "2"), _v);
                loc.set(MTree.key("e", "1", "2", "2", "2"), _v);
                loc.set(MTree.key("e", "1", "2", "3", "2"), _v);
                loc.set(MTree.key("e", "1", "2", "4", "2"), _v);
            }
            // M line 291: s e(2)=4,e(2,1)=2
            loc.set(MTree.key("e", "2"), "4");
            loc.set(MTree.key("e", "2", "1"), "2");
            // M line 292: s (e(2,1,1,1),e(2,1,2,1),e(2,1,2,2),e(2,1,2,3))=1
            {
                String _v = "1";
                loc.set(MTree.key("e", "2", "1", "1", "1"), _v);
                loc.set(MTree.key("e", "2", "1", "2", "1"), _v);
                loc.set(MTree.key("e", "2", "1", "2", "2"), _v);
                loc.set(MTree.key("e", "2", "1", "2", "3"), _v);
            }
            // M line 293: s (e(2,2,1,2),e(2,2,1,3),e(2,2,2,2),e(2,2,3,2))=1
            {
                String _v = "1";
                loc.set(MTree.key("e", "2", "2", "1", "2"), _v);
                loc.set(MTree.key("e", "2", "2", "1", "3"), _v);
                loc.set(MTree.key("e", "2", "2", "2", "2"), _v);
                loc.set(MTree.key("e", "2", "2", "3", "2"), _v);
            }
            // M line 294: s (e(2,3,2,1),e(2,3,2,2),e(2,3,2,3),e(2,3,3,3))=1
            {
                String _v = "1";
                loc.set(MTree.key("e", "2", "3", "2", "1"), _v);
                loc.set(MTree.key("e", "2", "3", "2", "2"), _v);
                loc.set(MTree.key("e", "2", "3", "2", "3"), _v);
                loc.set(MTree.key("e", "2", "3", "3", "3"), _v);
            }
            // M line 295: s (e(2,4,1,2),e(2,4,2,2),e(2,4,3,1),e(2,4,3,2))=1
            {
                String _v = "1";
                loc.set(MTree.key("e", "2", "4", "1", "2"), _v);
                loc.set(MTree.key("e", "2", "4", "2", "2"), _v);
                loc.set(MTree.key("e", "2", "4", "3", "1"), _v);
                loc.set(MTree.key("e", "2", "4", "3", "2"), _v);
            }
            // M line 297: s e(3)=4,e(3,1)=2
            loc.set(MTree.key("e", "3"), "4");
            loc.set(MTree.key("e", "3", "1"), "2");
            // M line 298: s (e(3,1,1,3),e(3,1,2,1),e(3,1,2,2),e(3,1,2,3))=1
            {
                String _v = "1";
                loc.set(MTree.key("e", "3", "1", "1", "3"), _v);
                loc.set(MTree.key("e", "3", "1", "2", "1"), _v);
                loc.set(MTree.key("e", "3", "1", "2", "2"), _v);
                loc.set(MTree.key("e", "3", "1", "2", "3"), _v);
            }
            // M line 299: s (e(3,2,1,2),e(3,2,2,2),e(3,2,3,2),e(3,2,3,3))=1
            {
                String _v = "1";
                loc.set(MTree.key("e", "3", "2", "1", "2"), _v);
                loc.set(MTree.key("e", "3", "2", "2", "2"), _v);
                loc.set(MTree.key("e", "3", "2", "3", "2"), _v);
                loc.set(MTree.key("e", "3", "2", "3", "3"), _v);
            }
            // M line 300: s (e(3,3,2,1),e(3,3,2,2),e(3,3,2,3),e(3,3,3,1))=1
            {
                String _v = "1";
                loc.set(MTree.key("e", "3", "3", "2", "1"), _v);
                loc.set(MTree.key("e", "3", "3", "2", "2"), _v);
                loc.set(MTree.key("e", "3", "3", "2", "3"), _v);
                loc.set(MTree.key("e", "3", "3", "3", "1"), _v);
            }
            // M line 301: s (e(3,4,1,1),e(3,4,1,2),e(3,4,2,2),e(3,4,3,2))=1
            {
                String _v = "1";
                loc.set(MTree.key("e", "3", "4", "1", "1"), _v);
                loc.set(MTree.key("e", "3", "4", "1", "2"), _v);
                loc.set(MTree.key("e", "3", "4", "2", "2"), _v);
                loc.set(MTree.key("e", "3", "4", "3", "2"), _v);
            }
            // M line 303: s e(4)=1,e(4,1)=2
            loc.set(MTree.key("e", "4"), "1");
            loc.set(MTree.key("e", "4", "1"), "2");
            // M line 304: s (e(4,1,1,1),e(4,1,1,2),e(4,1,2,1),e(4,1,2,2))=1
            {
                String _v = "1";
                loc.set(MTree.key("e", "4", "1", "1", "1"), _v);
                loc.set(MTree.key("e", "4", "1", "1", "2"), _v);
                loc.set(MTree.key("e", "4", "1", "2", "1"), _v);
                loc.set(MTree.key("e", "4", "1", "2", "2"), _v);
            }
            // M line 306: s e(5)=2,e(5,1)=3
            loc.set(MTree.key("e", "5"), "2");
            loc.set(MTree.key("e", "5", "1"), "3");
            // M line 307: s (e(5,1,2,2),e(5,1,2,3),e(5,1,3,1),e(5,1,3,2))=1
            {
                String _v = "1";
                loc.set(MTree.key("e", "5", "1", "2", "2"), _v);
                loc.set(MTree.key("e", "5", "1", "2", "3"), _v);
                loc.set(MTree.key("e", "5", "1", "3", "1"), _v);
                loc.set(MTree.key("e", "5", "1", "3", "2"), _v);
            }
            // M line 308: s (e(5,2,1,2),e(5,2,2,2),e(5,2,2,3),e(5,2,3,3))=1
            {
                String _v = "1";
                loc.set(MTree.key("e", "5", "2", "1", "2"), _v);
                loc.set(MTree.key("e", "5", "2", "2", "2"), _v);
                loc.set(MTree.key("e", "5", "2", "2", "3"), _v);
                loc.set(MTree.key("e", "5", "2", "3", "3"), _v);
            }
            // M line 310: s e(6)=4,e(6,1)=2
            loc.set(MTree.key("e", "6"), "4");
            loc.set(MTree.key("e", "6", "1"), "2");
            // M line 311: s (e(6,1,1,2),e(6,1,2,1),e(6,1,2,2),e(6,1,2,3))=1
            {
                String _v = "1";
                loc.set(MTree.key("e", "6", "1", "1", "2"), _v);
                loc.set(MTree.key("e", "6", "1", "2", "1"), _v);
                loc.set(MTree.key("e", "6", "1", "2", "2"), _v);
                loc.set(MTree.key("e", "6", "1", "2", "3"), _v);
            }
            // M line 312: s (e(6,2,1,2),e(6,2,2,2),e(6,2,2,3),e(6,2,3,2))=1
            {
                String _v = "1";
                loc.set(MTree.key("e", "6", "2", "1", "2"), _v);
                loc.set(MTree.key("e", "6", "2", "2", "2"), _v);
                loc.set(MTree.key("e", "6", "2", "2", "3"), _v);
                loc.set(MTree.key("e", "6", "2", "3", "2"), _v);
            }
            // M line 313: s (e(6,3,2,1),e(6,3,2,2),e(6,3,2,3),e(6,3,3,2))=1
            {
                String _v = "1";
                loc.set(MTree.key("e", "6", "3", "2", "1"), _v);
                loc.set(MTree.key("e", "6", "3", "2", "2"), _v);
                loc.set(MTree.key("e", "6", "3", "2", "3"), _v);
                loc.set(MTree.key("e", "6", "3", "3", "2"), _v);
            }
            // M line 314: s (e(6,4,1,2),e(6,4,2,1),e(6,4,2,2),e(6,4,3,2))=1
            {
                String _v = "1";
                loc.set(MTree.key("e", "6", "4", "1", "2"), _v);
                loc.set(MTree.key("e", "6", "4", "2", "1"), _v);
                loc.set(MTree.key("e", "6", "4", "2", "2"), _v);
                loc.set(MTree.key("e", "6", "4", "3", "2"), _v);
            }
            // M line 316: s e(7)=2,e(7,1)=3
            loc.set(MTree.key("e", "7"), "2");
            loc.set(MTree.key("e", "7", "1"), "3");
            // M line 317: s (e(7,1,2,1),e(7,1,2,2),e(7,1,3,2),e(7,1,3,3))=1
            {
                String _v = "1";
                loc.set(MTree.key("e", "7", "1", "2", "1"), _v);
                loc.set(MTree.key("e", "7", "1", "2", "2"), _v);
                loc.set(MTree.key("e", "7", "1", "3", "2"), _v);
                loc.set(MTree.key("e", "7", "1", "3", "3"), _v);
            }
            // M line 318: s (e(7,2,1,2),e(7,2,2,1),e(7,2,2,2),e(7,2,3,1))=1
            {
                String _v = "1";
                loc.set(MTree.key("e", "7", "2", "1", "2"), _v);
                loc.set(MTree.key("e", "7", "2", "2", "1"), _v);
                loc.set(MTree.key("e", "7", "2", "2", "2"), _v);
                loc.set(MTree.key("e", "7", "2", "3", "1"), _v);
            }
            // M line 319: q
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
