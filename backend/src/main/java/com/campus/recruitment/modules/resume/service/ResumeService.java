package com.campus.recruitment.modules.resume.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.modules.resume.dto.*;
import com.campus.recruitment.modules.resume.entity.Resume;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface ResumeService {

    PageResult<Resume> listResumes(Page<Resume> page);

    PageResult<Resume> listResumes(int page, int size);

    ResumeDetailVO getResumeDetail(Long resumeId);

    ResumeDetailVO getResume(Long resumeId);

    Resume createResume(CreateResumeRequest req);

    Resume createResume(ResumeCreateRequest req);

    void updateResume(Long resumeId, UpdateResumeRequest req);

    void updateResume(Long resumeId, ResumeUpdateRequest req);

    void setDefault(Long resumeId);

    void deleteResume(Long resumeId);

    void addEducation(Long resumeId, EducationRequest req);

    void updateEducation(Long eduId, EducationRequest req);

    void updateEducation(Long resumeId, Long eduId, EducationRequest req);

    void deleteEducation(Long eduId);

    void deleteEducation(Long resumeId, Long eduId);

    void addExperience(Long resumeId, ExperienceRequest req);

    void updateExperience(Long expId, ExperienceRequest req);

    void updateExperience(Long resumeId, Long expId, ExperienceRequest req);

    void deleteExperience(Long expId);

    void deleteExperience(Long resumeId, Long expId);

    void addProject(Long resumeId, ProjectRequest req);

    void updateProject(Long projId, ProjectRequest req);

    void updateProject(Long resumeId, Long projId, ProjectRequest req);

    void deleteProject(Long projId);

    void deleteProject(Long resumeId, Long projId);

    void updateSkills(Long resumeId, List<String> skills);

    CompletenessVO getCompleteness(Long resumeId);

    ResumeDetailVO ocrParse(MultipartFile file);

    String exportPdf(Long resumeId);
}
