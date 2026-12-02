 WRITE $LENGTH($$zbit(5,4)),!
 SET a=$$zbit(12,4),b=$$zbit(10,4)
 WRITE $ASCII($ZBITAND(a,b),5),!
 WRITE $ZBITAND(a,b)=$$zbit(8,4),!
 WRITE $ZBITAND(a,a)=a,!
 WRITE $ZBITAND(a,$$zbit(3,4))=$$zbit(0,4),!
 WRITE $ZM(2),!
 WRITE $ZM(13),!
 WRITE $ZM(9999),!
 WRITE $ZBITAND(a,"xy"),!
 WRITE "not reached",!
 QUIT
zbit(n,l)
 NEW i,b
 FOR i=l:-1:1 SET $ZE(b,i)=$ZCH(n#256),n=n\256
 QUIT $ZCH(0)_b