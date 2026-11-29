
package com.example.militaryrecruitmentplatform.unit.service;

import com.example.militaryrecruitmentplatform.service.FileStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

class FileStorageServiceTest {

    private FileStorageService service;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() throws Exception {
        service = new FileStorageService();

        Field uploadDir = FileStorageService.class.getDeclaredField("uploadDir");
        uploadDir.setAccessible(true);
        uploadDir.set(service, tempDir.toString());

        Field maxSize = FileStorageService.class.getDeclaredField("maxFileSize");
        maxSize.setAccessible(true);
        maxSize.setLong(service, 1024 * 1024);

        service.init();
    }

    @Test
    void shouldUploadValidPdf() throws IOException {
        byte[] content = "%PDF-1.4\nValid PDF content".getBytes();

        MockMultipartFile file = new MockMultipartFile(
                "file", "document.pdf", "application/pdf", content
        );

        String url = service.storeFile(file);

        assertTrue(url.startsWith("/api/uploads/"));
        assertTrue(url.endsWith(".pdf"));

        String filename = url.substring("/api/uploads/".length());
        assertTrue(Files.exists(tempDir.resolve(filename)));
    }

    @Test
    void shouldRejectNullFile() {
        IOException exception = assertThrows(
                IOException.class,
                () -> service.storeFile(null)
        );

        assertEquals("Le fichier est vide", exception.getMessage());
    }

    @Test
    void shouldRejectEmptyFile() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "empty.pdf", "application/pdf", new byte[0]
        );

        assertThrows(IOException.class, () -> service.storeFile(file));
    }

    @Test
    void shouldRejectFileTooLarge() {
        byte[] content = new byte[1024 * 1024 + 1];

        MockMultipartFile file = new MockMultipartFile(
                "file", "large.pdf", "application/pdf", content
        );

        IOException exception = assertThrows(
                IOException.class,
                () -> service.storeFile(file)
        );

        assertTrue(exception.getMessage().contains("volumineux"));
    }

    @Test
    void shouldRejectInvalidFilename() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "", "application/pdf", "%PDF".getBytes()
        );

        assertThrows(IOException.class, () -> service.storeFile(file));
    }

    @Test
    void shouldRejectDangerousFilename() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "../document.pdf", "application/pdf", "%PDF".getBytes()
        );

        assertThrows(IOException.class, () -> service.storeFile(file));
    }

    @Test
    void shouldRejectUnsupportedExtension() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "document.exe", "application/pdf", "%PDF".getBytes()
        );

        assertThrows(IOException.class, () -> service.storeFile(file));
    }

    @Test
    void shouldRejectUnsupportedContentType() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "document.pdf", "text/plain", "%PDF".getBytes()
        );

        assertThrows(IOException.class, () -> service.storeFile(file));
    }

    @Test
    void shouldRejectInconsistentContentType() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "document.pdf", "image/jpeg", "%PDF".getBytes()
        );

        assertThrows(IOException.class, () -> service.storeFile(file));
    }

    @Test
    void shouldRejectInvalidFileSignature() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "document.pdf", "application/pdf",
                "This is not a PDF".getBytes()
        );

        assertThrows(IOException.class, () -> service.storeFile(file));
    }

    @Test
    void shouldRejectPdfWithSuspiciousContent() {
        byte[] content = "%PDF-1.4 /JavaScript alert(".getBytes();

        MockMultipartFile file = new MockMultipartFile(
                "file", "document.pdf", "application/pdf", content
        );

        IOException exception = assertThrows(
                IOException.class,
                () -> service.storeFile(file)
        );

        assertTrue(exception.getMessage().contains("non sécurisé"));
    }

    @Test
    void shouldDeleteUploadedFile() throws IOException {
        Path file = tempDir.resolve("document.pdf");
        Files.write(file, "%PDF".getBytes());

        service.deleteFile("/api/uploads/document.pdf");

        assertFalse(Files.exists(file));
    }

    @Test
    void shouldAcceptLegacyUploadUrlWhenDeleting() throws IOException {
        Path file = tempDir.resolve("document.pdf");
        Files.write(file, "%PDF".getBytes());

        service.deleteFile("/uploads/document.pdf");

        assertFalse(Files.exists(file));
    }

    @Test
    void shouldRejectInvalidDeleteUrl() {
        assertThrows(
                IOException.class,
                () -> service.deleteFile("document.pdf")
        );
    }

    @Test
    void shouldRejectNullDeleteUrl() {
        assertThrows(
                IOException.class,
                () -> service.deleteFile(null)
        );
    }

    @Test
    void shouldRejectPathTraversalWhenDeleting() {
        assertThrows(
                IOException.class,
                () -> service.deleteFile("/api/uploads/../secret.pdf")
        );
    }
}
