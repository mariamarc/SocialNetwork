MAP - Lab3
Name: Marc Antonia-Maria    Group: 223

1. Rularea programului

- Configuration: src/main/resources/config.properties
- Data files:    data/users.txt, data/friendships.txt
- Run:           Main (console application)

Data file formats:
- UTF-8
- o entitate per linie
- campuri separate prin ';'
- users:        id;firstName;lastName
- friendships:  id1;id2;dateTime (ex. pentru datetime: 2026-10-19T10:30)

Id-ul prieteniei este un tuplu format din id-urile celor doi useri, primul id fiind tot timpul cel mai mic. 
Tot timpul liniile "id1;id2;..." si "id2;id1;..."  descriu aceeași prietenie.


2. Funcționarea fabricii RepositoryFactory

RepositoryFactory este singura clasa care știe concret ce repositories exista. Are o metoda pentru fiecare tip de repository:
createUserRepository(validator) si createFriendshipRepository(validator); ambele returnează tipul abstract Repository<ID,E>.
Tipul repository-ului se citește din fișierul config.properties:
  repository.type = MEMORY | FILE | DATABASE
  users.file, friendships.file (FILE)
  db.url, db.user, db.password (DATABASE)

Tipul este citit o singura data si nu se schimba pe timpul rulării aplicației, deci ambele repository-uri pentru entități folosesc același tip. O valoarea care nu exista sau care nu este recunoscută arunca RepoException cu un mesaj clar.

MEMORY   -> InMemoryRepository
FILE     -> UserFileRepository, FriendshipFileRepository
DATABASE -> UserDbRepository, FriendshipDbRepository (skeleton-ul doar; fiecare metoda arunca UnsupportedOperationException)

Pentru a folosi baza de date, este necesară implementarea metodelor din repository-urile care țin de bazele de date si de a schimba tipul repository-ului din config.properties: epository.type=DATABASE. Service, UI si Main nu se schimba deoarece ele depinde de interfața Repository si nu conțin "new" pe clase concrete de Repository.


3. Fișiere lipsa si linii corupte

Fisiere lipsa:
Aplicația începe cu un repository gol, iar la prima salvare cu succes in repository, se creează fișierul in care se adăuga si entitatea introdusă.

Linii corupte sau invalide:
Încărcarea din fișiere (loadData()) se opreste in cazul întâlnirii unei linii corupte sau invalide, aruncând RepoException împreună cu un mesaj text in care descrie problema si linia din fișier la care s-a întâlnit pricina.

Cazurile corupte sau invalide pot fi următoarele: număr incorect de câmpuri, id nenumeric, data si ora invalide, eșuare a validatorului (nume gol, prietenie cu el însuși), id duplicat.

Am ales sa ma opresc direct si sa nu continui sa încarc din fișier celelalte linii deoarece datele care tocmai au fost omise vor dispărea si nu se vor mai putea recupera. Oprirea directă insinuează ca linia corupta sau invalida din fișier trebuie sa fie reparată si omite încărcările de date parțiale. 


4. Prelucrarea exceptiilor 

- ValidationException, ServiceException, RepoException sunt unchecked
  (extind RuntimeException). RepoException cuprinde IOException,
  NumberFormatException si DateTimeParseException folosind constructorul (String message, Throwable cause);
- Argumentele nule arunca IllegalArgumentException direct care nu este cuprins de o excepție creată anume;
- Exceptiile unchecked sunt documentate cu @throws atât in specificații, cât si in Javadoc si nu sunt declarate in clauzele metodelor
- Excepțiile sunt "prinse" doar in UI si Main, arătând un mesaj. Fără blocuri empty catch, fără catch(Exception) sau catch(Throwable), fără printStackTrace()

5. Validarea

Validatorul se apelează in interiorul repository-urilor in metodele save si update pentru a nu lasă date invalide a intra direct in ele, indiferent de tipul de repository. Validatoarele verifica o entitate anume. Regulile care țin de implicarea mai multor entități aparțin de Service: ambii useri trebuie sa exista pentru a crea o prietenie, ștergerea unui user consta prima data in ștergerea prietenilor sale si de-abia apoi ștergerea lui. Repository-ul obliga ca id-ul sa fie unic: daca id-ul deja exista, save returnează entitatea existenta, iar Service-ul o transforma într-o excepție (ServiceException). 
O exceptie apare: FriendshipValidator depinde de Repository<User> deoarece verifica daca userii exista sau nu; s-a adăugat aceasta dependență deoarece atunci când într-un fișier unde exista prietenii, vrea sa se verifice daca userii exista în timpul in care se încarcă datele.

6. Simple Factory vs Abstract Factory

Deși folosirea unui Abstract Factory ar respecta Open-Closed Principle, in cod se folosește un Simple Factory deoarece momentan exista doar 3 tipuri de repository si doua entități pentru care se creează astfel de repository-uri. Pentru a schimba într-un Abstract Factory, singura modificare ar fi schimbarea codului in RepositoryFactory si inițializarea Factory-ului in Main, plus crearea claselor FileRepositoryFactory, DbRepositoryFactory, etc.

7. Design principles and patterns

SOLID principles
- DIP: Service-urile si UI-ul depind de interfața Repository, nu de repository-uri concrete precum UserFileRepository etc;
- OCP: o noua entitate sau o noua implementare de repository pot fi adăugate fără a modifica codul din Service, ci simplu creand noi clase;
- SRP: Clasele entități dețin date, validatoarele validează, repository-urile stochează, service-urile gestionează logica avansata, UI-ul se ocupa de datele date de user, iar Factory-ul se ocupa de crearea repository-urilor;
- LSP: InMemoryRepository si AbstractFileRepository urmaresc contractul dat de interfața Repository (ex: delete(null) arunca IllegalArgumentException), deci se pot înlocui unele pe altele. La fel si in cazul repository-urilor de baze de date, insa doar atunci când vor fi implementate metodele sale complet.

Patterns
- Factory (Simple Factory): RepositoryFactory
- Template Method: AbstractFileRepository defineste citirea si scrierea din fișier; subclasele sale implementează metodele extractEntity si createEntityAsString
- Strategy: Validator<T> cu implementări separate per entitate, injectat in repository
- Decorator: folosirea Buffered Reader/Writer 

De asemenea, s-a respectat Item 19: AbstractFileRepository încarcă datele in constructorul sau folosind metoda loadData() care apelează metoda abstracta extractEntity; este safe deoarece subclasele sale când fac override la extractEntity nu folosesc atributele personale.

8. Alte decizii legate de design

- Friendship este o noua entitate deoarece reprezintă o relație many-to-many întreb useri si conține de asemenea date care țin de prietenie precum data începerii prieteniei. Aceasta relație nu ar fi putut fi stocată pur si simplu într-o lista ca atribut in clasa User; User nu are nicio lista care conține prietenii; prietenii unui user sunt calculați dinamic cu ajutorul metodei getFriends(id) din FriendshipService;
- Data prietenei este setate de Service (LocalDateTime.now()), nu scrisă de la tastatura de către user. Când se încarcă date din fișier, data stocată este folosită;
- Algoritmii legați de comunități țin de FriendshipService; se folosește o lista de adiacenta creată din apelul funcției getFriends() la fiecare apel pentru a se reprezenta graful, nodurile sale fiind userii. 

