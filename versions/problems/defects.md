# app_v1.apk


# app_v2.apk — Resolved in app_v3

- Sur l'écran d'accueil, on a une photo en arriere plan et le widget meteo par dessus. 
    - Le widget meteo doit pouvoir être désactivé a la demande. ✅ (FrontpageView vérifie `settings.isWeatherEnabled`)
- Il y a un bouton "démarrer le slideshow" qui démarre la lecture des images, et les widgets disparaissent. Or, on veut que des qu'un dossier est sélectionné, les images défilent AVEC les widgets par dessus. Lorsque l'application est lancée, elle doit empécher la mise en veille de l'écran.
    - ✅ Le frontpage est désormais le slideshow : les images défilent automatiquement en arrière-plan avec les widgets superposés. Bouton "Start Slideshow" supprimé. `FLAG_KEEP_SCREEN_ON` actif dès le lancement.