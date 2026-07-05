package com.campus.recruitment.modules.student.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfileVO {

    private Long studentId;
    private Long userId;
    private String studentNo;
    private String collegeName;
    private String majorName;
    private String className;
    private String grade;
    private String degree;
    private Integer gender;
    private LocalDate birthday;
    private Integer enrollmentYear;
    private Integer graduationYear;
    private String employmentStatus;
}
