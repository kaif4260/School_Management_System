package com.school.schoolmanagementsystem.announcement;

import com.school.schoolmanagementsystem.announcement.dto.AnnouncementRequestDTO;
import com.school.schoolmanagementsystem.announcement.dto.AnnouncementResponseDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class AnnouncementService {

    private static final long MAX_PDF_SIZE = 5L * 1024 * 1024;

    private final AnnouncementRepository announcementRepository;
    private final Path uploadDirectory;

    public AnnouncementService(
            AnnouncementRepository announcementRepository,
            @Value("${app.announcement.upload-dir:uploads/announcements}")
            String uploadDir) {

        this.announcementRepository = announcementRepository;
        this.uploadDirectory = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();
    }

    public AnnouncementResponseDTO create(AnnouncementRequestDTO request) {
        validateRequest(request);

        Announcement announcement = new Announcement();
        announcement.setTitle(request.getTitle());
        announcement.setDescription(request.getDescription());
        announcement.setTargetAudience(request.getTargetAudience());
        announcement.setPublished(false);
        announcement.setCreatedAt(LocalDateTime.now());
        announcement.setPublishedAt(null);

        return convertToResponse(announcementRepository.save(announcement));
    }

    public List<AnnouncementResponseDTO> getAll() {
        return announcementRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public AnnouncementResponseDTO getById(Long id) {
        return convertToResponse(findAnnouncement(id));
    }

    public List<AnnouncementResponseDTO> getPublished() {
        return announcementRepository.findByPublishedTrue()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public List<AnnouncementResponseDTO> getByAudience(
            AnnouncementAudience audience) {

        return announcementRepository.findByTargetAudience(audience)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public List<AnnouncementResponseDTO> getPublishedByAudience(
            AnnouncementAudience audience) {

        return announcementRepository
                .findByPublishedTrueAndTargetAudience(audience)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public AnnouncementResponseDTO update(
            Long id,
            AnnouncementRequestDTO request) {

        validateRequest(request);

        Announcement announcement = findAnnouncement(id);
        announcement.setTitle(request.getTitle());
        announcement.setDescription(request.getDescription());
        announcement.setTargetAudience(request.getTargetAudience());

        return convertToResponse(announcementRepository.save(announcement));
    }

    public AnnouncementResponseDTO publish(Long id) {
        Announcement announcement = findAnnouncement(id);
        announcement.setPublished(true);
        announcement.setPublishedAt(LocalDateTime.now());

        return convertToResponse(announcementRepository.save(announcement));
    }

    public AnnouncementResponseDTO unpublish(Long id) {
        Announcement announcement = findAnnouncement(id);
        announcement.setPublished(false);
        announcement.setPublishedAt(null);

        return convertToResponse(announcementRepository.save(announcement));
    }

    @Transactional
    public AnnouncementResponseDTO uploadAttachment(
            Long id,
            MultipartFile file) {

        Announcement announcement = findAnnouncement(id);
        validatePdf(file);

        String fileName = UUID.randomUUID() + ".pdf";
        Path destination = uploadDirectory.resolve(fileName).normalize();

        if (!destination.startsWith(uploadDirectory)) {
            throw new IllegalArgumentException("Invalid attachment path");
        }

        String oldAttachmentUrl = announcement.getAttachmentUrl();

        try {
            Files.createDirectories(uploadDirectory);
            file.transferTo(destination);

            // Store a controlled application URL, not a filesystem path.
            announcement.setAttachmentUrl(
                    "/api/announcements/" + id + "/attachment/" + fileName
            );

            Announcement saved = announcementRepository.save(announcement);

            // Delete the previous file after the new file is stored.
            deleteStoredAttachment(oldAttachmentUrl);

            return convertToResponse(saved);

        } catch (IOException | RuntimeException ex) {
            try {
                Files.deleteIfExists(destination);
            } catch (IOException ignored) {
                // Keep the original exception.
            }
            throw new IllegalStateException(
                    "Could not save the PDF attachment", ex
            );
        }
    }

    /**
     * Returns only the PDF associated with this announcement.
     * The controller should serve this path through a controlled endpoint.
     */
    public Path getAttachmentPath(Long id) {
        Announcement announcement = findAnnouncement(id);
        String attachmentUrl = announcement.getAttachmentUrl();

        String prefix = "/api/announcements/" + id + "/attachment/";

        if (attachmentUrl == null || !attachmentUrl.startsWith(prefix)) {
            throw new IllegalArgumentException(
                    "This announcement has no PDF attachment"
            );
        }

        String fileName = attachmentUrl.substring(prefix.length());

        if (!fileName.matches("[0-9a-fA-F-]{36}\\.pdf")) {
            throw new IllegalStateException("Invalid attachment reference");
        }

        Path path = uploadDirectory.resolve(fileName).normalize();

        if (!path.startsWith(uploadDirectory) || !Files.isRegularFile(path)) {
            throw new IllegalArgumentException("PDF attachment file not found");
        }

        return path;
    }


    /**
     * Returns an attachment only when its announcement is published
     * and the requested filename matches the stored attachment URL.
     */
    public Path getPublicAttachmentPath(Long id, String fileName) {
        Announcement announcement = findAnnouncement(id);

        if (!announcement.isPublished()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND,
                    "Attachment not found"
            );
        }

        if (fileName == null
                || !fileName.matches("[0-9a-fA-F-]{36}\\.pdf")) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND,
                    "Attachment not found"
            );
        }

        String expectedUrl =
                "/api/announcements/" + id + "/attachment/" + fileName;

        if (!expectedUrl.equals(announcement.getAttachmentUrl())) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND,
                    "Attachment not found"
            );
        }

        try {
            return getAttachmentPath(id);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND,
                    "Attachment not found"
            );
        }
    }

    @Transactional
    public void delete(Long id) {
        Announcement announcement = findAnnouncement(id);
        String attachmentUrl = announcement.getAttachmentUrl();

        announcementRepository.delete(announcement);
        deleteStoredAttachment(attachmentUrl);
    }

    private Announcement findAnnouncement(Long id) {
        return announcementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Announcement not found with id: " + id
                ));
    }

    private void validatePdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a PDF file");
        }

        if (file.getSize() > MAX_PDF_SIZE) {
            throw new IllegalArgumentException(
                    "PDF attachment cannot exceed 5 MB"
            );
        }

        String originalName = file.getOriginalFilename();

        if (originalName == null
                || !originalName.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF files are allowed");
        }

        String contentType = file.getContentType();

        if (contentType != null
                && !contentType.equalsIgnoreCase("application/pdf")
                && !contentType.equalsIgnoreCase("application/octet-stream")) {
            throw new IllegalArgumentException("Only PDF files are allowed");
        }

        try (var inputStream = file.getInputStream()) {
            byte[] header = inputStream.readNBytes(5);

            if (header.length != 5
                    || header[0] != '%'
                    || header[1] != 'P'
                    || header[2] != 'D'
                    || header[3] != 'F'
                    || header[4] != '-') {
                throw new IllegalArgumentException(
                        "The selected file is not a valid PDF"
                );
            }
        } catch (IOException ex) {
            throw new IllegalArgumentException(
                    "Could not validate the PDF file", ex
            );
        }
    }

    private void deleteStoredAttachment(String attachmentUrl) {
        if (attachmentUrl == null || attachmentUrl.isBlank()) {
            return;
        }

        int lastSlash = attachmentUrl.lastIndexOf('/');
        if (lastSlash < 0) {
            return;
        }

        String fileName = attachmentUrl.substring(lastSlash + 1);

        if (!fileName.matches("[0-9a-fA-F-]{36}\\.pdf")) {
            return;
        }

        Path path = uploadDirectory.resolve(fileName).normalize();

        if (!path.startsWith(uploadDirectory)) {
            return;
        }

        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
            // A cleanup failure should not hide the primary operation.
        }
    }

    private void validateRequest(AnnouncementRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException(
                    "Announcement request is required"
            );
        }

        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new IllegalArgumentException(
                    "Announcement title is required"
            );
        }

        if (request.getTitle().length() > 200) {
            throw new IllegalArgumentException(
                    "Announcement title cannot exceed 200 characters"
            );
        }

        if (request.getDescription() == null
                || request.getDescription().isBlank()) {
            throw new IllegalArgumentException(
                    "Announcement description is required"
            );
        }

        if (request.getTargetAudience() == null) {
            throw new IllegalArgumentException(
                    "Target audience is required"
            );
        }
    }

    private AnnouncementResponseDTO convertToResponse(
            Announcement announcement) {

        return new AnnouncementResponseDTO(
                announcement.getId(),
                announcement.getTitle(),
                announcement.getDescription(),
                announcement.getTargetAudience(),
                announcement.isPublished(),
                announcement.getCreatedAt(),
                announcement.getPublishedAt(),
                announcement.getAttachmentUrl()
        );
    }
}