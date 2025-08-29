//package com.example.demo.service;
//
//import com.example.demo.model.ApiRequest;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import org.springframework.ui.Model;
//import org.springframework.web.multipart.MultipartFile;
//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.util.Map;
//
//@Service
//public class FileProcessingService {
//
//    @Autowired
//    private OpenApiProcessingService openApiProcessingService;
//
//    public String processApiRequest(ApiRequest apiRequest, MultipartFile openapiFile, Model model) {
//        try {
//            // Save the uploaded file temporarily
//            Path tempFile = Files.createTempFile("openapi", ".json");
//            Files.copy(openapiFile.getInputStream(), tempFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
//            String openapiPath = tempFile.toString();
//
//            Map<String, Object> result = openApiProcessingService.processApi(apiRequest, openapiPath);
//            if (result.containsKey("error")) {
//                model.addAttribute("error", result.get("error"));
//            } else {
//                String successMessage = (String) result.get("success");
//                model.addAttribute("success", successMessage);
//                model.addAttribute("stats", result.get("stats"));
//                model.addAttribute("generatedFiles", result.get("generatedFiles"));
//                String outputDir = successMessage.substring("Fichiers générés dans le dossier ".length());
//                model.addAttribute("outputDir", outputDir);
//            }
//            // Clean up the temporary file after processing
//            Files.deleteIfExists(tempFile);
//        } catch (IOException e) {
//            model.addAttribute("error", "Erreur lors du traitement : " + e.getMessage());
//        }
//        return "result";
//    }
//}

package com.example.demo.service;

import com.example.demo.model.ApiRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

@Service
public class FileProcessingService {

    @Autowired
    private OpenApiProcessingService openApiProcessingService;

    public String processApiRequest(ApiRequest apiRequest, MultipartFile openapiFile, Model model) {
        try {
            // Save the uploaded file temporarily
            Path tempFile = Files.createTempFile("openapi", ".json");
            Files.copy(openapiFile.getInputStream(), tempFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            String openapiPath = tempFile.toString();

            Map<String, Object> result = openApiProcessingService.processApi(apiRequest, openapiPath);
            if (result.containsKey("error")) {
                model.addAttribute("error", result.get("error"));
            } else {
                String successMessage = (String) result.get("success");
                model.addAttribute("success", successMessage);
                model.addAttribute("stats", result.get("stats"));
                model.addAttribute("generatedFileNames", result.get("generatedFileNames"));
                model.addAttribute("generatedFiles", result.get("generatedFiles"));
            }
            // Clean up the temporary file after processing
            Files.deleteIfExists(tempFile);
        } catch (IOException e) {
            model.addAttribute("error", "Erreur lors du traitement : " + e.getMessage());
        }
        return "result";
    }
}