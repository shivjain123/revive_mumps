 SET total=0
 FOR i=1:1:5 DO
 . IF i=2 QUIT
 . SET total=total+i
 WRITE "total: ",total,!
 SET n=0
 FOR  SET n=n+1 QUIT:n>3
 WRITE "n: ",n,!
 IF total>10 DO
 . WRITE "big",!
 . DO inner
 QUIT
inner
 WRITE "in inner",!
 QUIT