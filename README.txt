---------------------------------------------------------------------------------------------------------------
Clé et Url SupaBase à ajouter à local.properties :

SUPABASE_URL=https://ihezxkaqcmgviaddbcbi.supabase.co
SUPABASE_ANON_KEY=sb_publishable_KiqK7y0tOUL5sJzvtes7zg_ytP65faj
GOOGLE_WEB_CLIENT_ID=353147299855-8spurem7s6ru1jml73necne60b3i8tfn.apps.googleusercontent.com


---------------------------------------------------------------------------------------------------------------

Projet réalisé par :
REMOT Corentin
VACHON Mathys

---------------------------------------------------------------------------------------------------------------

Concept :

Voici MoodSic !

Nous avons pour idée originale de créer une application de partage de musique localisée.
Chaque utilisateur peut à tout moment prendre une photo à travers l’application, lui associer une musique, et l’enregistrer à sa position.
Tous les autres utilisateurs peuvent ensuite à tout moment détecter les musiques enregistrées proches de sa propre localisation et visualiser les photos associées, ainsi qu'écouter la musique associée.

Dans notre application, l'association d'une photo + d'une musique + d'une localisation, est appelé un Mood !

---------------------------------------------------------------------------------------------------------------

Documentation :


Deezer & Lecture Audio :

Nous utilisons l'API gratuite de Deezer pour permettre aux utilisateurs de rechercher des morceaux et de les associer à leurs photos afin de créer ces fameux Moods.

Comment cela fonctionne ? Tout d'abord, l'utilisateur peut rechercher un morceau par son titre ou le nom de son artiste. Les résultats sont récupérés depuis l'API Deezer grâce à une requette Retrofit (voir Script "DeezerApi").

Ensuite, après avoir traité le JSON des morceaux renvoyés (avec GSON) par Deezer, ces données sont encapsulées dans nos classes (voir "DeezerDatasModels") présentés dans une liste contenant leur titre, leur artiste et leur pochette d'album.

Enfin l'utilisateur peut écouter un extrait audio, de 30 secondes environ, avant de confirmer son choix. La lecture est gérée par ExoPlayer (qui vient de Media3 dans le .gradle) à partir de l'URL preview fournie par Deezer.

Lors de l'upload du mood, les informations importantes de la musique sont envoyés sur supabase avec la photo associée (voir "MoodDto").

Lors de la récupération du mood pour les afficher, nous nous sommes rendu compte que l'url de preview de la musique expire après 30min environ. Cela nous oblige donc à le rafraichir, d'où une nouvelle requete à l'api deezer avec le track_id pour pouvoir obtenir un nouvel url valide.

----------------------------------------------------

Prise photo :

Lors de la création d'un mood, la première étape est de pouvoir prendre une photo.

Comment cela fonctionne ? Une fois la photo prise à l'aide de la caméra de l'utilisateur, nous utilisons le FileProvider pour créer un fichier dans le cache de l'application sans délai (voir "NewShareScreen").
Ensuite, nous affichons la photo aux différentes étapes du processus de création de mood à partir de l'URI de ce fichier.
Nous envoyons ensuite la photo converties en bytes sur le storage de SupaBase (c'est cette étape qui à motivé notre choix pour SupaBase et non FireBas qui nous aurait imposé un carte de crédit).
C'est aussi à ce moment que nous récupérons la localisation de l'utilisateur qui sera ensuite envoyé sur SupaBase avec le reste des informations du Mood.

----------------------------------------------------
Map :

La map se base sur MapLibre une api open source. 
Fonctionnement :
Affichage des musiques enregistrées :
A chaque déplacement de caméra, la position maximal de chaque point cardinal est calculée. A partir d'elle, et en rajoutant un marge, on importe les musiques qui se trouvent dans la zone visible à l'écran depuis supabase.
Pour les afficher on crée un json, qu'on utilise pour créer une source qu'on fournit à un layer qui se charge ainsi de dessiner pour chaque coordonnées de musique un cercle.
Afin d'avoir une icon de musique sur ces cercles on fournit en réalité cette source à un symbole layer également.
Enfin, afin qu'il soit + aisé de cliquer sur une source de musique on crée un layer de cercle invisible + large que les cercles affichés qui serviront de boutons.

Affichage utilisateur :
Pour obtenir la position de l'utilisateur, on lance à l'obtention de la permission la fonction getPosition qui crée un callback, appelant toutes les 2 secondes une requête pour obtenir la position et on replace l'utilisateur selon le résultat. On met une tolérance de 1m50 pour éviter de décaler l'utilisateur de quelques centimètres à chaque recomposition de l'écran
L'affichage de l'utilisateur fonctionne de manière identique à celle des musiques mais avec une autre couleur, un symbole de personnage et pas de bouton invisible.
La position de l'utilisateur est régulièrement enregistrée en local, permettant au démarrage de l'application de le positionner en attendant les données géographiques.

----------------------------------------------------

Enregistrement via google :

On demande d'afficher tous les comptes google du téléphone pour que l'utilisateur puisse sélectionner en utilisant l'identifiant fourni pour le client web qu'il nous a fourni. Une fois la réponse reçue on affiche on va extraire un token qui sera envoyée à supabase pour qu'il laisse passer la requete. 
Enfin si l'utilisateur avait déjà un compte on le connecte sinon on crée un user dans la base de donnée à partir de l'id qui lui a automatiquement été assignée dans la table d'authentification 
