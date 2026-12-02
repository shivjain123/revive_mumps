 SET e=$&posix.gmtime(0,.sec,.min,.hour,.mday,.mon,.year,.wday,.yday,.isdst)
 WRITE e," ",year," ",mon+1," ",mday," ",hour,":",min,":",sec," wday=",wday," yday=",yday," dst=",isdst,!
 SET e=$&posix.gmtime(951782400,.s2,.n2,.h2,.d2,.o2,.y2,.w2,.j2,.z2)
 WRITE y2+1900,"-",o2+1,"-",d2," wday=",w2," yday=",j2,!
 SET e=$&posix.gmtime(86399,.s3,.n3,.h3,.d3,.o3,.y3,.w3,.j3,.z3)
 WRITE h3,":",n3,":",s3,!
 SET e=$&posix.localtime($&posix.time(),.s4,.n4,.h4,.d4,.o4,.y4,.w4,.j4,.z4)
 WRITE e," ",y4+1900>2025,!
 SET e=$&posix.gmtime(0,.x)
 WRITE "not reached",!