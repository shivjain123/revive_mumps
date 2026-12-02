 SET a="start"
 DO change(.a)
 WRITE a,!
 DO keep(a)
 WRITE a,!
 SET t(1)="x",t(2)="y"
 DO fill(.t)
 WRITE $GET(t(1)),t(2),t(3),!
 SET n(5)="five"
 SET d=n(5)
 DO deep(.d)
 SET n(5)=d,n(5,"k")=d("k")
 WRITE n(5),"|",n(5,"k"),!
 DO twice(.a)
 WRITE a,!
 QUIT
change(v) SET v="changed" QUIT
keep(v) SET v="lost" QUIT
fill(arr) SET arr(3)="z" KILL arr(1) QUIT
deep(r) SET r="deeper",r("k")="kid" QUIT
bang(v) SET v=v_"!" QUIT
twice(p) DO bang(.p) DO bang(.p) QUIT