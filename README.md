# ERP Station-Service

PFA 5e année DSI, EMSI 2026-2027.
Mini ERP pour station-service, centré sur **le contrôle des pertes** de carburant et de caisse.
Valeur ajoutée : **le paramétrage** des tolérances par le gérant et **les statistiques** des pertes.

## Contenu du dossier

| Dossier | Contenu | Ouvrir avec |
|---|---|---|
| `backend/` | 8 modules Spring Boot : discovery-service, gateway-service, authentification-service, stock-service, achat-service, vente-service, client-service, statistiques-service | IntelliJ IDEA (ouvrir le dossier `backend`) |
| `frontend/` | Application Angular 20 reliée à la Gateway | VS Code ou IntelliJ IDEA (ouvrir le dossier `frontend`) |
| `conceptionUML/` | 15 diagrammes UML (sources Mermaid + images PNG) | n'importe quel lecteur d'images, plugin Mermaid |
| `rapportPFA/` | Rapport du PFA (.odt modifiable + .pdf) | LibreOffice Writer ou Word |

## 🚀 Démarrage rapide

### Sommaire

- [Prérequis](#prérequis)
- [1. Récupérer le projet](#1-récupérer-le-projet)
- [2. Base de données](#2-base-de-données-postgresql)
- [3. Backend](#3-backend-microservices-spring-boot)
- [4. Frontend](#4-frontend-angular)
- [5. Connexion](#5-connexion)
- [Dépannage](#dépannage)

### Prérequis

| Outil | Version recommandée | Vérification |
|---|---|---|
| Git | dernière version | `git --version` |
| JDK | celle définie dans les `pom.xml` (17 ou 21) | `java -version` |
| Maven | 3.9+ (ou le wrapper `mvnw`) | `mvn -v` |
| Docker Desktop | dernière version | `docker --version` |
| Node.js + npm | Node 18 ou 20 LTS | `node -v` et `npm -v` |
| IntelliJ IDEA | Community ou Ultimate | |

Ports à garder libres : `5432` (PostgreSQL), `8761` (Eureka), `4200` (frontend) et les ports des 7 microservices.

### 1. Récupérer le projet

```bash
git clone https://github.com/HanaeBouichnad/erp-station-service-pfa5a.git
cd erp-station-service-pfa5a
```

### 2. Base de données (PostgreSQL)

Le projet utilise **5 bases de données**. Deux options :

#### Option A : avec Docker (recommandée)

1. Lancer Docker Desktop et attendre qu'il soit démarré.
2. Dans le dossier `backend` :

   ```bash
   cd backend
   docker compose up -d postgres
   ```

3. Vérifier que le conteneur tourne :

   ```bash
   docker compose ps
   docker compose logs postgres
   ```

   Les 5 bases sont créées automatiquement au premier démarrage grâce au script `backend/docker/init-db.sql`.

> [!WARNING]
> Si les bases n'ont pas été créées (volume existant d'un ancien lancement), supprimer le volume puis relancer. **Cela efface toutes les données.**
>
> ```bash
> docker compose down -v
> docker compose up -d postgres
> ```

#### Option B : avec pgAdmin (PostgreSQL installé en local)

1. Ouvrir pgAdmin et se connecter au serveur PostgreSQL local.
2. Exécuter le contenu de `backend/docker/init-db.sql` dans le Query Tool, ou créer manuellement les 5 bases avec les noms indiqués dans ce fichier.
3. Vérifier que l'utilisateur et le mot de passe correspondent à ceux des fichiers `application.yml` / `application.properties` des services.

### 3. Backend (microservices Spring Boot)

1. Ouvrir IntelliJ IDEA, puis **File → Open** et sélectionner le dossier `backend`.
2. Attendre l'import Maven et vérifier le SDK du projet (**File → Project Structure → Project SDK**).
3. Choisir la configuration **« 0 - ERP : tout lancer »** dans la liste des configurations d'exécution, puis cliquer sur **Run**. Elle démarre tous les services dans le bon ordre.
4. Vérifier sur le tableau de bord Eureka : <http://localhost:8761>.
   Les **7 services** doivent apparaître avec le statut **UP** (l'enregistrement peut prendre 30 à 60 secondes).

> [!TIP]
> Si la configuration « 0 - ERP : tout lancer » n'apparaît pas, ou si un service manque, lancer le service manuellement depuis sa classe `*Application` (clic droit → Run).

### 4. Frontend (Angular)

Dans un nouveau terminal :

```bash
cd frontend
npm install
npm start
```

- `npm install` n'est nécessaire qu'au premier lancement ou après une modification de `package.json`.
- Ouvrir ensuite <http://localhost:4200>.
- L'application se recharge automatiquement à chaque modification du code.

### 5. Connexion

| Rôle | Identifiant | Mot de passe |
|---|---|---|
| Gérant | `gerant` | `gerant123` |
| Pompiste | `pompiste1` | `pompiste123` |
| Comptable | `comptable` | `comptable123` |
| Administrateur | `admin` | `admin123` |

Chaque rôle donne accès à des modules différents.

> [!NOTE]
> Ces comptes sont destinés au développement et à la démonstration. Ils doivent être modifiés en production.

### Ordre de démarrage

```text
PostgreSQL (Docker)  →  Backend (IntelliJ)  →  Vérif. Eureka :8761  →  Frontend :4200
```

### Dépannage

| Problème | Cause probable | Solution |
|---|---|---|
| `docker compose` ne démarre pas | Docker Desktop fermé | Lancer Docker Desktop et attendre qu'il soit prêt |
| Port 5432 déjà utilisé | PostgreSQL local déjà actif | Arrêter le service local ou changer le port dans `docker-compose.yml` |
| Un service reste absent d'Eureka | Base non créée ou erreur de connexion | Consulter les logs du service et vérifier les 5 bases |
| `Connection refused` côté frontend | Backend non démarré ou gateway pas encore `UP` | Attendre que les 7 services soient `UP` |
| `npm install` échoue | Version de Node incompatible | Utiliser Node 18 ou 20 LTS, supprimer `node_modules`, relancer |
| Page blanche ou erreurs CORS | Mauvaise URL d'API ou CORS non configuré | Vérifier l'URL de l'API dans les fichiers `environment` du frontend |
| Connexion refusée avec les comptes | Données initiales non chargées | Vérifier que le service d'authentification est `UP` et sa base initialisée |


## Réalisé par :
EZ-ZAHRAOUI El-Mehdi
BOUICHNAD Hanae

**Année scolaire : 2026/2027**
