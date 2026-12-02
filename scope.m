 SET x=1
 DO inner
 WRITE "x after: ",x,!
 QUIT
inner
 NEW x
 SET x=99
 WRITE "x inside: ",x,!
 QUIT