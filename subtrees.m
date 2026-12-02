 SET a(1)="one",a(1,1)="child",a(2)="two"
 KILL a(1)
 WRITE $GET(a(1)),"|",$GET(a(1,1)),"|",a(2),!
 SET b(1)="x",b(1,"k")="sub",b(2)="y"
 MERGE c(5)=b(1)
 WRITE c(5),"|",c(5,"k"),!
 MERGE c(5)=b(2)
 WRITE c(5),"|",c(5,"k"),!
 SET n(1,1)="A",n(2,1)="B",n(3,1)="C"
 FOR i=3:-1:2 KILL n(i) MERGE n(i)=n(i-1)
 WRITE n(1,1),n(2,1),n(3,1),!
 KILL n(1)
 MERGE n(2)=n(1)
 WRITE n(2,1),!