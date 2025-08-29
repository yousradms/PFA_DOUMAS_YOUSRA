//package com.example.demo.service;
//
//import jakarta.servlet.http.HttpServletRequest;
//import org.springframework.core.io.FileSystemResource;
//import org.springframework.core.io.Resource;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.stereotype.Service;
//import org.springframework.util.AntPathMatcher;
//import org.springframework.web.servlet.HandlerMapping;
//
//import java.io.File;
//import java.io.FileOutputStream;
//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.util.zip.ZipEntry;
//import java.util.zip.ZipOutputStream;
//
//@Service
//public class YamlDownloadService {
//
//    public ResponseEntity<Resource> downloadSingleFile(HttpServletRequest request, String outputDir) {
//        String path = (String) request.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);
//        String bestMatchPattern = (String) request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
//        AntPathMatcher apm = new AntPathMatcher();
//        String fileName = apm.extractPathWithinPattern(bestMatchPattern, path);
//
//        File file = new File(outputDir, fileName);
//        if (!file.exists() || !file.getAbsolutePath().startsWith(new File(outputDir).getAbsolutePath())) {
//            return ResponseEntity.notFound().build();
//        }
//        Resource resource = new FileSystemResource(file);
//        HttpHeaders headers = new HttpHeaders();
//        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + file.getName());
//        headers.add(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
//        headers.add(HttpHeaders.PRAGMA, "no-cache");
//        headers.add(HttpHeaders.EXPIRES, "0");
//        return ResponseEntity.ok()
//                .headers(headers)
//                .contentLength(file.length())
//                .contentType(MediaType.parseMediaType("application/x-yaml"))
//                .body(resource);
//    }
//
//    public ResponseEntity<Resource> downloadAllFiles(String outputDir) {
//        try {
//            Path outputPath = Paths.get(outputDir);
//            if (!Files.exists(outputPath)) {
//                return ResponseEntity.notFound().build();
//            }
//
//            Path zipFile = Files.createTempFile("yaml-files", ".zip");
//            try (FileOutputStream fos = new FileOutputStream(zipFile.toFile());
//                 ZipOutputStream zos = new ZipOutputStream(fos)) {
//                Files.walk(outputPath)
//                        .filter(Files::isRegularFile)
//                        .filter(path -> path.toString().endsWith(".yaml"))
//                        .forEach(path -> {
//                            try {
//                                String entryName = outputPath.relativize(path).toString().replace("\\", "/");
//                                zos.putNextEntry(new ZipEntry(entryName));
//                                Files.copy(path, zos);
//                                zos.closeEntry();
//                            } catch (IOException e) {
//                                e.printStackTrace();
//                            }
//                        });
//            }
//
//            Resource resource = new FileSystemResource(zipFile.toFile());
//            HttpHeaders headers = new HttpHeaders();
//            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=api-files.zip");
//            headers.add(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
//            headers.add(HttpHeaders.PRAGMA, "no-cache");
//            headers.add(HttpHeaders.EXPIRES, "0");
//
//            return ResponseEntity.ok()
//                    .headers(headers)
//                    .contentLength(zipFile.toFile().length())
//                    .contentType(MediaType.parseMediaType("application/zip"))
//                    .body(resource);
//        } catch (IOException e) {
//            return ResponseEntity.status(500).build();
//        }
//    }
//}

package com.example.demo.service;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.servlet.HandlerMapping;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
public class YamlDownloadService {

    public ResponseEntity<Resource> downloadSingleFile(HttpServletRequest request, Map<String, byte[]> generatedFiles) {
        String path = (String) request.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);
        String bestMatchPattern = (String) request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        AntPathMatcher apm = new AntPathMatcher();
        String fileName = apm.extractPathWithinPattern(bestMatchPattern, path);

        byte[] fileContent = generatedFiles.get(fileName);
        if (fileContent == null) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new ByteArrayResource(fileContent);
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName.substring(fileName.lastIndexOf("/") + 1));
        headers.add(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
        headers.add(HttpHeaders.PRAGMA, "no-cache");
        headers.add(HttpHeaders.EXPIRES, "0");

        return ResponseEntity.ok()
                .headers(headers)
                .contentLength(fileContent.length)
                .contentType(MediaType.parseMediaType("application/x-yaml"))
                .body(resource);
    }

    public ResponseEntity<Resource> downloadAllFiles(Map<String, byte[]> generatedFiles) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            for (Map.Entry<String, byte[]> entry : generatedFiles.entrySet()) {
                String fileName = entry.getKey();
                if (fileName.endsWith(".yaml")) {
                    zos.putNextEntry(new ZipEntry(fileName));
                    zos.write(entry.getValue());
                    zos.closeEntry();
                }
            }
        }

        byte[] zipContent = baos.toByteArray();
        Resource resource = new ByteArrayResource(zipContent);
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=api-files.zip");
        headers.add(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
        headers.add(HttpHeaders.PRAGMA, "no-cache");
        headers.add(HttpHeaders.EXPIRES, "0");

        return ResponseEntity.ok()
                .headers(headers)
                .contentLength(zipContent.length)
                .contentType(MediaType.parseMediaType("application/zip"))
                .body(resource);
    }
}