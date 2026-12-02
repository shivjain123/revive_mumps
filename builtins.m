 SET s="hello world"
 WRITE $LENGTH(s),!
 WRITE $EXTRACT(s,1,5),"|",$EXTRACT(s,7),"|",$E(s),!
 WRITE $PIECE("a,b,c",",",2),"|",$P("a,b,c",",",2,3),!
 WRITE $LENGTH("a,b,c",","),!
 WRITE $GET(nothing),"|",$G(nothing,"default"),!
 SET x=5
 WRITE $GET(x),!
 WRITE $SELECT(x>9:"big",x>3:"medium",1:"small"),!
 WRITE $ASCII("A"),"|",$CHAR(72,105),!
 SET t(1)="a",t(5)="b",t("z")="c"
 SET k=""
 FOR  SET k=$ORDER(t(k)) QUIT:k=""  WRITE k," "
 WRITE !
 WRITE $LENGTH(""),!