# Bezbednost veb servisa - Zadatak 2

#IDOR (Insecure Direct Object Reference)
- Onemogućeno je korisniku da promenom reviewId kroz URL pristupa recenzijama koje su vezane za drugog korisnika
- Ovo je odradjeno u ReviewControlleru 

#Brute-Force zaštita
- Nakon 3 neuspela pokušaja logovanja, zaključava se opcija logovanja na 2 minuta.
- Nisam znao kako da ubacim proveru za pogrešan mail (nisam znao za šta da vežem zabranu logovanja), tako da sam napravio da se logovanje blokira nakon 3 pogrešne lozinke za određeni email

#Frontend obaveštenja
- Na frontendu (`websec-ui`) dodata je logika u `login.js` koja prepoznaje kada je nalog zaključan i obaveštava korisnika o tome.

