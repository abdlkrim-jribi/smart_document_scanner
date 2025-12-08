# 🧪 Smart Document Scanner - Test Instructions

Ce document décrit comment démarrer et tester le système Smart Document Scanner.

## Prérequis

- **Java 17** installé et configuré (`JAVA_HOME`)
- **Maven 3.8+** installé
- **Tesseract OCR** installé avec les données de langue (tessdata)

## Compilation du projet

```bash
cd c:\Users\user\Documents\smart-document-scanner\backend-java
mvn clean install
```

## Démarrage des services

> ⚠️ Les services doivent être démarrés dans l'ordre suivant pour respecter les dépendances RMI.

### Terminal 1 - OCR Service (RMI:1099)
```bash
cd c:\Users\user\Documents\smart-document-scanner\backend-java\ocr-service
mvn exec:java -Dexec.mainClass="com.scanner.ocr.OCRServer"
```

### Terminal 2 - Translator Service (RMI:1100)
```bash
cd c:\Users\user\Documents\smart-document-scanner\backend-java\translator-service
mvn exec:java -Dexec.mainClass="com.scanner.translator.TranslatorServer"
```

### Terminal 3 - NLP Service (RMI:1101)
```bash
cd c:\Users\user\Documents\smart-document-scanner\backend-java\nlp-service
mvn exec:java -Dexec.mainClass="com.scanner.nlp.NLPServer"
```

### Terminal 4 - Storage Service (RMI:1102)
```bash
cd c:\Users\user\Documents\smart-document-scanner\backend-java\storage-service
mvn exec:java -Dexec.mainClass="com.scanner.storage.StorageServer"
```

### Terminal 5 - Image Processing Service (UDP:8888, TCP:9999)
```bash
cd c:\Users\user\Documents\smart-document-scanner\backend-java\image-processing-service
mvn exec:java -Dexec.mainClass="com.scanner.image.ImageProcessingServer"
```

### Terminal 6 - API Gateway (HTTP:8080)
```bash
cd c:\Users\user\Documents\smart-document-scanner\backend-java\api-gateway
mvn spring-boot:run
```

## Tests avec curl

### Vérifier la santé de l'API Gateway
```bash
curl http://localhost:8080/api/health
```
Réponse attendue:
```json
{
  "status": "UP",
  "service": "api-gateway",
  "timestamp": "2025-12-06T02:00:00"
}
```

### Uploader une image pour traitement
```bash
curl -X POST http://localhost:8080/api/upload -F "file=@chemin/vers/image.jpg"
```
Réponse attendue:
```json
{
  "status": "success",
  "imagePath": "/tmp/scanner/processed_xxx.jpg",
  "ocrResult": "[TRANSLATED to FR] Texte extrait..."
}
```

### Lister les documents stockés
```bash
curl http://localhost:8080/api/documents
```

### Récupérer un document par ID
```bash
curl http://localhost:8080/api/documents/{document-id}
```

## Ports utilisés

| Service | Port | Protocole |
|---------|------|-----------|
| OCR Service | 1099 | RMI |
| Translator Service | 1100 | RMI |
| NLP Service | 1101 | RMI |
| Storage Service | 1102 | RMI |
| Image Processing (preview) | 8888 | UDP |
| Image Processing (full) | 9999 | TCP |
| API Gateway | 8080 | HTTP |

## Chaîne de traitement

```
Client HTTP → API Gateway → Image Processing (TCP) → OCR (RMI)
                                                       ↓
                Storage ← NLP ← Translator ←──────────┘
```

## Dépannage

### Erreur "Connection refused" sur un port RMI
- Vérifiez que le service correspondant est bien démarré
- Vérifiez qu'aucun autre processus n'utilise le port

### Erreur "Cannot find tessdata" ou "Invalid memory access"
- Vérifiez que Tesseract est installé: `tesseract --version`
- Vérifiez le chemin par défaut: `C:\Program Files\Tesseract-OCR\tessdata\eng.traineddata`
- Alternativement, définissez la variable d'environnement `TESSDATA_PREFIX`
- Téléchargez les fichiers `.traineddata` depuis [tessdata GitHub](https://github.com/tesseract-ocr/tessdata)

### Erreur "OpenCV library not found"
- La dépendance `org.openpnp:opencv` devrait charger automatiquement la librairie native
- Sur certains systèmes, vous devrez peut-être installer OpenCV séparément

---

> 📚 **Note académique**: Ce projet démontre les concepts de systèmes distribués (RMI, TCP/UDP, REST) et n'est pas destiné à un usage en production.
