package com.campus.recruitment.modules.student.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("stu_student")
public class Student extends BaseEntity {

    @TableField("user_id")
    private Long userId;

    @TableField("student_no")
    private String studentNo;

    @TableField("college_id")
    private Long collegeId;

    @TableField("major_id")
    private Long majorId;

    @TableField("class_name")
    private String className;

    @TableField("grade")
    private String grade;

    @TableField("degree")
    private String degree;

    /**
     * 性别：0-未知，1-男，2-女
     */
    @TableField("gender")
    private Integer gender;

    @TableField("birthday")
    private LocalDate birthday;

    @TableField("enrollment_year")
    private Integer enrollmentYear;

    @TableField("graduation_year")
    private Integer graduationYear;

    @TableField("is_graduated")
    private Boolean isGraduated;

    @TableField("employment_status")
    private String employmentStatus;
}
