package com.school.schoolmanagementsystem.announcement;

import com.school.schoolmanagementsystem.announcement.dto.AnnouncementRequestDTO;
import com.school.schoolmanagementsystem.announcement.dto.AnnouncementResponseDTO;
import org.springframework.web.bind.annotation.*;

import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Path;
import org.springframework.core.io.FileSystemResource;
import java.util.List;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    public AnnouncementController(
            AnnouncementService announcementService) {

        this.announcementService =
                announcementService;
    }


    // CREATE
    @PostMapping
    public AnnouncementResponseDTO create(
            @RequestBody AnnouncementRequestDTO request) {

        return announcementService.create(request);
    }

    @PostMapping(
            value = "/{id}/attachment",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public AnnouncementResponseDTO uploadAttachment(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {

        return announcementService.uploadAttachment(id, file);
    }


    // GET ALL
    @GetMapping
    public List<AnnouncementResponseDTO> getAll() {

        return announcementService.getAll();
    }


    // PUBLIC PDF DOWNLOAD
    @GetMapping("/{id}/attachment/{fileName:.+}")
    public ResponseEntity<Resource> downloadAttachment(
            @PathVariable Long id,
            @PathVariable String fileName) {

        Path path = announcementService.getPublicAttachmentPath(
                id,
                fileName
        );

        Resource resource = new FileSystemResource(path);

        if (!resource.exists() || !resource.isReadable()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Attachment not found"
            );
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        org.springframework.http.ContentDisposition
                                .attachment()
                                .filename(resource.getFilename())
                                .build()
                                .toString()
                )
                .body(resource);
    }

    // GET BY ID
    @GetMapping("/{id}")
    public AnnouncementResponseDTO getById(
            @PathVariable Long id) {

        return announcementService.getById(id);
    }


    // GET PUBLISHED
    @GetMapping("/published")
    public List<AnnouncementResponseDTO> getPublished() {

        return announcementService.getPublished();
    }


    // GET BY AUDIENCE
    @GetMapping("/audience/{audience}")
    public List<AnnouncementResponseDTO> getByAudience(
            @PathVariable AnnouncementAudience audience) {

        return announcementService.getByAudience(
                audience
        );
    }


    // GET PUBLISHED BY AUDIENCE
    @GetMapping("/published/audience/{audience}")
    public List<AnnouncementResponseDTO>
    getPublishedByAudience(
            @PathVariable AnnouncementAudience audience) {

        return announcementService
                .getPublishedByAudience(audience);
    }


    // UPDATE
    @PutMapping("/{id}")
    public AnnouncementResponseDTO update(
            @PathVariable Long id,
            @RequestBody AnnouncementRequestDTO request) {

        return announcementService.update(
                id,
                request
        );
    }


    // PUBLISH
    @PutMapping("/{id}/publish")
    public AnnouncementResponseDTO publish(
            @PathVariable Long id) {

        return announcementService.publish(id);
    }


    // UNPUBLISH
    @PutMapping("/{id}/unpublish")
    public AnnouncementResponseDTO unpublish(
            @PathVariable Long id) {

        return announcementService.unpublish(id);
    }


    // DELETE
    @DeleteMapping("/{id}")
    public String delete(
            @PathVariable Long id) {

        announcementService.delete(id);

        return "Announcement deleted successfully";
    }
}