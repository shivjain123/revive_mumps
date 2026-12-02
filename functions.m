 WRITE "double of 4: ",$$double(4),!
 WRITE "sum: ",$$add(2,3)+1,!
 DO greet("Asha")
 DO falls
 SET x=10
 DO shadow(5)
 WRITE "x still ",x,!
 QUIT
double(n) QUIT n*2
add(a,b) QUIT a+b
greet(name)
 WRITE "hello ",name,!
 QUIT
shadow(x)
 WRITE "inside x ",x,!
 QUIT
falls
 WRITE "first",!
second
 WRITE "second",!
 QUIT