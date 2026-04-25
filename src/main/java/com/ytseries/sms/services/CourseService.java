package com.ytseries.sms.services;


import com.ytseries.sms.dao.CourseDao;
import com.ytseries.sms.dao.InstructorDao;
import com.ytseries.sms.dto.CourseDTO;
import com.ytseries.sms.dto.ResponseModel;
import com.ytseries.sms.entity.Course;
import com.ytseries.sms.entity.Instructor;
import com.ytseries.sms.entity.enums.Category;
import com.ytseries.sms.entity.enums.Status;
import com.ytseries.sms.util.APIMessages;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;

import static com.ytseries.sms.dto.ResponseModel.not_found;
@Slf4j
@Service
public class CourseService {
    @Autowired
    private CourseDao courseDao;
    @Autowired
    private InstructorDao instructorDao;

    public ResponseModel insertCourse(CourseDTO courseDTO) {
        log.info("insertCourse Method Executed");
        Instructor instructor = instructorDao.findById(courseDTO.getInstructorId());
        if (instructor == null) {
            return not_found(
                    APIMessages.INSRUCTOR_NOT_FOUND,
                    null
            );
        }
        boolean courseNameExist = courseDao.existByName(courseDTO.getCourseName());
        if (courseNameExist) {
            return ResponseModel.conflict(
                    APIMessages.INSTRUCTOR_NAME_EXISTS,
                    null
            );
        }
        log.debug("All Validation done Ready to Insert new Course");
        Course course = courseDTO.toEntity(instructor);
        courseDao.save(course);
        log.info("insertCourse Method Execution END Preparing Response");
        return ResponseModel.created(
                APIMessages.INSTRUCTOR_CREATED,
                CourseDTO.toDTO(course)
        );
    }

    public ResponseModel getAllCourse(int pageSize, int pageNo) {
        Pageable pageable = PageRequest.of(pageNo - 1, pageSize);
        Page<Course> courses = courseDao.findAllByStatus(Status.ACTIVE, pageable);
        List<CourseDTO> dtos = courses.getContent()
                .stream()
                .map(CourseDTO::toDTO)
                .toList();

        Map<String, Object> pageResult = new HashMap<>();
        pageResult.put("pageSize", pageSize);
        pageResult.put("pageNo", pageNo);
        pageResult.put("totalRecords", courses.getTotalElements());
        pageResult.put("pageCount", courses.getTotalPages());

        Map<String, Object> result = new HashMap<>();
        result.put("data", dtos);
        result.put("pageResult", pageResult);

        return ResponseModel.success(
                APIMessages.COURSE_FOUND,
                result
        );
    }
    public ResponseModel getCourseById(String courseId) {
        Course course = courseDao.findById(courseId);
        if(course == null) {
            return ResponseModel.not_found(APIMessages.COURSE_NOT_FOUND, null);
        }

        return ResponseModel.success(
                APIMessages.COURSE_FOUND,
                CourseDTO.toDTO(course)
        );
    }
    public ResponseModel updateCourse(String id, CourseDTO dto) {
        Course course = courseDao.findById(id);
        if (course == null) {
            return ResponseModel.not_found(
                    APIMessages.COURSE_NOT_FOUND,
                    null);
        }

        Instructor instructor = null;
        if (dto.getInstructorId() != null) {
            instructor = instructorDao.findById(id);
            if (instructor == null) {
                return ResponseModel.not_found(
                        APIMessages.INSRUCTOR_NOT_FOUND,
                        null
                );
            }
        }
        if(dto.getCourseName() != null && !dto.getCourseName().equals(course.getCourseName())) {
            boolean courseNameExist = courseDao.existByName(dto.getCourseName());
            if(courseNameExist) {
                return ResponseModel.conflict(
                        APIMessages.COURSE_NAME_EXISTS,
                        null
                );
            }
        }
        course = dto.toUpdateEntity(course, instructor);
        course = courseDao.save(course);

        return ResponseModel.success(
                APIMessages.COURSE_UPDATED,
                CourseDTO.toDTO(course)
        );
    }
    public ResponseModel deleteCourse(String id) {
        Course course = courseDao.findById(id);
        if(course == null) {
            return ResponseModel.not_found(
                    APIMessages.COURSE_NOT_FOUND,
                    null
            );
        }

        course.setStatus(Status.DELETED);
        courseDao.save(course);
        return ResponseModel.success(
                APIMessages.COURSE_DELETED,
                CourseDTO.toDTO(course)
        );
    }
    public ResponseModel filterByCategory(String name,int pageSize,int pageNo) {
        Pageable pageable = PageRequest.of(pageNo - 1, pageSize);
//        try {
            Page<Course> courses=courseDao. findAllByCategory(Category.valueOf(name.toUpperCase()),pageable);
            List<CourseDTO> dtos = courses.getContent()
                    .stream()
                    .map(CourseDTO::toDTO)
                    .toList();

            Map<String, Object> pageResult = new HashMap<>();
            pageResult.put("pageSize", pageSize);
            pageResult.put("pageNo", pageNo);
            pageResult.put("totalRecords", courses.getTotalElements());
            pageResult.put("pageCount", courses.getTotalPages());

            Map<String, Object> result = new HashMap<>();
            result.put("data", dtos);
            result.put("pageResult", pageResult);

            return ResponseModel.success(
                    APIMessages.COURSE_FOUND,
                    result
            );
//        }catch(Exception e){
//            return ResponseModel.not_found(
//                    APIMessages.CATEGORY_NAME_NOTFOUND,
//                    null
//            );
//        }
    }


}
