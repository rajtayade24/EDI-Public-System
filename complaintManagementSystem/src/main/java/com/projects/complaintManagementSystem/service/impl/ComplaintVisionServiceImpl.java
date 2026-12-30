package com.projects.complaintManagementSystem.service.impl;

import ai.onnxruntime.*;
import com.projects.complaintManagementSystem.dto.response.CvAnalysisResponse;
import com.projects.complaintManagementSystem.enums.ActionType;
import com.projects.complaintManagementSystem.enums.EntityNameType;
import com.projects.complaintManagementSystem.service.AuditLogService;
import com.projects.complaintManagementSystem.service.ComplaintVisionService;
import com.projects.complaintManagementSystem.service.UserService;
import lombok.RequiredArgsConstructor;
import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.FloatBuffer;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class ComplaintVisionServiceImpl implements ComplaintVisionService {

    private final OrtSession ortSession;
    private final OrtEnvironment ortEnvironment;
    private final String[] cvLabels;
    private final UserService userService;
    private final AuditLogService auditLogService;

    @Value("${cv.input.width:224}")
    private int inputWidth;

    @Value("${cv.input.height:224}")
    private int inputHeight;

    @Value("${cv.blur.threshold:120.0}")
    private double blurThreshold;

    @Value("${cv.min.width:300}")
    private int minWidth;

    @Value("${cv.min.height:300}")
    private int minHeight;

    @Value("${cv.fraud.duplicate.score:40}")
    private int duplicateScore;

    @Value("${cv.fraud.blur.score:20}")
    private int blurScore;

    @Value("${cv.fraud.mismatch.score:30}")
    private int mismatchScore;

    private static final Set<Integer> IMAGE_HASHES = ConcurrentHashMap.newKeySet();

    @Override
    public CvAnalysisResponse analyzeImage(MultipartFile file, String complaintText) throws IOException {
        List<String> flags = new ArrayList<>();
        int fraudScore = 0;

        if (file == null || file.isEmpty()) {
            return CvAnalysisResponse.builder()
                    .predictedLabel("unknown")
                    .confidence(0.0)
                    .imageValid(false)
                    .blurry(false)
                    .duplicate(false)
                    .textMismatch(false)
                    .fraudScore(100)
                    .fraudLevel("HIGH_RISK")
                    .flags(List.of("empty_file"))
                    .build();
        }

        Mat image = matFromMultipart(file);
        boolean imageValid = image.width() >= minWidth && image.height() >= minHeight;

        if (!imageValid) {
            fraudScore += 20;
            flags.add("low_resolution");
        }

        boolean blurry = isBlurry(image);
        if (blurry) {
            fraudScore += blurScore;
            flags.add("blurry_image");
        }

        int hash = imageHash(image);
        boolean duplicate = !IMAGE_HASHES.add(hash);
        if (duplicate) {
            fraudScore += duplicateScore;
            flags.add("duplicate_image");
        }

        Prediction prediction = runInference(image);
        String predictedLabel = prediction.label;
        double confidence = prediction.confidence;

        boolean textMismatch = false;
        if (complaintText != null && !complaintText.isBlank()) {
            textMismatch = isMismatch(complaintText, predictedLabel);
            if (textMismatch) {
                fraudScore += mismatchScore;
                flags.add("text_image_mismatch");
            }
        }

        if (confidence < 0.45) {
            fraudScore += 10;
            flags.add("low_model_confidence");
        }

        String fraudLevel = fraudLevelFromScore(fraudScore);

        auditLogService.logAudit(
                userService.getCurrentUser(),
                ActionType.ANALYZE,
                EntityNameType.COMPUTER_VISION,
//                complaint.getId(),
                null,
                null,
                predictedLabel,
                "Computer vision analysis completed"
        );


        return CvAnalysisResponse.builder()
                .predictedLabel(predictedLabel)
                .confidence(round(confidence))
                .imageValid(imageValid)
                .blurry(blurry)
                .duplicate(duplicate)
                .textMismatch(textMismatch)
                .fraudScore(Math.min(fraudScore, 100))
                .fraudLevel(fraudLevel)
                .flags(flags)
                .build();
    }

    private Mat matFromMultipart(MultipartFile file) throws IOException {
        byte[] bytes = file.getBytes();
        MatOfByte mob = new MatOfByte(bytes);
        return Imgcodecs.imdecode(mob, Imgcodecs.IMREAD_COLOR);
    }

    private boolean isBlurry(Mat image) {
        Mat gray = new Mat();
        Imgproc.cvtColor(image, gray, Imgproc.COLOR_BGR2GRAY);

        Mat laplacian = new Mat();
        Imgproc.Laplacian(gray, laplacian, CvType.CV_64F);

        MatOfDouble mean = new MatOfDouble();
        MatOfDouble stddev = new MatOfDouble();
        Core.meanStdDev(laplacian, mean, stddev);

        double variance = stddev.get(0, 0)[0] * stddev.get(0, 0)[0];
        return variance < blurThreshold;
    }

    private int imageHash(Mat image) {
        Mat resized = new Mat();
        Imgproc.resize(image, resized, new Size(8, 8));
        Imgproc.cvtColor(resized, resized, Imgproc.COLOR_BGR2GRAY);

        int hash = 0;
        for (int y = 0; y < resized.rows(); y++) {
            for (int x = 0; x < resized.cols(); x++) {
                hash = 31 * hash + (int) resized.get(y, x)[0];
            }
        }
        return hash;
    }

    private Prediction runInference(Mat image) {

        try {

            Mat resized = new Mat();
            Imgproc.resize(
                    image,
                    resized,
                    new Size(inputWidth, inputHeight)
            );

            Mat rgb = new Mat();
            Imgproc.cvtColor(
                    resized,
                    rgb,
                    Imgproc.COLOR_BGR2RGB
            );

            rgb.convertTo(
                    rgb,
                    CvType.CV_32FC3,
                    1.0 / 255.0
            );

            float[] data =
                    new float[(int) (rgb.total() * rgb.channels())];

            rgb.get(0, 0, data);

            FloatBuffer buffer = FloatBuffer.wrap(data);

            long[] shape = {
                    1,
                    3,
                    inputHeight,
                    inputWidth
            };

            try (OnnxTensor inputTensor =
                         OnnxTensor.createTensor(
                                 ortEnvironment,
                                 buffer,
                                 shape
                         )) {

                String inputName =
                        ortSession.getInputNames()
                                .iterator()
                                .next();

                Map<String, OnnxTensor> inputs =
                        Map.of(inputName, inputTensor);

                try (OrtSession.Result result =
                             ortSession.run(inputs)) {

                    float[][] output =
                            (float[][]) result.get(0).getValue();

                    int bestIndex = 0;
                    float bestProbability = output[0][0];

                    for (int i = 1; i < output[0].length; i++) {

                        if (output[0][i] > bestProbability) {
                            bestProbability = output[0][i];
                            bestIndex = i;
                        }
                    }

                    String label =
                            bestIndex < cvLabels.length
                                    ? cvLabels[bestIndex]
                                    : "unknown";

                    return new Prediction(
                            label,
                            bestProbability
                    );
                }
            }

        } catch (Exception ex) {

            ex.printStackTrace();

            return new Prediction(
                    "unknown",
                    0.0
            );
        }
    }

    private record Prediction(
            String label,
            double confidence
    ) {
    }

    private boolean isMismatch(String complaintText, String predictedLabel) {
        String text = complaintText.toLowerCase();

        if (predictedLabel == null) return true;

        return switch (predictedLabel.toLowerCase()) {
            case "water" -> !(text.contains("water") || text.contains("leak") || text.contains("pipe"));
            case "roads" -> !(text.contains("road") || text.contains("pothole") || text.contains("bridge"));
            case "sanitation" -> !(text.contains("garbage") || text.contains("dirty") || text.contains("drain"));
            case "electricity" -> !(text.contains("light") || text.contains("power") || text.contains("electric"));
            default -> false;
        };
    }

    private String fraudLevelFromScore(int score) {
        if (score >= 70) return "HIGH_RISK";
        if (score >= 40) return "MEDIUM_RISK";
        if (score >= 15) return "LOW_RISK";
        return "SAFE";
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }


}