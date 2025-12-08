package com.scanner.image;

import com.scanner.ocr.OCRService;
import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;

import java.io.*;
import java.net.*;
import java.rmi.Naming;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ImageProcessingServer {

    static {
        // Charger la librairie native OpenCV
        // Note: nu.pattern.OpenCV.loadShared() charge automatiquement la librairie
        // native
        nu.pattern.OpenCV.loadShared();
    }

    private static final int UDP_PORT = 8888;
    private static final int TCP_PORT = 9999;
    private static final String OCR_SERVICE_URL = "//localhost:1099/OCRService";
    // Use cross-platform temp directory instead of hardcoded Linux path
    private static final String OUTPUT_DIR = System.getProperty("java.io.tmpdir")
            + File.separator + "scanner" + File.separator;

    public static void main(String[] args) {
        System.out.println("🚀 Démarrage du Image Processing Service...");

        // Créer le répertoire de sortie s'il n'existe pas
        File outputDir = new File(OUTPUT_DIR);
        if (!outputDir.exists() && !outputDir.mkdirs()) {
            System.err.println("❌ Impossible de créer le répertoire: " + OUTPUT_DIR);
        } else {
            System.out.println("📁 Répertoire de sortie: " + OUTPUT_DIR);
        }

        ExecutorService executor = Executors.newFixedThreadPool(2);

        // Démarrer le serveur UDP
        executor.submit(() -> startUDPServer());

        // Démarrer le serveur TCP
        executor.submit(() -> startTCPServer());

        System.out.println("✅ Image Processing Service démarré avec succès !");
        System.out.println("📡 UDP Server: " + UDP_PORT);
        System.out.println("🌐 TCP Server: " + TCP_PORT);
    }

    private static void startUDPServer() {
        try (DatagramSocket socket = new DatagramSocket(UDP_PORT)) {
            System.out.println("📡 Serveur UDP démarré sur le port " + UDP_PORT);

            byte[] buffer = new byte[65536]; // Taille max pour les images

            while (true) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                System.out.println("📸 Image reçue via UDP (preview)");

                // Traiter l'image dans un thread séparé
                new Thread(() -> {
                    try {
                        Mat image = bytesToMat(packet.getData(), packet.getLength());
                        Mat processedImage = detectEdgesPreview(image);

                        // Envoyer l'image traitée en retour
                        byte[] processedBytes = matToBytes(processedImage);
                        DatagramPacket responsePacket = new DatagramPacket(
                                processedBytes,
                                processedBytes.length,
                                packet.getAddress(),
                                packet.getPort());
                        socket.send(responsePacket);

                        System.out.println("✅ Preview avec contours renvoyé");
                    } catch (Exception e) {
                        System.err.println("❌ Erreur traitement UDP: " + e.getMessage());
                    }
                }).start();
            }
        } catch (Exception e) {
            System.err.println("❌ Erreur serveur UDP: " + e.getMessage());
        }
    }

    private static void startTCPServer() {
        try (ServerSocket serverSocket = new ServerSocket(TCP_PORT)) {
            System.out.println("🌐 Serveur TCP démarré sur le port " + TCP_PORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("🔗 Client TCP connecté");

                // Traiter chaque client dans un thread séparé
                new Thread(() -> {
                    try {
                        processTCPClient(clientSocket);
                    } catch (Exception e) {
                        System.err.println("❌ Erreur traitement client TCP: " + e.getMessage());
                    }
                }).start();
            }
        } catch (Exception e) {
            System.err.println("❌ Erreur serveur TCP: " + e.getMessage());
        }
    }

    private static void processTCPClient(Socket clientSocket) throws Exception {
        // Set socket timeout to prevent infinite blocking
        clientSocket.setSoTimeout(30000); // 30 second read timeout

        try (InputStream inputStream = clientSocket.getInputStream();
                OutputStream outputStream = clientSocket.getOutputStream()) {

            // Lire l'image complète
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] data = new byte[4096];
            int nRead;
            // Read until client closes connection (shutdownOutput)
            // Removed: if (inputStream.available() == 0) break; - this caused premature
            // termination
            while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
                buffer.write(data, 0, nRead);
            }

            System.out.println("📄 Image complète reçue via TCP");

            // Convertir en Mat OpenCV
            Mat image = bytesToMat(buffer.toByteArray(), buffer.size());

            // Traitement complet
            Mat processedImage = processFullImage(image);

            // Sauvegarder l'image traitée
            String outputPath = OUTPUT_DIR + "processed_" + System.currentTimeMillis() + ".jpg";
            Imgcodecs.imwrite(outputPath, processedImage);
            System.out.println("💾 Image traitée sauvegardée: " + outputPath);

            // Appeler le service OCR via RMI
            String ocrResult = callOCRService(outputPath);

            // Préparer la réponse JSON - properly escape all control characters
            String escapedOcrResult = ocrResult
                    .replace("\\", "\\\\") // Escape backslashes first
                    .replace("\"", "\\\"") // Escape quotes
                    .replace("\n", "\\n") // Escape newlines
                    .replace("\r", "\\r") // Escape carriage returns
                    .replace("\t", "\\t") // Escape tabs
                    .replace("\b", "\\b") // Escape backspace
                    .replace("\f", "\\f"); // Escape form feed

            String jsonResponse = String.format(
                    "{\"status\":\"success\",\"imagePath\":\"%s\",\"ocrResult\":\"%s\"}",
                    outputPath.replace("\\", "\\\\"),
                    escapedOcrResult);

            // Envoyer la réponse
            outputStream.write(jsonResponse.getBytes());
            outputStream.flush();

            System.out.println("✅ Traitement TCP complété et réponse envoyée");
        } finally {
            clientSocket.close();
        }
    }

    private static Mat detectEdgesPreview(Mat image) {
        Mat gray = new Mat();
        Mat edges = new Mat();
        Mat result = image.clone();

        // Convertir en niveaux de gris
        Imgproc.cvtColor(image, gray, Imgproc.COLOR_BGR2GRAY);

        // Appliquer un flou pour réduire le bruit
        Imgproc.GaussianBlur(gray, gray, new Size(5, 5), 0);

        // Détecter les contours avec Canny
        Imgproc.Canny(gray, edges, 50, 150);

        // Trouver les contours
        List<MatOfPoint> contours = new ArrayList<>();
        Mat hierarchy = new Mat();
        Imgproc.findContours(edges, contours, hierarchy, Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE);

        // Dessiner le plus grand contour en vert
        if (!contours.isEmpty()) {
            MatOfPoint largestContour = findLargestContour(contours);
            if (largestContour != null) {
                List<MatOfPoint> contourList = Arrays.asList(largestContour);
                Imgproc.drawContours(result, contourList, -1, new Scalar(0, 255, 0), 3);
            }
        }

        return result;
    }

    private static Mat processFullImage(Mat image) {
        Mat gray = new Mat();
        Mat edges = new Mat();

        // Convertir en niveaux de gris
        Imgproc.cvtColor(image, gray, Imgproc.COLOR_BGR2GRAY);

        // Appliquer un flou
        Imgproc.GaussianBlur(gray, gray, new Size(5, 5), 0);

        // Détecter les contours
        Imgproc.Canny(gray, edges, 50, 150);

        // Trouver les contours
        List<MatOfPoint> contours = new ArrayList<>();
        Mat hierarchy = new Mat();
        Imgproc.findContours(edges, contours, hierarchy, Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE);

        // Trouver le contour du document
        MatOfPoint documentContour = findDocumentContour(contours);

        if (documentContour != null) {
            // Appliquer la transformation perspective
            return perspectiveTransform(image, documentContour);
        }

        return image; // Retourner l'original si aucun contour trouvé
    }

    private static MatOfPoint findLargestContour(List<MatOfPoint> contours) {
        MatOfPoint largest = null;
        double maxArea = 0;

        for (MatOfPoint contour : contours) {
            double area = Imgproc.contourArea(contour);
            if (area > maxArea) {
                maxArea = area;
                largest = contour;
            }
        }

        return largest;
    }

    private static MatOfPoint findDocumentContour(List<MatOfPoint> contours) {
        for (MatOfPoint contour : contours) {
            MatOfPoint2f approx = new MatOfPoint2f();
            MatOfPoint2f contour2f = new MatOfPoint2f(contour.toArray());

            // Approximer le contour
            double epsilon = 0.02 * Imgproc.arcLength(contour2f, true);
            Imgproc.approxPolyDP(contour2f, approx, epsilon, true);

            // Si le contour a 4 points, c'est probablement notre document
            if (approx.toArray().length == 4) {
                double area = Imgproc.contourArea(contour);
                if (area > 10000) { // Aire minimum pour éviter les petits contours
                    return new MatOfPoint(approx.toArray());
                }
            }
        }
        return null;
    }

    private static Mat perspectiveTransform(Mat image, MatOfPoint contour) {
        Point[] points = contour.toArray();
        points = orderPoints(points);

        // Définir les points de destination
        int width = image.width();
        int height = image.height();

        MatOfPoint2f srcPoints = new MatOfPoint2f(points);
        MatOfPoint2f dstPoints = new MatOfPoint2f(
                new Point(0, 0),
                new Point(width, 0),
                new Point(width, height),
                new Point(0, height));

        // Calculer la matrice de transformation
        Mat transformMatrix = Imgproc.getPerspectiveTransform(srcPoints, dstPoints);

        // Appliquer la transformation
        Mat result = new Mat();
        Imgproc.warpPerspective(image, result, transformMatrix, new Size(width, height));

        return result;
    }

    private static Point[] orderPoints(Point[] pts) {
        Point[] ordered = new Point[4];
        double[] sum = new double[4];

        // Calculer la somme des coordonnées
        for (int i = 0; i < 4; i++) {
            sum[i] = pts[i].x + pts[i].y;
        }

        // Point en haut à gauche (somme minimale)
        int minIndex = 0;
        for (int i = 1; i < 4; i++) {
            if (sum[i] < sum[minIndex]) {
                minIndex = i;
            }
        }
        ordered[0] = pts[minIndex];

        // Point en bas à droite (somme maximale)
        int maxIndex = 0;
        for (int i = 1; i < 4; i++) {
            if (sum[i] > sum[maxIndex]) {
                maxIndex = i;
            }
        }
        ordered[2] = pts[maxIndex];

        // Points restants
        List<Point> remaining = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            if (i != minIndex && i != maxIndex) {
                remaining.add(pts[i]);
            }
        }

        // Haut à droite (x maximal)
        if (remaining.get(0).x > remaining.get(1).x) {
            ordered[1] = remaining.get(0);
            ordered[3] = remaining.get(1);
        } else {
            ordered[1] = remaining.get(1);
            ordered[3] = remaining.get(0);
        }

        return ordered;
    }

    private static String callOCRService(String imagePath) {
        try {
            System.out.println("🔍 Appel du service OCR via RMI pour: " + imagePath);
            OCRService ocr = (OCRService) Naming.lookup(OCR_SERVICE_URL);
            String result = ocr.extractText(imagePath);
            System.out.println("✅ Texte OCR extrait avec succès");
            return result;
        } catch (Exception e) {
            System.err.println("❌ Erreur appel OCR: " + e.getMessage());
            return "Erreur OCR: " + e.getMessage();
        }
    }

    private static Mat bytesToMat(byte[] bytes, int length) {
        MatOfByte matOfByte = new MatOfByte();
        matOfByte.fromArray(Arrays.copyOf(bytes, length));
        return Imgcodecs.imdecode(matOfByte, Imgcodecs.IMREAD_COLOR);
    }

    private static byte[] matToBytes(Mat mat) {
        MatOfByte matOfByte = new MatOfByte();
        Imgcodecs.imencode(".jpg", mat, matOfByte);
        return matOfByte.toArray();
    }
}
