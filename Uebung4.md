# Aufgabe 1 

IPv4-Header:   
    Internet Protocol Version: 4  
    Header Length: 20 Bytes  
    Type of Service(Differentiated Services Field) 0x00(DSCP: CS0, ECN: Not-ECT)  
    Total Length: 40  
    Identification: 0xf2f3 (62195)  
    Flags 0x2, Don't fragment  
    Fragment offset: 0  
    Time to live: 128  
    protocol TCP (6)  
    Header checksum: 0x0000  
    Source Address: 192.168.88.19  
    Destination Address: 20.44.10.122  

TCP-Paket:  
    Source Port: 4514  
    Destination Port: 443  
    Sequence Number: 2  
    Acknowledgment Number: 2  
    Header Length: 20 Bytes  
    Flags: 0x010 (ACK)  
    Window: 1021  
    Checksum: 0x377c  

UDP-Paket:  
    Source Port: 53  
    Destination Port: 55033  
    Length: 40  
    Checksum: 0x3cb5

# Aufgabe 2
## a)
103.161.122.83/18, wobei 103.161.122.83 die eigentliche IPv4-Adresse ist und die 18 angibt, wie lang der Netzwerkteil
dieser Adresse ist.   
Die Subnetzmaske dieser Adresse hätte also an den ersten 18 Bits eines und danach nullen, da sie mit den einsen
ebenfalls die Länge des Netzteils angibt.  
Für die Broadcast Adresse setzt man alle Bits der IPv4-Adresse, die nicht zum Netzwerkteil gehören, also die Host-Bits
auf 1.  
Die Netzwerkadresse bekommt man, indem man den Host-Bits auf null setzt. Dann bleibt so zu sagen nur noch der
Netzwerkteil der Adresse übrig.

## b)

(i) 172.16.45.200/20  
Subnetzmaske: 11111111.11111111.11110000.00000000  
Broadcastadresse: 172.16.47.255  
Netzwerkadresse: 172.16.32.0

(ii) 192.168.14.77/26  
Subnetzmaske: 11111111.11111111.11111111.11000000  
Broadcastadresse: 192.168.14.127  
Netzwerkadresse: 192.128.14.64  

(iii) 10.55.201.19/13
Subnetzmaske: 11111111.11111000.00000000.00000000  
Broadcastadresse: 10.55.255.255  
Netzwerkadresse: 10.24.0.0

## c) 

103.161.122.83/18 hat die Netzwerkadresse: 103.161.64.0  
103.161.193.83/18 hat die Netzwerkadresse: 103.161.192.0  
Damit sind die beiden Adressen nicht im gleichen Netz.

# Aufagbe 4

Es sind bei der Verbindung keine Probleme aufgetreten. Ich habe den Server gestartet und die andere Person konnte sich 
wie erwartet verbinden. Ich habe selbst auch noch einen CLient verbunden, um auch das Würflespiel zu testen, was auch 
funktioniert hat. 
