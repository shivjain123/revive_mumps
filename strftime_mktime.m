 SET e=$&posix.gmtime(951782400,.s,.n,.h,.d,.o,.y,.w,.j,.z)
 SET fmt="%A, %d %B %Y %H:%M:%S (day %j)"
 SET e=$&posix.strftime(.fmt,s,n,h,d,o,y,w,j,z,.out)
 WRITE out,!
 SET f2="%a %b %e %y|%I:%M:%S %p|%j|%F %T|%D|%R|%%"
 SET e=$&posix.strftime(.f2,7,5,13,3,0,124,3,2,0,.out2)
 WRITE out2,!
 SET t=$&posix.mktime(0,0,0,1,0,100,0,0,0)
 SET e=$&posix.localtime(t,.s5,.n5,.h5,.d5,.o5,.y5,.w5,.j5,.z5)
 WRITE y5+1900,"-",o5+1,"-",d5," ",h5,":",n5,":",s5,!
 SET t2=$&posix.mktime(0,0,0,32,0,100,0,0,0)
 SET e=$&posix.localtime(t2,.s6,.n6,.h6,.d6,.o6,.y6,.w6,.j6,.z6)
 WRITE o6+1,"-",d6,!
 SET fb="%Q"
 SET e=$&posix.strftime(.fb,0,0,0,1,0,100,0,0,0,.bad)
 WRITE "not reached",!