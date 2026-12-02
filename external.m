 WRITE $&posix.time()>1700000000,!
 SET t=$&posix.time()
 WRITE t>0,!
 SET a=$&posix.time()
 HANG 1
 SET b=$&posix.time()
 WRITE b-a>0,!
 WRITE 1&1,!
 DO &posix.nothere(.x,5)
 WRITE "not reached",!