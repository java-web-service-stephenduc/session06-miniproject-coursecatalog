package com.re.miniprojecss6.coursecatalog.repository;

import com.re.miniprojecss6.coursecatalog.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
}

