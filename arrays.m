 SET i=2
 SET a(1)=10,a(2)=20,a(i+1)=30
 WRITE a(1)," ",a(2)," ",a(3),!
 SET b(1,"x")=5
 SET k="x"
 WRITE b(1,k),!
 SET d("1")="same"
 WRITE d(1),!
 SET ^T(i*5)="ten"
 WRITE ^T(10),!
 SET n=a(i)+a(i+1)
 WRITE n,!