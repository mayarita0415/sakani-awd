# Provisionnement des profils Sakani

## Sécurité et fonctionnement

Après connexion, Angular appelle `POST /api/profiles/me/provision` via la gateway si le claim `profile_id` est absent. MS1 utilise exclusivement l'issuer et le `sub` du JWT validé ; le navigateur ne fournit aucun identifiant de profil. MS1 exige un email vérifié, un prénom, un nom et exactement un rôle realm `ETUDIANT` ou `PROPRIETAIRE`. Une association unique entre identité et profil est créée, puis MS1 met à jour l'attribut Keycloak existant. Angular force ensuite un renouvellement de l'access token et vérifie le claim.

Un profil historique avec le même email n'est jamais lié automatiquement : l'appel retourne 409 et nécessite une réconciliation administrative. Un attribut Keycloak `profile_id` existant et différent n'est jamais écrasé. Les profils déjà porteurs d'un claim valide ne sont pas reprovisionnés. Le rôle `ADMIN` n'est jamais attribué par ce processus.

La publication RabbitMQ de création est conservée. L'indicateur en base permet de réessayer après une panne ; une interruption entre la publication et son enregistrement peut néanmoins entraîner un doublon. Les consommateurs doivent être idempotents. La synchronisation distante est réessayée lors d'un nouvel appel ; aucun worker de reprise autonome n'est installé.

## Configuration serveur nécessaire

Conserver le client public `sakani-frontend`, le mapper et les permissions de l'attribut déjà configurés. Prévoir séparément un client confidentiel Keycloak dédié à MS1 avec service account, autorisé à lire et mettre à jour les utilisateurs concernés. Appliquer le moindre privilège disponible ; si Keycloak impose `realm-management/manage-users`, ce rôle est large et son exposition doit être strictement contrôlée. Ne jamais utiliser un compte ou secret administrateur dans Angular, ni consigner de jetons ou secrets dans les logs.

Fournir au processus MS1, via son gestionnaire de secrets ou son environnement :

```text
SAKANI_KEYCLOAK_BASE_URL=http://localhost:8099
SAKANI_KEYCLOAK_REALM=sakani
SAKANI_PROVISIONING_CLIENT_ID=<client-confidentiel-dedie>
SAKANI_PROVISIONING_CLIENT_SECRET=<secret-fourni-hors-de-ce-depot>
```

L'URL de base et le realm doivent correspondre exactement à l'issuer du JWT. L'implémentation suppose que le `sub` est l'UUID de l'utilisateur Keycloak dans ce realm. Elle exige également que l'utilisateur Keycloak ait un email vérifié correspondant à celui du JWT. RabbitMQ, la gateway et MS1 doivent être disponibles ; la gateway exige son audience habituelle. Les erreurs ne doivent pas être résolues en désactivant ces contrôles.

L'API Keycloak de mise à jour des utilisateurs remplace la collection d'attributs transmise. MS1 conserve les attributs récupérés, mais une modification concurrente faite directement dans Keycloak peut être perdue : éviter les modifications simultanées et vérifier la politique d'administration avant mise en production.

## Données existantes et déploiement

La configuration actuelle utilise `jdbc:h2:mem:sakanidb` : **un redémarrage de MS1 peut effacer ses données en mémoire**. Ne pas redémarrer, reconstruire dans un répertoire surveillé par DevTools, ni changer de base avant une sauvegarde validée et une procédure de migration approuvée. Le code ajoute la table `profile_identity_links` ; il ne supprime pas volontairement les profils existants. Tester la migration sur une copie de la base réelle avant déploiement, et vérifier que les identifiants sont conservés.

Les comptes déjà créés sans association doivent faire l'objet d'une vérification administrative. Il ne faut pas rattacher automatiquement un profil uniquement sur la base de l'email. Un profil lié ne peut actuellement pas être supprimé sans traiter d'abord son association et l'attribut Keycloak ; prévoir une procédure administrative sécurisée pour la révocation et la suppression.

Les tests automatisés utilisent des bases H2 distinctes. Ils ne constituent pas une validation complète avec un vrai Keycloak et un vrai compte de service ; effectuer ce test sur un environnement isolé avant toute activation.
