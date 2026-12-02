 USE $P:escape
 READ *a
 WRITE a," ",$LENGTH($ZB)," ",$ASCII($EXTRACT($ZB,3)),!
 READ *b
 WRITE b," ",$LENGTH($ZB),!
 READ *c
 WRITE c," ",$LENGTH($ZB),!