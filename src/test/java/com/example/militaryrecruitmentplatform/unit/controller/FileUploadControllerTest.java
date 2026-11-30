
package com.example.militaryrecruitmentplatform.unit.controller;

import com.example.militaryrecruitmentplatform.controller.FileUploadController;
import com.example.militaryrecruitmentplatform.service.FileStorageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileUploadControllerTest {

    @Mock
    private FileStorageService fileStorageService;

    @InjectMocks
    private FileUploadController fileUploadController;

    @Test
    void shouldUploadFileSuccessfully() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "document.pdf",
                "application/pdf",
                "test content".getBytes()
        );

        when(fileStorageService.storeFile(file))
                .thenReturn("/files/document.pdf");

        ResponseEntity<?> response =
                fileUploadController.uploadFile(file);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertEquals("/files/document.pdf", body.get("url"));

        verify(fileStorageService).storeFile(file);
    }

    @Test
    void shouldReturnBadRequestWhenUploadThrowsIOException() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "document.pdf",
                "application/pdf",
                "test content".getBytes()
        );

        when(fileStorageService.storeFile(file))
                .thenThrow(new IOException("Storage unavailable"));

        ResponseEntity<?> response =
                fileUploadController.uploadFile(file);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(
                "Erreur upload : Storage unavailable",
                response.getBody()
        );

        verify(fileStorageService).storeFile(file);
    }

    @Test
    void shouldPassReceivedFileToStorageService() throws IOException {
        MultipartFile file = mock(MultipartFile.class);

        when(fileStorageService.storeFile(file))
                .thenReturn("/files/test.png");

        fileUploadController.uploadFile(file);

        verify(fileStorageService, times(1)).storeFile(file);
    }
}
