package com.re.miniprojecss6.coursecatalog.service;

import com.re.miniprojecss6.coursecatalog.dto.CourseRequestDTO;
import com.re.miniprojecss6.coursecatalog.dto.CourseResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

public interface CourseService {
    Page<CourseResponseDTO> getAll(Pageable pageable);

    CourseResponseDTO getById(Long id);

    CourseResponseDTO create(CourseRequestDTO dto);

    CourseResponseDTO update(Long id, CourseRequestDTO dto);

    CourseResponseDTO patch(Long id, Map<String, Object> updates);

    void delete(Long id);

    CourseResponseDTO uploadImage(Long id, MultipartFile file) throws IOException;

    void deleteImage(Long id);
}

