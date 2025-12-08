# 📄 Smart Document Scanner

> **Solution complète de numérisation intelligente de documents** avec reconnaissance OCR, traitement d'images et analyse NLP.

---

## 📋 Table des Matières

- [Présentation](#-présentation)
- [Architecture](#-architecture)
- [Prérequis](#-prérequis)
- [Installation](#-installation)
- [Démarrage Rapide](#-démarrage-rapide)
- [Utilisation](#-utilisation)
- [API Endpoints](#-api-endpoints)
- [Dépannage](#-dépannage)

---

## 🎯 Présentation

Smart Document Scanner est une application distribuée permettant de :

- 📸 **Capturer** des documents via une application mobile Flutter
- 🖼️ **Améliorer** les images avec traitement automatique
- 📝 **Extraire le texte** via OCR (Tesseract)
- 🌐 **Traduire** le contenu en plusieurs langues
- 🔍 **Analyser** le texte avec NLP (détection d'entités, résumé)
- 💾 **Stocker** les documents traités

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                     CLIENT FLUTTER                              │
│                   (Android/iOS/Web)                             │
└───────────────────────────┬─────────────────────────────────────┘
                            │ HTTP REST
                            ▼
┌─────────────────────────────────────────────────────────────────┐
│                     API GATEWAY (Port 8081)                     │
│                   Spring Boot REST Controller                   │
└───────┬──────────────┬──────────────┬──────────────┬────────────┘
        │ TCP          │ RMI          │ RMI          │ HTTP
        ▼              ▼              ▼              ▼
┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐
│   Image     │ │    OCR      │ │  Storage    │ │    NLP      │
│ Processing  │ │  Service    │ │  Service    │ │  Service    │
│ (Port 9999) │ │ (Port 1099) │ │ (Port 1102) │ │ (Port 5000) │
└─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘
```

### Services Backend

| Service | Port | Protocole | Description |
|---------|------|-----------|-------------|
| **API Gateway** | 8081 | HTTP/REST | Point d'entrée principal |
| **Image Processing** | 9999 | TCP Socket | Traitement d'images OpenCV |
| **OCR Service** | 1099 | Java RMI | Extraction de texte Tesseract |
| **Storage Service** | 1102 | Java RMI | Stockage des documents |
| **Translator Service** | 1101 | Java RMI | Traduction multilingue |
| **NLP Service** | 5000 | HTTP | Analyse NLP (Python/spaCy) |

---

## 📦 Prérequis

### Backend Java

- **Java JDK 17+** ([Télécharger](https://adoptium.net/))
- **Maven 3.8+** ([Télécharger](https://maven.apache.org/download.cgi))
- **Tesseract OCR** avec données de langue

### Client Flutter

- **Flutter SDK 3.0+** ([Télécharger](https://flutter.dev/docs/get-started/install))
- **Android Studio** ou **Visual Studio Code**

### NLP Service (Optionnel)

- **Python 3.9+** avec pip
- Dépendances : `flask`, `spacy`

---

## 🛠️ Installation

### 1. Cloner le projet

```bash
git clone https://github.com/votre-repo/smart-document-scanner.git
cd smart-document-scanner
```

### 2. Compiler le Backend Java

```bash
cd backend-java
mvn clean install -DskipTests
```

### 3. Installer Tesseract OCR

**Windows :**
1. Télécharger depuis [UB-Mannheim](https://github.com/UB-Mannheim/tesseract/wiki)
2. Installer avec les données de langue (français, anglais)
3. Ajouter au PATH : `C:\Program Files\Tesseract-OCR`

**Linux :**
```bash
sudo apt install tesseract-ocr tesseract-ocr-fra tesseract-ocr-eng
```

### 4. Configurer le Client Flutter

```bash
cd client
flutter pub get
```

---

## 🚀 Démarrage Rapide

### Méthode 1 : Script automatique (Recommandé)

Depuis la racine du projet :

```batch
start-system.bat
```

Ce script démarre tous les services backend et propose de lancer le client Flutter.

### Méthode 2 : Démarrage manuel

#### Étape 1 : Démarrer les services backend

```batch
cd backend-java
start-all-services.bat
```

Ou démarrer chaque service individuellement :

```bash
# Terminal 1 - Storage Service
cd backend-java/storage-service
mvn exec:java

# Terminal 2 - OCR Service
cd backend-java/ocr-service
mvn exec:java

# Terminal 3 - Image Processing
cd backend-java/image-processing-service
mvn exec:java

# Terminal 4 - API Gateway
cd backend-java/api-gateway
mvn spring-boot:run
```

#### Étape 2 : Démarrer le client Flutter

```bash
cd client
flutter run -d chrome   # Pour le web
flutter run -d android  # Pour Android
```

---

## 📱 Utilisation

### 1. Scanner un Document

1. Ouvrir l'application Flutter
2. Cliquer sur le bouton **Caméra** 📷
3. Cadrer le document et capturer l'image
4. L'image est automatiquement envoyée pour traitement

### 2. Consulter les Résultats

Après le traitement, vous obtiendrez :

- ✅ L'image améliorée
- ✅ Le texte extrait par OCR
- ✅ L'analyse NLP (si activée)
- ✅ La traduction (si demandée)

### 3. Historique des Documents

Accédez à l'onglet **Documents** pour voir tous vos documents scannés et traités.

---

## 🔌 API Endpoints

### Health Check

```http
GET http://localhost:8081/api/health
```

**Réponse :**
```json
{
  "status": "UP",
  "service": "api-gateway",
  "timestamp": "2024-12-08T15:00:00"
}
```

### Upload Document

```http
POST http://localhost:8081/api/upload
Content-Type: multipart/form-data

file: [votre_image.jpg]
```

**Réponse :**
```json
{
  "status": "success",
  "text": "Texte extrait du document...",
  "processing_time": "1.2s"
}
```

### Lister les Documents

```http
GET http://localhost:8081/api/documents
```

### Récupérer un Document

```http
GET http://localhost:8081/api/documents/{id}
```

---

## ❓ Dépannage

### ❌ Erreur "Service non disponible"

**Cause :** Un ou plusieurs services backend ne sont pas démarrés.

**Solution :**
1. Vérifier que tous les services sont en cours d'exécution
2. Exécuter `start-all-services.bat`
3. Vérifier les ports avec `netstat -ano | findstr :8081`

### ❌ Erreur OCR "Invalid memory access"

**Cause :** Tesseract n'est pas correctement configuré.

**Solution :**
1. Vérifier l'installation de Tesseract : `tesseract --version`
2. Configurer la variable `TESSDATA_PREFIX` :
   ```batch
   set TESSDATA_PREFIX=C:\Program Files\Tesseract-OCR\tessdata
   ```

### ❌ Erreur Flutter "Connection refused"

**Cause :** Le backend n'est pas accessible depuis l'appareil.

**Solution :**
- **Web/Chrome :** Utiliser `localhost:8081`
- **Android Emulator :** Utiliser `10.0.2.2:8081`
- **Appareil physique :** Utiliser l'IP de votre PC (ex: `192.168.1.x:8081`)

### ❌ Erreur "Port already in use"

**Solution :**
```batch
# Arrêter tous les services
cd backend-java
stop-all-services.bat

# Ou tuer manuellement le processus
netstat -ano | findstr :8081
taskkill /PID <PID> /F
```

---

## 📞 Support

Pour toute question ou problème :

1. Consulter les logs dans chaque terminal de service
2. Vérifier la section [Dépannage](#-dépannage)
3. Ouvrir une issue sur le dépôt GitHub

---

## 📜 Licence

Ce projet est sous licence MIT. Voir le fichier [LICENSE](LICENSE) pour plus de détails.

---

**Développé avec ❤️ pour la numérisation intelligente de documents**
