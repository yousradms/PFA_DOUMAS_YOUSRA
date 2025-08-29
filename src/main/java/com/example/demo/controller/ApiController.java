//package com.example.demo.controller;
//
//import com.example.demo.model.ApiRequest;
//import com.example.demo.service.FileProcessingService;
//import com.example.demo.service.YamlDownloadService;
//import jakarta.servlet.http.HttpServletRequest;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.core.io.ByteArrayResource;
//import org.springframework.core.io.FileSystemResource;
//import org.springframework.core.io.Resource;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.ByteArrayOutputStream;
//import java.io.FileOutputStream;
//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.util.Arrays;
//import java.util.List;
//import java.util.zip.ZipEntry;
//import java.util.zip.ZipOutputStream;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//@Controller
//public class ApiController {
//
//    @Autowired
//    private FileProcessingService fileProcessingService;
//
//    @Autowired
//    private YamlDownloadService yamlDownloadService;
//    private static final Logger logger = LoggerFactory.getLogger(ApiController.class);
//    @GetMapping("/hi")
//    public String test(){
//        return "test" ;
//    }
//    @GetMapping("/")
//    public String showInputForm(Model model) {
//        model.addAttribute("apiRequest", new ApiRequest());
//        return "input";
//    }
//
//    @PostMapping("/process")
//    public String processApi(@ModelAttribute ApiRequest apiRequest, @RequestParam("openapiFile") MultipartFile openapiFile, Model model) {
//        return fileProcessingService.processApiRequest(apiRequest, openapiFile, model);
//    }
//
//    @GetMapping("/download/**")
//    public ResponseEntity<Resource> downloadFile(HttpServletRequest request, @RequestParam String outputDir) {
//        return yamlDownloadService.downloadSingleFile(request, outputDir);
//    }
//
//    @GetMapping("/download/all")
//    public ResponseEntity<Resource> downloadAllFiles(@RequestParam("outputDir") String outputDir, @RequestParam("generatedFiles") String generatedFilesParam) throws IOException {
//        Path outputPath = Paths.get(outputDir);
//        if (!Files.exists(outputPath)) {
//            logger.warn("Répertoire de sortie non trouvé : {}", outputDir);
//            return ResponseEntity.notFound().build();
//        }
//
//        // Convertir la chaîne en liste
//        List<String> generatedFiles = Arrays.asList(generatedFilesParam.split(","));
//        Path zipFile = Files.createTempFile("yaml-files", ".zip");
//        try (FileOutputStream fos = new FileOutputStream(zipFile.toFile());
//             ZipOutputStream zos = new ZipOutputStream(fos)) {
//            for (String relativePath : generatedFiles) {
//                Path fullPath = outputPath.resolve(relativePath.trim());
//                if (Files.exists(fullPath) && Files.isRegularFile(fullPath) && fullPath.toString().endsWith(".yaml")) {
//                    try {
//                        String entryName = relativePath.trim().replace("\\", "/");
//                        zos.putNextEntry(new ZipEntry(entryName));
//                        Files.copy(fullPath, zos);
//                        zos.closeEntry();
//                    } catch (IOException e) {
//                        logger.error("Erreur lors de l'ajout du fichier {} au ZIP : {}", relativePath, e.getMessage());
//                    }
//                } else {
//                    logger.warn("Fichier non trouvé ou non valide : {}", fullPath);
//                }
//            }
//        }
//
//        Resource resource = new FileSystemResource(zipFile.toFile());
//        HttpHeaders headers = new HttpHeaders();
//        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=api-files.zip");
//        headers.add(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
//        headers.add(HttpHeaders.PRAGMA, "no-cache");
//        headers.add(HttpHeaders.EXPIRES, "0");
//
//        return ResponseEntity.ok()
//                .headers(headers)
//                .contentLength(zipFile.toFile().length())
//                .contentType(MediaType.parseMediaType("application/zip"))
//                .body(resource);
//    }
//
//    @GetMapping("/parametres")
//    public String parametres() {
//        return "parameters";
//    }
//}

package com.example.demo.controller;

import com.example.demo.model.ApiRequest;
import com.example.demo.service.FileProcessingService;
import com.example.demo.service.YamlDownloadService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Controller
public class ApiController {

    @Autowired
    private FileProcessingService fileProcessingService;

    @Autowired
    private YamlDownloadService yamlDownloadService;

    @GetMapping("/hi")
    public String test() {
        return "test";
    }

    @GetMapping("/")
    public String showInputForm(Model model) {
        model.addAttribute("apiRequest", new ApiRequest());
        return "input";
    }

    @PostMapping("/process")
    public String processApi(@ModelAttribute ApiRequest apiRequest, @RequestParam("openapiFile") MultipartFile openapiFile, Model model, HttpSession session) {
        String result = fileProcessingService.processApiRequest(apiRequest, openapiFile, model);
        if (model.containsAttribute("generatedFiles")) {
            session.setAttribute("generatedFiles", model.asMap().get("generatedFiles"));
            session.setAttribute("generatedFileNames", model.asMap().get("generatedFileNames"));
        }
        return result;
    }

    @GetMapping("/download/**")
    public ResponseEntity<Resource> downloadFile(HttpServletRequest request, HttpSession session) {
        @SuppressWarnings("unchecked")
        Map<String, byte[]> generatedFiles = (Map<String, byte[]>) session.getAttribute("generatedFiles");
        if (generatedFiles == null) {
            return ResponseEntity.notFound().build();
        }
        return yamlDownloadService.downloadSingleFile(request, generatedFiles);
    }

    @GetMapping("/download/all")
    public ResponseEntity<Resource> downloadAllFiles(HttpSession session) throws Exception {
        @SuppressWarnings("unchecked")
        Map<String, byte[]> generatedFiles = (Map<String, byte[]>) session.getAttribute("generatedFiles");
        if (generatedFiles == null) {
            return ResponseEntity.notFound().build();
        }
        return yamlDownloadService.downloadAllFiles(generatedFiles);
    }

    @GetMapping("/parametres")
    public String parametres() {
        return "parameters";
    }
}