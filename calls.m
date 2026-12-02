 SET total=0
 DO addten
 DO addten
 WRITE "Total: ",total,!
 FOR i=1:1:10 IF i>3 QUIT
 WRITE "Stopped at ",i,!
 QUIT
addten
 SET total=total+10
 QUIT