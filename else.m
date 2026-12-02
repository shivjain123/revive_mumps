 SET x=5
 IF x>3 WRITE "big",!
 ELSE  WRITE "small",!
 IF x>9 WRITE "huge",!
 ELSE  WRITE "not huge",!
 IF x=5 DO
 . IF x>100 WRITE "never",!
 ELSE  WRITE "else after block",!
 DO sub
 ELSE  WRITE "else after call",!
 WRITE "done",!
 QUIT
sub
 IF 0 WRITE "no",!
 QUIT