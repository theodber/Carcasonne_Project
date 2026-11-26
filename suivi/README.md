- Masper Adriano
- Malengé Nathan
- Debeer Theo
- Wartelle Kloée

## Explication du projet

Ce projet est une implémentation du jeu Carcassonne en java, avec une partie réseau qui gère les clients et les serveurs.

## Lancement

Puisque Carcassonne est une librairie, il faut l'installer avec la commande dans le dépôt **carcassonne** : 
> mvn clean install

Puis dans **carcassonne_connection**, il faut compiler le code avec :
> mvn clean compile

Avant de lancer l'arbitre, il faut vérifier que le reflecteur soit lancé, avec la commande suivante dans le dossier **reflector-linux-x64** : 
> ./reflector

Puis pour lancer le *MainArbitre* :
> mvn exec:java -Dexec.args="numberOfPlayers"

où numberOfPlayers est le nombre de joueurs attendu (par exemple 3 ou 4).

Puis une fois le reflecteur et l'arbitre lancés, les joueurs peuvent se connecter au réflecteur comme ceci dans le dossier **control_reflector/python** :
> python3 client.py

(vérifier que aioconsole soit installé avec **pip install aioconsole**)
Enfin pour se connecter à la partie en cours, ils lancent la commande :
> id_player ENTERS

(à noter que la partie se lancera quand le nombre de joueurs connecté aura atteint celui spécifié dans l'arbitre)

## Comment jouer

Pour les joueurs, la commande principale est le PLACES, par exemple pour placer la tuile c0-f-c1-f à la position 0:0 en mettant un meeple sur la 1ère ville:
> id_joueur PLACES c0-f-c1-f 0:0 0:0

Le 1er argument de PLACES correspond à la tuile à placer, le deuxième aux coordonnées, et le 3 ième (qui peut être ville) au placement de meeple. Le 1er nombre correspond à quelle segment de la tuile, on souhaite placer le meeple (de 0 à 3), et le 2ième dans le cas où le bord à plusieurs segment, lequel (donc de 0 à 2).

## Rapport rétrospectif 

Globalement, nous avons réussi à mettre en place:
- un moteur de jeu fonctionnel (plateau, tours, pose de tuiles, pose de meeples, score),
- une architecture orientée objets qui reste extensible (OCP),
- des tests unitaires sur les classes les plus complexes,
- une séparation entre la librairie de jeu (`carcassonne`) et la partie connexion/arbitre (`carcassonne_connection`).

### Ce que nous avons fait et validé

- Modélisation du plateau avec une structure `Map<Position, Tile>` plutôt qu'une matrice fixe.
  - Pourquoi ce choix: le plateau de Carcassonne s'étend de manière infinie.
  - Ainsi la recherche de voisins, les positions libres et les vérifications de placement sont plus faciles.

- Mise en place des règles de placement:
  - vérification de compatibilité des bords entre tuiles voisines,
  - gestion des voisins directs et diagonaux selon le besoin (pose classique vs monastère),
  - gestion des tuiles non plaçables.

- Implémentation de la pioche (`TileDeck`) et du déroulement de partie dans `Game`:
  - don de tuile,
  - tours de joueurs,
  - gestion de fin de partie,
  - score intermédiaire et score de fin.

- Travail important sur la modélisation des segments (`Segment`, `SegmentPart`, `City`, `Field`, `Road`, `Monastery`) et leur fusion entre tuiles adjacentes.
  - Pourquoi ce choix: C'est la partie important du jeu Carcassonne (mélangent de structures, attribution des points, rendu des meeples).
  - Ainsi nous avons une meilleure cohérence entre placement, complétion et scoring.

- Tests unitaires ajoutés et augmenté au fur et a mesure (`BoardTest`, `GameTest`, `TileTest`, `CityTest`, `FieldTest`, `RoadTest`, etc.).
  - Intégration continue 

### Difficultés rencontrées

- Compréhension des règles de Carcassonne.
  - Certaines règles (complétion, voisinages, scoring de fin, cas particuliers des champs) sont complexes et ont nécessité plusieurs essais.

- Conception orientée objet pas immédiate.
  - Nous avons changé plusieurs fois d'approche (notamment autour de `Segment` / `SegmentPart`, gestion des edges et fusion), avant d'arriver à une version suffisamment propre.

- Équilibre entre propreté du code et avancement fonctionnel.
  - Nous avons parfois accepté des compromis pour faire avancer la logique, puis refactoré ensuite.

- Partie réflecteur / arbitre.
  - Nous avons perdu du temps sur un problème qui venait du réflecteur non à jour, ce qui a compliqué le diagnostic lors de la séparation entre la librairie et la connexion.

### Ce qu'on a fait comme compromis 

- Priorité au moteur de règles plutôt qu'à l'interface.
  - Nous avons choisi d'abord de respecter la logique du jeu (placement, segments, scoring, tests), car sans cela une interface ne serait qu'une couche inutile.

- Architecture modulaire en deux dépôts/projets.
  - Cela a ajouté de la complexité, mais rend le coeur du jeu réutilisable indépendamment du mode d'exécution.

- Couverture de tests progressive.
  - Nous avons concentré les tests sur les classes "importantes" en priorité, puis élargi.

### Ce qu'on n'a pas réussi à faire

- Interface graphique.
  - C'était identifié comme une chose importante pour la compréhension et la démonstration du jeu, mais nous ne l'avons pas implémentée car cela s'averait trop difficile. 

## Explication de carcassonne_connection

### TileParser

TileParser est une classe qui est utilisée de manière statique : sa méthode principale (parseTile) est donc utilisée comme ceci : TileParser.parseTile(...).

Son but est de permettre le parsing du texte que le protocoleHandler recevra quand les joueurs feront un PLACES.
Ainsi parseTile reçoit la *description* de la tuile et sa position sur le plateau, et crée la tuile correspondante.

Pour ce faire, elle utilise plusieurs méthodes intermédiaires : parseEdge qui va parser chaque *edge* dans la description, donc les lettres et chiffres entre deux tirets (par exemple f0-r-f1).

Et pour ce faire, 2 méthodes : 
  - getOrCreatePath
  - getOrCreateZone

A noter que c'est getOrCreate car à chaque description, il n'y a pas forcément une création, par exemple dans c-f1-c-f2, malgré le fait que c apparait 2 fois, il n'est créé qu'une seule fois, pour le 3ieme edge, la méthode getOrCreateZone va simplement renvoyer la city déjà créée.

### GameClient

GameClient est ce qui permet la communication réseau. C'est lui qui gère la connexion physique (via WebSocket) avec le réflecteur. 

Son rôle est de maintenir la liaison et de s'assurer que les messages soient correctement transmis et reçus par le MainArbitre :

- Dans sa méthode onOpen, il annonce l'entrée de l'arbitre au réflecteur avec la commande ENTERS.

- Il regarde les messages provenant du réflecteur. Comme les messages peuvent arriver en plusieurs morceaux, il utilise un messageBuffer pour reconstruire le texte complet avant de le donner au ProtocolHandler pour traitement.

- Il utilise sendMessage pour envoyer ses décisions au monde extérieur (offres de tuiles, blâmes, scores).

- Grâce à un CountDownLatch, il peut bloquer le programme principal jusqu'à ce que la connexion soit fermée, évitant ainsi que l'arbitre ne s'arrête en pleine partie.

### ProtocolHandler

ProtocolHandler est le "cerveau" de l'arbitre. Son rôle est d'interpréter les messages textuels bruts pour les transformer en actions de jeu, et inversement, de transformer l'état du jeu en messages du protocole.

- Avec handleMessage, il va apprendre qui parle (senderId) et surtout à quelle commande le message correspond (PLACES, LEAVES, ENTERS). Il ignore les commentaires et ses propres messages.

- Avant que la partie ne commence, il surveille les messages ENTERS et LEAVES pour tenir à jour la liste des joueurs connectés. Il utilise notifyAll() pour réveiller le programme principal à chaque modification des joueurs (un qui se connecte ou part).

- Validation des coups (handlePlayerPlacement) : C'est ici qu'il utilise TileParser. Quand un joueur envoie un PLACES, le handler :

   - Vérifie si c'est bien au tour de ce joueur.

   - Demande à TileParser de créer la tuile à partir de la description.

   - Tente de placer la tuile sur le plateau (game.playOfferedTile).

   - Si le placement est impossible, il renvoie un BLAMES au joueur fautif.

- Orchestration des tours (checkAndOfferNext) : Après chaque coup valide, il vérifie si la partie est finie. Sinon, il tire la tuile suivante et envoie un message OFFERS pour désigner le prochain joueur.

Fin de partie : Une fois la pioche vide ou le jeu bloqué, il déclenche le calcul des scores finaux et distribue les points via des messages SCORES avant de clore la session avec CLOSES.

### MainArbitre
A l'origine, la 1ière version du MainArbitre ne permettait d'avoir que 2 joueurs avec comme nom, joueur1 et joueur2 : 
```java 
List<Player> players = new ArrayList<>();
players.add(new Player("joueur1"));
players.add(new Player("joueur2"));

String[] tileDescs = {"c-f-c1-f", "f-f-f-f:A", "c-frf-frf-f","c-c-f-f", "frf-frf-frf-frf", "C-frf0-f0rf-C", "f-c0-f-c9", "f1-c-f2-c"};

List<Tile> tiles = new ArrayList<>();
for (int i = 0; i < 3; i++) {
    String desc = tileDescs[i % 8];
    tiles.add(TileParser.parseTile(desc, new Position(0, 0)));
}

Game game = new Game(players, tiles);

String refereeId = "arbitre"; 
ProtocolHandler protocolHandler = new ProtocolHandler(game, refereeId);
GameClient client = new GameClient(protocolHandler, refereeId);
```
De ce fait, les 2 joueurs devaient se connecter au reflecteur avant le MainArbitre, et avoir ces noms.
Cette gestion là est également due au fait que le ProtocolHandler ne gérait pas les messages ENTERS, seulement PLACES.

Une fois que le ProtocolHandler a pu gérer les messages ENTERS avec une liste des joueurs se connectant, le MainArbitre a donc dû être modifié :
Le jeu ne peut plus être créé avant le protocolHandler, il fallait donc d'abord modifer le protocolHandler pour qu'il ne prenne plus le jeu dans son constructeur, mais donc grâce à un setter.

Grâce à cela, on a eu un MainArbitre où le nombre de joueurs ET leur nom est variable : 

```java 
String refereeId = "arbitre"; 
ProtocolHandler protocolHandler = new ProtocolHandler(refereeId);
GameClient client = new GameClient(protocolHandler, refereeId);

protocolHandler.setNetworkClient(client);
List<Player> players = protocolHandler.getConnectedPlayerNames();
Game game = new Game(players, tiles);

```

A noter que seuls les joueurs se connectant au reflecteur et ayant rentré la commande ENTERS seront dans le jeu.

Sauf que cette version avait un souci : la liste des joueurs était récuperée juste après avoir `set` le client dans le protocolHandler. Elle était donc souvent incomplète voir vide car les messages ENTERS n'avaient pas le temps d'être traités.

Il a donc fallu ajouter un délai entre les 2 pour qu'on soit sûr que tous les ENTERS soient traités. Pour ce faire on avait utilisé un sleep : 
```java
try {
    Thread.sleep(2000); 
} catch (InterruptedException e) {
    e.printStackTrace();
}
List<Player> players = protocolHandler.getPlayers();
```

Evidemment cette solution n'était pas satifaisante, pour éviter cela, on a décidé de changer de manière de fonctionnement : 
Le MainArbitre se lancera avant la connection des joueurs (les ENTERS), avec en paramètre le nombre de joueurs attendus. Ainsi dans le main, tant que le nombre de joueurs connectés est inférieur au nombre de joueurs attendus, il attend (utilisation de wait).
Donc dans ProtocolHandler la seule différence est qu'il notifie le wait quand il y a une connection (et déconnection) pour qu'il reteste l'inégalité.

Voici donc la boucle dans le MainArbitre :
```java 
synchronized (protocolHandler) {
  while (protocolHandler.getPlayers().size() < numberOfPlayers) {
    try {
      System.out.println("En attente de " + (numberOfPlayers - protocolHandler.getPlayers().size()) + " joueurs");
      protocolHandler.wait();
    } catch (InterruptedException e) {
      e.printStackTrace();
    }
  }
}
List<Player> players = protocolHandler.getPlayers();
Game game = new Game(players, tiles);
protocolHandler.setGame(game);
```

Voici à quoi ressemble l'éxécution du main avec 2 joueurs (qui ont joué) :
![capture d'écran du main](./capture_main.png)

## Journal de bord

### Semaine 1

Nous avons pris connaissance du sujet, créé le groupe git et le dépôt git avec le readme.
Nous avons essayé de comprendre le reflécteur mais ça n'est pas encore très clair.
Nous avons commencé un uml pour le jeu, nous avons fait uniquement le plateau et ses éléments pour l'instant.

![Premier UML](./uml/uml1.png "Premier uml")

(Adriano) Pour le réflécteur, le premier commit permet juste de voir comment se passe la connection avec le reflecteur. Ensuite, des fonctions pour écrire au réflecteur et recevoir des messages ont été faite, puisqu'on les fait en même temps, ils doivent être asynchrone.

Ensuite, en utilisant la librairie websocket, on a pu faire en sorte que les 2 fonctions se lancent en même temps. Et on utilise la librairie aioconsole pour avoir un input également asynchrone car sinon il bloquait.

### Semaine 2

Certaines classes simples ont été créées. Il nous reste à comprendre encore certains points notamment par rapport aux règles du jeu. Les `ElementCity` sont des _strategy_. Si il y a un blason, la bonne lettre sera représentée et le nombre de points aussi. Nous avons commencé à écrire les `Segment`, pour nous, un segment est un endroit d'une tuile ou l'on peut placer un meeple (c'est à dire un element que l'on peut posséder). Il nous reste à voir comment on fait pour différencier un segment simple ou plusieurs segments qui constituent un élément entier (comme une ville).

![Deuxième UML](./uml/uml2.png "Deuxième uml")

(Adriano) Ensuite, en utilisant la librairie websocket, on a pu faire en sorte que les 2 fonctions se lancent en même temps. Et on utilise la librairie aioconsole pour avoir un input également asynchrone car sinon il bloquait.

(Adriano) Le close ne fonctionnait pas car l'exception où la connection est fermé n'était pas gérée lors de l'écriture.

Tous les segments ont un début d'implémentation (il reste des choses à ajouter). Les `Path` et les `Zone` sont `Eadgable` c'est-à-dire qu'ils peuvent être sur un bord (`Edge`). Les `City` ont le nom de leur élément (blazon) et 2 points + le bonus de leur élément (blazon aussi).

`Path` abstrait et ses implémentations `Road` et `Stream` pour représenter routes et rivières sur les bords de tuile.

Beaucoup de réflexion sur le sujet notamment sur l'implémentation qui va surement changer encore.

Creation de la class edge pour séparer une tuile en 4 coté

Connexion de city avec le fait d'avoir un blason ou pas

Pour le control_reflector en javascript, pour installer les modules nécessaires :
`npm install`

Pour lancer le client et le connecter au réflecteur :
`nodemon`, ou `node client.js`, ou`npm run start`

Pour lancer le replayer/recorder :
`nodemon replayer.js/recorder.js`ou `node replayer.js/recorder.js`

Le client, replayer et recorder en javascript font des choses équivalentes que ceux en python.

### Semaine 3

Creation de la class Player pour gérer les joueurs

Création de plusieurs classes notamment Tile. Certaines idées et implémentation ont été changées. On ne met pas d'orientation à un `Edge`. De plus, nous avons choisi de mettre 4 attributs à une `Tile` plutôt qu'une liste, cela permet de gérer mieux les rotations de tuile. Dans `Tile`, nous avons créer une méthode pour tourner une tuile dans le sens des aiguilles d'une montre.
Pour les `Edge` nous avons décidé de ne pas faire d'interface `Edgeable`. En effet, cela compliqué beaucoup le reste. Ainsi, nous avons préféré faire une classe abstraite `Edge` avec les bords simples et ceux traversés par des voies. Cela respecte mieux les principes SOLID car nous pourrons ajouter par exemple d'autres `Edge`.

Création de la classe `Player`, un joueur possède un nombre défini de meeples (peut-être le faire plus global pour pouvoir modifier le nombre de meeples attribué au départ) et des segments. Quelques changements pour les zones.

Pour gérer les segments, nous allons changer la classe abstraite `Segment` par une `SegmentPart` qui sera une partie d'un bord en quelques sortes. Ainsi, on aurait des segments qui sont des éléments entiers (par exemple, une ville complétée) et cela permettrait de comptabiliser correctement les points (car on a des points seulement si le segment est entier). Un segment est une liste de `SegmentPart`.

Nous avons modifié un peu les `Zone` c'est-à-dire ajouté des toString et faire en sorte qu'une Zone puisse avoir un numéro, on le gère dans la classe Zone pour faciliter mais les numéros seront set dans les tuiles (car des conditions etc).

Les `SimpleEdge` et `PathEdge` sont faits, pour l'instant il ne s'agit que de toString.

Problème : on peut pas placer les meeples sur les rivieres donc on doit changer notre conception un peu

![Troisième UML](./uml/uml3.png "Troisième uml")

(Pour Kloée): refaire correctement l'UML, commencer des tests.
(Pour Adriano): faire maven pour au moins les tests.
(Pour Théo): chercher des idées pour `Segment` et `SegmentPart` et essayer de commencer un peu à implémenter.
(Pour Nathan): regarder le `Game`

Pour carcassonne :

- Pour compiler le code

> mvn compile

- Pour lancer les tests

> mvn test

De plus, la pipeline sur gitlab est faite et semble fonctionner.

Pour la classe Game, je pense que le mieux est de ne pas faire de board, en tous cas pas de matrice car le plateau de jeu de carcassonne ne fonctionne pas comme ca.
Je pense qu'on devrait faire Board = Map<(x,y), Tile>, et des methodes en plus, par exemple :

- neighbors(x,y) qui renvoie tous les voisins de la tile coordonnée x,y
- canPlace(tile, x, y), qui permet de savoir si on peut placer la tile a cette position, en se basant sur les voisins
- isOccupied(x,y) on a compris
- place(tile, x,y)qui place la tile sur la coordonée x,y
  Et d'autres encore.

### Semaine 4

On pense que les segmentPart devraient avoir les coordonnées de la tuile où ils se trouvent, ainsi quand une tuile est placé, elle donne ses coordonnées à ses parts.

Nous avons transformé les `Path` en une _interface_ car les `Stream` ne sont pas des `SegmentPart` mais les `Road` si donc on ne peut pas faire hériter les `Path` de `SegmentPart`.

Nous avons créé des méthodes `connectable` dans les `Edge` pour vérifier que 2 edges peuvent être connectés. Lorsqu'il ne s'agit que d'un edge simple, on a juste à tester que l'edge à connecter est aussi un edge simple et qu'il s'agit de la même zone. Lorsqu'il s'agit d'un edge traversé d'une route, il faut que la zone1 du premier soit du même type que la zone2 du deuxième et inversement, et que le path soit le même.

Dans chaque zone, il nous faut une méthode `truc` qui va rendre le meeple si le segment est complet. Il faut différencier le rendu du meeple et le comptage des points qui est différent (voir les segmentParts qui ramènent des points uniquement quand la partie est finie, d'autres quand le segment est complet et d'autres avec les 2). De plus, un champ à la base ne ramène aucun point donc on le change à zéro.

![Quatrième UML](./uml/uml4.png "Quatrième uml")

(Adriano) faire des tests (sauf ceux de board) (par exemple ceux de segment)

(Kloée) commencer les isComplete de chaque SegmentPart et les méthodes qui rendent les meeples (réfléchir ce que c'est vraiment un isComplete, un rendu de points et un rendu de meeples)

(Nathan et Théo) Board et BoardTest à départager

On a changé la logique de getAllNeighors : avant on renvoyait tous les voisins possibles, (même en diagonale) maintenant on ne renvoie que les voisins directs (haut, bas, gauche, droite). Cela simplifie beaucoup la logique de canPlace.
Pour le monastere on aura besoin d'avoir les voisins en diagonale, donc on a créé une méthode retrieveAllNeighbors qui renvoie tous les voisins (y compris en diagonale) et on garde retrieveDirectNeighbors qui renvoie seulement les voisins directs.

### Semaine 5

BEAUCOUP de réflexion, le `Visitor` ne semble pas être une bonne idée. On reste sur l'idée des `Segment` mais difficile de prendre en compte tous les paramètres (voisins, conditions de tuiles connectées etc). Les algorithmes _isComplete()_ sont à réfléchir car code pas très bien implémenté (probleme de cast entre simpleEdge et pathEdge si on met une methode à un trop haut niveau: comme dans Segment). Certains problèmes à résoudre.

A FAIRE: faire les isComplete de chaque segmentPart. Gérer le rendu des meeples.

### Semaine 6

Nous avons fait les isComplete et certaines méthodes pour rendre les meeples. Nous avons ajouté plusieurs méthodes essentielles (avoir les voisins dans le board, avoir les edge voisins de chaque segmentPart etc...).

Les méthodes semblent fonctionner mais elles ne sont pas très open-close. Il faut rajouter des méthodes intermédiaires par exemple pour éviter notamment les cast et les nombreux if à la suite.

A FAIRE: test et refactoring, comptage des points pour le field, gérer l'ajout des meeples et la "libération" des tuiles

kloée: pour les tests des différents segPart il faut pouvoir faire un test durant la partie et en fin de partie parce que le rendu des points ne sera pas le même (attribut endGame et duringGame ?), voir dans quelle classe on va gérer le placement des tuiles car pour l'instant difficile de faire les tests.
revoir les doc et les tests car un peu n'importe quoi

### Semaine 7

Nous avons décidé de créer une classe _Calculator_ pour simplifier les _SegmentPart_. Ainsi, un _SegmentPart_ va faire appel au _Calculator_ pour implémenter ses méthodes de comptage de points et les _isComplete()_, et le _Calculator_ implémentera des algorithmes pour chaque type de segPart. Il rend le code beaucoup plus _OCP_.

Presque toutes les méthodes ont été implémentées. Encore un petit problème pour les champs. Pour l'instant, on dit que s'il n'y a pas de _PathEdge_ sur la tuile et qu'il y a une _City_ et un _Field_ alors ils sont voisins. Sinon c'est un peu plus compliqué: il faut voir de quel côté du _Path_ est la ville et le champ.

Nous avons ajouté des méthodes dans le _Board_ notamment: une pour avoir tous les edges libres (c'est-à-dire qui n'ont pas de voisins), une pour avoir la liste des places où l'on peut placer une certaine tile et une pour indiquer si une tuile est plaçable dans le board actuel ou implaçable. Si elle est implaçable, on la retire du jeu et on en prend une autre.

Pour le jeu, on a décidé que lorsqu'on a une tuile, si elle est plaçable dans le jeu, le joueur peut décider plusieurs choses:
- soit il veut la tourner (jusqu'à ce que la configuration de la tuile soit correcte)
- soit il la place: pour cela il aura la liste de tous les endroits où il peut placer sa tuile (toujours en fonction du sens de la tuile)

A FAIRE: refactorig général, quelques tests à revoir ou à commencer (notamment avec la nouvelle implémentation)

### Semaine 8 
#### TODO tâches à faire 

- Fusion des segments connectés entre tuiles adjacentes (routes/villes/champs)
pour faire clair il faut que lorsque deux tuiles se touchent, il faut relier les segmentPart entre elle et faire grandir les segments (Adriano)

- Continuer les tests : `BoardTest`, `Game`(Théo), `Field`

#### Ce que nous avons realisé 

- Ajout d’une classe `TileDeck` pour gérer la pioche de tuiles (`pickTile`, `size`, `isEmpty`, ajout de tuiles)
- Intégration de la pioche dans `Game`
  - gestion d’une tuile courante donné (`offerNextTile`, `offeredTile`)
  - défausse automatique des tuiles non plaçables jusqu’à trouver une tuile jouable

- Ajout de la logique de fin de partie:
  - `isGameOver`,
  - état `noPlayableTileLeft` quand aucune tuile jouable n’existe

- Ajout du score

  - score par joueur dans `Player` (`score`, `addScore`, `getScore`)
  - score intermédiaire des segments complétés en cours de partie
  - `scoreEndGame` pour les segments restants (dont les fields)
  - éviter de compter deux fois avec `endGameScored`

- Validation de pose de meeple
  - vérification que le segment ciblé appartient bien à la tuile posée pendant le tour

- Boucle de démonstration dans `Main`
  - initialisation joueurs + deck de test
  - offre de tuile, choix d’une position valide, placement
  - scoring de fin et affichage des résultats

- Ajout du comptage de point dans `Field`
  - fonction getTotalPoint effectué
  - fonction annnexes (predicat qui regarde si des zones sont voisin dans une même tuile)

- Quelques tests: `CityTest` et `BoardTest` mais reste à checker les _connectionToOtherTile()_

- Petites modifications dans le `Board` -> on n'a pas besoin d'une position pour placer une tuile car la tuile a déjà une position

### Semaine 9

#### TODO:
- faire l'UML (kloée)
- continuer les tests de Board notamment `test Road` et un test d'une tuile plaçable mais mal tournée puis tournée correctement (kloée)
- partie reflector/java à faire fonctionner
- continuer les tests: `SegmentTest`, `SegmentPartTest`, `CityTest`
- replacer les `mergeEdges`
- faire de la doc <b> ADRIANO !!!! </b>

#### Ce que nous avons réalisé:
- Beaucoup de tests dans `BoardTest`
  - _testCanPlace_ et méthodes similaires
  - _testRetrieveNeighbors_ et méthodes similaires
- Ajout et modification de méthodes dans le `Board`
  - _RetrieveNeighbors_ et méthodes similaires
- Début de la connexion java VS reflector
  - _ProtocolHandler_
  - _TileParser_
- Main totalement modifié
  - <b> ! faire 2 Main pour humains et robots ! </b>
  - placement de tuile et de meeple par défaut

L'UML ne doit plus vraiment changer. Il reste un peu de logique à faire dans certaines méthodes et/ou classes mais la conception finale se présente sous cette forme:

![Cinquième UML](./uml/uml5.png "Cinquième uml")

### Semaine 10

#### TODO:
- Faire toutes les classes de test qu'on a créé et pas implémenté
- Vérifier tous les cas possibles dans les tests notamment dans `SimpleEdge` et `Board`
- Réfléchir à une interface ou au moins à un affichage du plateau pour la compréhension du jeu
- Ecrire un rapport rétrospectif

#### Ce que nous avons réalisé:
- Toute la doc est normalement faite
- Plusieurs test implementés:
  - `CityTest`
  - `FieldTest`
  - `RoadTest`
- Partie Arbitre reflector:
  - séparation en un autre dépôt
  - carcassonne est maintenant une librairie
- Le jeu fonctionne, cependant:
  - il reste des cas à tester
  - il faut vérifier les règles et ce qu'on a vraiment dans notre implémentation
- Nous avons retiré les _Direction_ des _Road_ qui ne sont plus utiles dans notre implémentation actuelle -> les routes peuvent être sur plusieurs _Edge_ d'une même tuile, c'est plus simple à gérer.
Une route est forcément finie sur une tuile si elle n'est que sur un _edge_ de la tuile.

#### Difficultés rencontrées:
A cause du reflecteur qui n'était pas à jour (celui qui ne comprenait seulement les messages de contrôle), le MainArbitre ne fonctionnait pas lorsqu'on la testé après la séparation en 2 (librairie + carcassone_controller). 
On a donc essayé de débugger les classes de carcassonne_controller, car on pensait que c'était la séparation qui a cassé des choses.

Au final, on s'est juste rendu compte que c'était le reflecteur après avoir perdu beaucoup de temps.
