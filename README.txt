---------------------------------------------------------------------------------------------------------------
Clé et Url SupaBase à ajouter à local.properties :

SUPABASE_URL=https://ihezxkaqcmgviaddbcbi.supabase.co
SUPABASE_ANON_KEY=sb_publishable_KiqK7y0tOUL5sJzvtes7zg_ytP65faj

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



----------------------------------------------------
