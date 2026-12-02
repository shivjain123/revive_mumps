 SET a=5,b=10
 WRITE 2+3*4,!
 WRITE a<b,!
 WRITE a>b,!
 WRITE a'=b,!
 WRITE 1+1=2,!
 WRITE 5>3>1,!
 WRITE 7\2," ",7#2," ",-7#3,!
 WRITE "ab"_"cd"_a,!
 WRITE 1/2,!
 IF a<b,b>9 WRITE "both",!
 IF a>b!(b>9) WRITE "or",!
 WRITE:a<b "post yes",!
 WRITE:a>b "post no",!
 SET z=0
 SET:a=5 z=1
 WRITE z,!
 WRITE '0,'1,!