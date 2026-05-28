package com.re.miniprojecss6.coursecatalog.service.impl;

import com.re.miniprojecss6.coursecatalog.dto.CourseRequestDTO;
import com.re.miniprojecss6.coursecatalog.dto.CourseResponseDTO;
import com.re.miniprojecss6.coursecatalog.entity.Course;
import com.re.miniprojecss6.coursecatalog.exception.ResourceNotFoundException;
import com.re.miniprojecss6.coursecatalog.repository.CourseRepository;
import com.re.miniprojecss6.coursecatalog.service.CourseService;
import com.re.miniprojecss6.coursecatalog.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
public class CourseServiceImpl implements CourseService {

    @Autowired
    private CourseRepository repository;

    @Autowired
    private FileStorageService fileStorageService;

    private CourseResponseDTO toDTO(Course c) {
        return new CourseResponseDTO(c.getId(), c.getName(), c.getDescription(), c.getPrice(), c.getImageUrl());
    }

    @Override
    public Page<CourseResponseDTO> getAll(Pageable pageable) {
        return repository.findAll(pageable).map(this::toDTO);
    }

    @Override
    public CourseResponseDTO getById(Long id) {
        Course c = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + id));
        return toDTO(c);
    }

    @Override
    public CourseResponseDTO create(CourseRequestDTO dto) {
        Course c = new Course(dto.getName(), dto.getDescription(), dto.getPrice());
        c = repository.save(c);
        return toDTO(c);
    }

    @Override
    public CourseResponseDTO update(Long id, CourseRequestDTO dto) {
        Course c = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + id));
        c.setName(dto.getName());
        c.setDescription(dto.getDescription());
        c.setPrice(dto.getPrice());
        c = repository.save(c);
        return toDTO(c);
    }

    @Override
    @Transactional
    public CourseResponseDTO patch(Long id, Map<String, Object> updates) {
        Course c = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + id));
        if (updates.containsKey("name")) c.setName((String) updates.get("name"));
        if (updates.containsKey("description")) c.setDescription((String) updates.get("description"));
        if (updates.containsKey("price")) {
            Object v = updates.get("price");
            if (v instanceof Number) c.setPrice(((Number) v).doubleValue());
            else c.setPrice(Double.valueOf(v.toString()));
        }
        repository.save(c);
        return toDTO(c);
    }

    @Override
    public void delete(Long id) {
        Course c = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + id));
        if (c.getImageUrl() != null) {
            // imageUrl stored as filename or path; keep only filename if contains '/'
            String filename = c.getImageUrl();
            if (filename.contains("/")) filename = filename.substring(filename.lastIndexOf('/') + 1);
            fileStorageService.deleteFile(filename);
        }
        repository.deleteById(id);
    }

    @Override
    public CourseResponseDTO uploadImage(Long id, MultipartFile file) throws IOException {
        Course c = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + id));
        // validate content type
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Only image files are allowed");
        }
        // delete old
        if (c.getImageUrl() != null) {
            String old = c.getImageUrl();
            if (old.contains("/")) old = old.substring(old.lastIndexOf('/') + 1);
            fileStorageService.deleteFile(old);
        }
        String filename = fileStorageService.storeFile(file);
        // set imageUrl as /uploads/{filename}
        c.setImageUrl("/uploads/" + filename);
        repository.save(c);
        return toDTO(c);
    }

    @Override
    public void deleteImage(Long id) {
        Course c = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + id));
        if (c.getImageUrl() == null) throw new ResourceNotFoundException("Course has no image to delete");
        String filename = c.getImageUrl();
        if (filename.contains("/")) filename = filename.substring(filename.lastIndexOf('/') + 1);
        fileStorageService.deleteFile(filename);
        c.setImageUrl(null);
        repository.save(c);
    }
}

