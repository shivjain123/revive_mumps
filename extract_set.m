 SET s="abcde"
 SET $EXTRACT(s,2)="X"
 WRITE s,!
 SET $E(s,7)="Z"
 WRITE s,"|",$LENGTH(s),!
 SET $E(s,1)=""
 WRITE s,!
 SET m=493
 SET o="    "
 FOR i=1:1:4 SET $E(o,5-i)=m#8,m=m\8
 WRITE o,!
 SET b=""
 SET n=258
 FOR i=2:-1:1 SET $ZE(b,i)=$ZCH(n#256),n=n\256
 WRITE $LENGTH(b)," ",$ASCII(b,1)," ",$ASCII(b,2),!
 WRITE $ASCII($ZCH(0)_"x"),!