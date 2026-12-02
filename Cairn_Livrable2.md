## Livrable 2 — Domaine

## Équipe : Groupe 1

| Membre | GitHub | Numéro étudiant |
| --- | --- | --- |
| El Ghali Hjiyej Andaloussi | ralihji | 300379897 |
| Brayan Adou | DevPro1772005 | 300433616 |

## 2. Sommaire exécutif

Ce document présente la conception tactique du domaine Cairn à destination de l’équipe de développement et des évaluateurs. Il décrit les agrégats, les collaborations des onze commandes du livrable 1 et les règles à vérifier par les contrats Cucumber.

## 3. Équipe et rôles

| Membre | Tâches réelles | Heures / part |
| --- | --- | --- |
| El Ghali Hjiyej Andaloussi |   |   |
| Brayan Adou |   |   |

Répartition et justification : à renseigner par les membres selon leurs contributions effectives.

## 4. Hypothèses et décisions

Les huit sous-domaines du dépôt sont conservés. Les agrégats échangent uniquement des identifiants ; les objets- valeurs sont immuables.

Une horloge injectable fixe la date des tests ; les échéances sont interprétées dans le fuseau du club. Les dates de certification sont inclusives.

Les niveaux sont ordonnés débutant/facile, intermédiaire/modéré, avancé/difficile, expert/très difficile. Un randonneur peut accéder à son niveau ou au niveau immédiatement supérieur.

Les inscriptions sont des agrégats distincts ; la capacité et la promotion FIFO sont coordonnées dans une transaction logique. Les égalités d’heure sont départagées par identifiant.

Les autorisations utilisent l’identité authentifiée, et non seulement les identifiants des DTO. Le mot de passe est confié à identity, jamais stocké en clair dans Hiker.

Les événements sont émis après persistance réussie ; les notifications échouées sont mises en file sans annuler la commande. Les lectures n’émettent aucun événement.

Les fabriques et dépôts sont des interfaces ; leurs stubs en mémoire appartiennent aux tests. Les services externes sont des interfaces application.services.

Les noms d’événements, les frontières transactionnelles et les modèles des sous-domaines génériques sont des propositions, à confirmer avec la solution de référence absente.


## 5. Modèle du domaine — Planification des randonnées

|   |   | start: LocalDateTime «objet-valeur» | duration: Duration |
| --- | --- | --- |
| 1/1 | Schedule | deadline: LocalDate |
| id: String «racine / entité» | organizerld, trailld: String Hike title, description: String |   | capacity: Int |
| p_o4/1* | «objet-valeur» status: HikeStatus |   |   |
|   | StatusChange | eason: String? |

HikeFactory, HikeRepository, HikeFacade. HikeOpened, HikeFilled, HikeReopened, HikeClosed, HikeCancelled.

Les champs terminés par Id sont des références vers d’autres agrégats, sans association objet directe.

## Gestion des randonneurs

| id, email, firstName, lastName | 1/1 | «objet-valeur» | | street, city, province |
| --- | --- | --- | --- |
| «racine / entité» phone, dateOfBirth, skillLevel |   | Address | postalCode, unit? |
| membershipStatus |   |   |   |
|   | 1/1 | «objet-valeur» |   |
| id, email, firstName, lastName |   | EmergencyContact |   |
| «racine / entité» phone, dateOfBirth, skillLevel |   |   |   |
| Hiker membershipStatus |   | «objet-valeur» | number, issueDate, |   |
|   | 1/0.1 | Certification | organizerLevel |   |
| 1/1 «racine / entité» code, used | 1/1 | «objet-valeur» |   |
| Invitation |   | Waiver | accepted, guardianName? |

HikerFactory, HikerRepository, InvitationRepository, HikerFacade. HikerRegistered, InvitationUsed, HikerUpdated, MembershipChanged, CertificationRecorded.


## Inscriptions et liste d’attente

RegistrationFactory, RegistrationRepository, RegistrationFacade. RegistrationCreated, RegistrationCancelled, RegistrationPromoted. Position calculée par ordre FIFO.

Les champs terminés par Id sont des références vers d’autres agrégats, sans association objet directe.

## Sentiers CCN

| «objet-valeur» | opening, closing |
| --- | --- |
| + id, name, type, surface |   |
| «racine / entité» difficulty, sector, zone |   |
| Trail 1/1 | | |
| «objet-valeur» | parking, trailhead |
| Location |   |

TrailRepository, TrailFacade, adaptateur CCN et copie locale. Lecture des données externes.

## Identité et accès

|   | «racine / entité» | id, hikerld, email |_1 / 1.+ | «objet-valeur» |   |
| --- | --- | --- | --- |
| Account | passwordHash | Role | HIKER, ORGANIZER, ADMIN |

IdentityFacade, AccountFactory, AccountRepository. AccountCreated, RoleGranted. Spring Security prévu.

Les champs terminés par Id sont des références vers d’autres agrégats, sans association objet directe.

## Courriels

| «racine / entité» | id, recipientid, status | 1/1 | «objet-valeur» |   |
| --- | --- | --- | --- |
| Notification | attempts | Message | subject, body |

NotificationFacade, NotificationFactory, NotificationRepository. NotificationQueued, NotificationSent. EmailService externe.

Les champs terminés par Id sont des références vers d’autres agrégats, sans association objet directe.


## Météo

| «objet-valeur» | trailhead, date |   |
| --- | --- |
| Forecast | precipitationExpected |

WeatherFacade et WeatherService externe. Aucun agrégat persistant requis ; indisponibilité = aucun avertissement.

## Rapports

ReportFacade : projection en lecture des randonnées et inscriptions. Aucun agrégat persistant requis.

Les champs terminés par Id sont des références vers d’autres agrégats, sans association objet directe.

## 6. Réalisations — 01 · registerHiker

Acteur : Visiteur | Façades : HikerFacade / IdentityFacade

## Niveau 1 — orchestration applicative


## Niveau 2 — collaboration du domaine

Préconditions et validations : Vérifier invitation inutilisée, courriel unique, âge et décharge.

Postconditions : Créer Hiker actif, consommer invitation, créer compte.

Événements : HikerRegistered, InvitationUsed, AccountCreated.

Alternatives : code invalide ; courriel déjà utilisé ; décharge du tuteur requise.

Participants concrets : Hiker / Invitation / Account ; HikerRepository / InvitationRepository / AccountRepository ; fabrique : HikerFactory / AccountFactory.

## 02 · updateHikerInfo

Acteur : Randonneur | Façades : HikerFacade

## Niveau 1 — orchestration applicative


## Niveau 2 — collaboration du domaine

Préconditions et validations : Vérifier que l’identité authentifiée correspond au profil cible.

Postconditions : Modifier nom, téléphone, adresse, contact et niveau.

Événements : HikerUpdated.

Alternatives : accès non autorisé.

Participants concrets : Hiker ; HikerRepository ; fabrique : —.

## 03 · updateMembershipStatus

Acteur : Administrateur | Façades : HikerFacade


## Niveau 2 — collaboration du domaine

Préconditions et validations : Vérifier le rôle ADMIN et le statut demandé.

Postconditions : Changer l’adhésion ; une adhésion suspendue interdit l’inscription.

Événements : MembershipChanged.

Alternatives : réservé aux administrateurs.

Participants concrets : Hiker ; HikerRepository ; fabrique : —.

## 04 · recordLeaderCertification

Acteur : Administrateur | Façades : HikerFacade / IdentityFacade

*Niveau 1 — orchestration applicative*


## Niveau 2 — collaboration du domaine

Préconditions et validations : Vérifier rôle ADMIN et dates de délivrance / expiration.

Postconditions : Enregistrer certification et niveau ; attribuer rôle organisateur.

Événements : CertificationRecorded, RoleGranted.

Alternatives : dates de certification invalides.

Participants concrets : Hiker / Account ; HikerRepository / AccountRepository ; fabrique : —.

## 05 · createHike

Acteur : Organisateur | Façades : HikeFacade / HikerFacade / TrailFacade

*Niveau 1 — orchestration applicative*

*Niveau 2 — collaboration du domaine*


Préconditions et validations : Vérifier adhésion, certification à la date prévue, difficulté, saison, permission et échéance (0 à 14 jours avant).

Postconditions : Créer randonnée OUVERTE avec historique de l’organisateur.

Événements : HikeOpened.

Alternatives : date limite trop tôt ; certification expirée à la date de la randonnée ; niveau d’organisateur insuffisant ; hors saison.

Participants concrets : Hike ; HikeRepository ; fabrique : HikeFactory.

## 06 · browseOpenHikes

Acteur : Visiteur | Façades : HikeFacade / TrailFacade / HikerFacade / RegistrationFacade

## Niveau 1 — orchestration applicative

## Niveau 2 — collaboration du domaine

Préconditions et validations : Filtrer OUVERTE et critères facultatifs ; trier par date.

Postconditions : Calculer places restantes, nom organisateur et accessibilité si connecté.

Événements : Aucun (lecture).

Alternatives : Aucun refus prévu par les contrats..

Participants concrets : Hike / Trail / Hiker / Registration ; Dépôts de lecture ; fabrique : —.


## 07 · signUpForHike

Acteur : Randonneur | Façades : RegistrationFacade / HikeFacade / HikerFacade

## Niveau 1 — orchestration applicative

## Niveau 2 — collaboration du domaine

Préconditions et validations : Vérifier adhésion active, niveau, absence de doublon, état et échéance.

Postconditions : Créer CONFIRMÉE si place libre, sinon EN_ATTENTE FIFO ; dernière place : COMPLÈTE.

Événements : RegistrationCreated ; HikeFilled si dernière place.

Alternatives : niveau insuffisant ; adhésion non active ; déjà inscrit.

Participants concrets : Registration / Hike ; RegistrationRepository / HikeRepository ; fabrique : RegistrationFactory.

Notification : confirmation / attente, promotion ou annulation selon le changement effectif ; aucune notification pour

un refus.


## 08 · cancelSignUp

Acteur : Randonneur | Façades : RegistrationFacade / HikeFacade

## Niveau 1 — orchestration applicative

## Niveau 2 — collaboration du domaine

Préconditions et validations : Vérifier propriétaire, inscription active et échéance non passée.

Postconditions : Annuler ; si place confirmée libérée, promouvoir premier en attente ou rouvrir ; recalculer rangs.

Événements : RegistrationCancelled ; RegistrationPromoted ou HikeReopened selon branche.

Alternatives : date limite passée.

Participants concrets : Registration / Hike ; RegistrationRepository / HikeRepository ; fabrique : —.

Notification : confirmation / attente, promotion ou annulation selon le changement effectif ; aucune notification pour

un refus.


## 09 · cancelHike

Acteur : Organisateur / admin | Façades : HikeFacade / RegistrationFacade

## Niveau 1 — orchestration applicative

## Niveau 2 — collaboration du domaine

Préconditions et validations : Vérifier propriétaire ou ADMIN, début non atteint, motif non vide.

Postconditions : Annuler randonnée, historiser acteur et motif, annuler inscriptions confirmées et en attente.

Événements : HikeCancelled ; RegistrationCancelled pour chaque inscription.

Alternatives : accès non autorisé ; randonnée déjà commencée ; motif requis.

Participants concrets : Hike / Registration ; HikeRepository / RegistrationRepository ; fabrique : —.

Notification : confirmation / attente, promotion ou annulation selon le changement effectif ; aucune notification pour

un refus.


## 10 · closeHike

Acteur : Système | Façades : HikeFacade

## Niveau 1 — orchestration applicative

## Niveau 2 — collaboration du domaine

(

Dépôt

Façade

find / vérifier

agrégats / données

appliquer règle / lire

résultat métier

save si

)

(

)

(

)

Émetteur

Agrégat

publish si

Préconditions et validations : Vérifier échéance passée et état OUVERTE ou COMPLÈTE.

Postconditions : Fermer avec acteur Système ; conserver les inscriptions en attente. ANNULÉE : aucun changement.

Événements : HikeClosed si changement.

Alternatives : Aucun refus pour une randonnée annulée : opération sans effet..

Participants concrets : Hike ; HikeRepository ; fabrique : —.


## 11 · sendHikeReminder

Acteur : Système | Façades : HikeFacade / RegistrationFacade / TrailFacade / WeatherFacade

## Niveau 1 — orchestration applicative

## Niveau 2 — collaboration du domaine

Préconditions et validations : Vérifier randonnée non annulée prévue demain ; sélectionner confirmés ; consulter météo.

Postconditions : Envoyer date, heure, sentier et départ ; avertissement pluie/neige si disponible.

Événements : NotificationSent ou NotificationQueued par destinataire.

Alternatives : Météo indisponible : rappel sans avertissement..

Participants concrets : Notification ; NotificationRepository ; fabrique : NotificationFactory.
