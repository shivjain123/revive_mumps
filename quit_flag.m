 WRITE $$f(),!
 DO f
 WRITE $$g(),!
 WRITE "after",!
 QUIT
f() QUIT:$QUIT "value"
 WRITE "called as DO",!
 QUIT
g() SET x=1
h() QUIT:$QUIT "from h"
 QUIT