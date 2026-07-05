package com.campus.recruitment.modules.resume.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.common.enums.ResultCode;
import com.campus.recruitment.common.exception.BusinessException;
import com.campus.recruitment.modules.resume.dto.*;
import com.campus.recruitment.modules.resume.entity.Education;
import com.campus.recruitment.modules.resume.entity.Experience;
import com.campus.recruitment.modules.resume.entity.Project;
import com.campus.recruitment.modules.resume.entity.Resume;
import com.campus.recruitment.modules.resume.entity.Skill;
import com.campus.recruitment.modules.resume.mapper.EducationMapper;
import com.campus.recruitment.modules.resume.mapper.ExperienceMapper;
import com.campus.recruitment.modules.resume.mapper.ProjectMapper;
import com.campus.recruitment.modules.resume.mapper.ResumeMapper;
import com.campus.recruitment.modules.resume.mapper.SkillMapper;
import com.campus.recruitment.modules.resume.service.ResumeService;
import com.campus.recruitment.modules.student.entity.Student;
import com.campus.recruitment.modules.student.mapper.StudentMapper;
import com.campus.recruitment.modules.user.entity.SysUser;
import com.campus.recruitment.modules.user.mapper.SysUserMapper;
import com.campus.recruitment.security.auth.UserContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeServiceImpl implements ResumeService {

    private final ResumeMapper resumeMapper;
    private final EducationMapper educationMapper;
    private final ExperienceMapper experienceMapper;
    private final ProjectMapper projectMapper;
    private final SkillMapper skillMapper;
    private final StudentMapper studentMapper;
    private final SysUserMapper sysUserMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResult<Resume> listResumes(int page, int size) {
        Page<Resume> pageParam = new Page<>(page, size);
        return listResumes(pageParam);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<Resume> listResumes(Page<Resume> page) {
        Long userId = UserContextHolder.getUserId();
        LambdaQueryWrapper<Resume> wrapper = new LambdaQueryWrapper<Resume>()
                .eq(Resume::getUserId, userId);
        Page<Resume> result = resumeMapper.selectPage(page, wrapper);
        return PageResult.of(result);
    }

    @Override
    @Transactional(readOnly = true)
    public ResumeDetailVO getResume(Long resumeId) {
        return getResumeDetail(resumeId);
    }

    @Override
    @Transactional(readOnly = true)
    public ResumeDetailVO getResumeDetail(Long resumeId) {
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "Resume not found");
        }

        List<Education> educations = educationMapper.selectList(
                new LambdaQueryWrapper<Education>().eq(Education::getResumeId, resumeId));
        List<Experience> experiences = experienceMapper.selectList(
                new LambdaQueryWrapper<Experience>().eq(Experience::getResumeId, resumeId));
        List<Project> projects = projectMapper.selectList(
                new LambdaQueryWrapper<Project>().eq(Project::getResumeId, resumeId));
        List<Skill> skills = skillMapper.selectList(
                new LambdaQueryWrapper<Skill>().eq(Skill::getResumeId, resumeId));

        String studentName = null;
        if (resume.getStudentId() != null) {
            Student student = studentMapper.selectById(resume.getStudentId());
            if (student != null && student.getUserId() != null) {
                SysUser user = sysUserMapper.selectById(student.getUserId());
                if (user != null) {
                    studentName = user.getRealName();
                }
            }
        }

        List<EducationRequest> eduRequests = educations.stream().map(e -> {
            EducationRequest req = new EducationRequest();
            req.setId(e.getId());
            req.setResumeId(e.getResumeId());
            req.setSchoolName(e.getSchoolName());
            req.setMajorName(e.getMajorName());
            req.setDegree(e.getDegree());
            req.setStartDate(e.getStartDate());
            req.setEndDate(e.getEndDate());
            req.setIsCurrent(e.getIsCurrent());
            req.setGpa(e.getGpa());
            req.setDescription(e.getDescription());
            req.setSortOrder(e.getSortOrder());
            return req;
        }).collect(Collectors.toList());

        List<ExperienceRequest> expRequests = experiences.stream().map(e -> {
            ExperienceRequest req = new ExperienceRequest();
            req.setId(e.getId());
            req.setResumeId(e.getResumeId());
            req.setCompanyName(e.getCompanyName());
            req.setPositionName(e.getPositionName());
            req.setStartDate(e.getStartDate());
            req.setEndDate(e.getEndDate());
            req.setIsCurrent(e.getIsCurrent());
            req.setDescription(e.getDescription());
            req.setSortOrder(e.getSortOrder());
            return req;
        }).collect(Collectors.toList());

        List<ProjectRequest> projRequests = projects.stream().map(p -> {
            ProjectRequest req = new ProjectRequest();
            req.setId(p.getId());
            req.setResumeId(p.getResumeId());
            req.setProjectName(p.getProjectName());
            req.setRole(p.getRole());
            req.setStartDate(p.getStartDate());
            req.setEndDate(p.getEndDate());
            req.setDescription(p.getDescription());
            req.setTechStack(p.getTechStack());
            req.setSortOrder(p.getSortOrder());
            return req;
        }).collect(Collectors.toList());

        List<String> skillNames = skills.stream()
                .map(Skill::getName)
                .collect(Collectors.toList());

        return ResumeDetailVO.builder()
                .id(resume.getId())
                .title(resume.getTitle())
                .studentName(studentName)
                .photoUrl(resume.getPhotoUrl())
                .selfIntro(resume.getSelfIntro())
                .completeness(resume.getCompleteness())
                .isDefault(resume.getIsDefault())
                .educations(eduRequests)
                .experiences(expRequests)
                .projects(projRequests)
                .skills(skillNames)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Resume createResume(ResumeCreateRequest req) {
        CreateResumeRequest createReq = new CreateResumeRequest();
        createReq.setTitle(req.getTitle());
        createReq.setTemplateId(req.getTemplateId());
        return createResume(createReq);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Resume createResume(CreateResumeRequest req) {
        Long userId = UserContextHolder.getUserId();
        Student student = studentMapper.selectOne(
                new LambdaQueryWrapper<Student>().eq(Student::getUserId, userId));
        if (student == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND, "Student profile not found");
        }

        Resume resume = new Resume();
        resume.setUserId(userId);
        resume.setStudentId(student.getId());
        resume.setTitle(req.getTitle());
        resume.setTemplateId(req.getTemplateId());
        resume.setStatus(0);
        resume.setIsDefault(false);
        resume.setCompleteness(0);
        resumeMapper.insert(resume);
        return resume;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateResume(Long resumeId, ResumeUpdateRequest req) {
        UpdateResumeRequest updateReq = new UpdateResumeRequest();
        updateReq.setTitle(req.getTitle());
        updateReq.setSelfIntro(req.getSelfIntro());
        updateReq.setPhotoUrl(req.getPhotoUrl());
        updateResume(resumeId, updateReq);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateResume(Long resumeId, UpdateResumeRequest req) {
        Resume resume = getResumeAndCheckOwnership(resumeId);
        UpdateWrapper<Resume> wrapper = new UpdateWrapper<Resume>()
                .eq("id", resumeId);
        if (req.getTitle() != null) {
            wrapper.set("title", req.getTitle());
        }
        if (req.getSelfIntro() != null) {
            wrapper.set("self_intro", req.getSelfIntro());
        }
        if (req.getPhotoUrl() != null) {
            wrapper.set("photo_url", req.getPhotoUrl());
        }
        resumeMapper.update(null, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long resumeId) {
        Long userId = UserContextHolder.getUserId();
        Resume resume = getResumeAndCheckOwnership(resumeId);

        // Set all other resumes to non-default
        UpdateWrapper<Resume> resetWrapper = new UpdateWrapper<Resume>()
                .eq("user_id", userId)
                .ne("id", resumeId)
                .set("is_default", false);
        resumeMapper.update(null, resetWrapper);

        // Set this resume as default
        UpdateWrapper<Resume> setWrapper = new UpdateWrapper<Resume>()
                .eq("id", resumeId)
                .set("is_default", true);
        resumeMapper.update(null, setWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteResume(Long resumeId) {
        Resume resume = getResumeAndCheckOwnership(resumeId);
        resumeMapper.deleteById(resumeId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addEducation(Long resumeId, EducationRequest req) {
        checkResumeOwnership(resumeId);
        Education education = new Education();
        education.setResumeId(resumeId);
        education.setSchoolName(req.getSchoolName());
        education.setMajorName(req.getMajorName());
        education.setDegree(req.getDegree());
        education.setStartDate(req.getStartDate());
        education.setEndDate(req.getEndDate());
        education.setIsCurrent(req.getIsCurrent());
        education.setGpa(req.getGpa());
        education.setDescription(req.getDescription());
        education.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : 0);
        educationMapper.insert(education);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateEducation(Long resumeId, Long eduId, EducationRequest req) {
        updateEducation(eduId, req);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateEducation(Long eduId, EducationRequest req) {
        Education education = educationMapper.selectById(eduId);
        if (education == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "Education not found");
        }
        checkResumeOwnership(education.getResumeId());

        UpdateWrapper<Education> wrapper = new UpdateWrapper<Education>().eq("id", eduId);
        if (req.getSchoolName() != null) wrapper.set("school_name", req.getSchoolName());
        if (req.getMajorName() != null) wrapper.set("major_name", req.getMajorName());
        if (req.getDegree() != null) wrapper.set("degree", req.getDegree());
        if (req.getStartDate() != null) wrapper.set("start_date", req.getStartDate());
        if (req.getEndDate() != null) wrapper.set("end_date", req.getEndDate());
        if (req.getIsCurrent() != null) wrapper.set("is_current", req.getIsCurrent());
        if (req.getGpa() != null) wrapper.set("gpa", req.getGpa());
        if (req.getDescription() != null) wrapper.set("description", req.getDescription());
        if (req.getSortOrder() != null) wrapper.set("sort_order", req.getSortOrder());
        educationMapper.update(null, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteEducation(Long resumeId, Long eduId) {
        deleteEducation(eduId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteEducation(Long eduId) {
        Education education = educationMapper.selectById(eduId);
        if (education == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "Education not found");
        }
        checkResumeOwnership(education.getResumeId());
        educationMapper.deleteById(eduId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addExperience(Long resumeId, ExperienceRequest req) {
        checkResumeOwnership(resumeId);
        Experience experience = new Experience();
        experience.setResumeId(resumeId);
        experience.setCompanyName(req.getCompanyName());
        experience.setPositionName(req.getPositionName());
        experience.setStartDate(req.getStartDate());
        experience.setEndDate(req.getEndDate());
        experience.setIsCurrent(req.getIsCurrent());
        experience.setDescription(req.getDescription());
        experience.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : 0);
        experienceMapper.insert(experience);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateExperience(Long resumeId, Long expId, ExperienceRequest req) {
        updateExperience(expId, req);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateExperience(Long expId, ExperienceRequest req) {
        Experience experience = experienceMapper.selectById(expId);
        if (experience == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "Experience not found");
        }
        checkResumeOwnership(experience.getResumeId());

        UpdateWrapper<Experience> wrapper = new UpdateWrapper<Experience>().eq("id", expId);
        if (req.getCompanyName() != null) wrapper.set("company_name", req.getCompanyName());
        if (req.getPositionName() != null) wrapper.set("position_name", req.getPositionName());
        if (req.getStartDate() != null) wrapper.set("start_date", req.getStartDate());
        if (req.getEndDate() != null) wrapper.set("end_date", req.getEndDate());
        if (req.getIsCurrent() != null) wrapper.set("is_current", req.getIsCurrent());
        if (req.getDescription() != null) wrapper.set("description", req.getDescription());
        if (req.getSortOrder() != null) wrapper.set("sort_order", req.getSortOrder());
        experienceMapper.update(null, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteExperience(Long resumeId, Long expId) {
        deleteExperience(expId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteExperience(Long expId) {
        Experience experience = experienceMapper.selectById(expId);
        if (experience == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "Experience not found");
        }
        checkResumeOwnership(experience.getResumeId());
        experienceMapper.deleteById(expId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addProject(Long resumeId, ProjectRequest req) {
        checkResumeOwnership(resumeId);
        Project project = new Project();
        project.setResumeId(resumeId);
        project.setProjectName(req.getProjectName());
        project.setRole(req.getRole());
        project.setStartDate(req.getStartDate());
        project.setEndDate(req.getEndDate());
        project.setDescription(req.getDescription());
        project.setTechStack(req.getTechStack());
        project.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : 0);
        projectMapper.insert(project);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProject(Long resumeId, Long projId, ProjectRequest req) {
        updateProject(projId, req);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProject(Long projId, ProjectRequest req) {
        Project project = projectMapper.selectById(projId);
        if (project == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "Project not found");
        }
        checkResumeOwnership(project.getResumeId());

        UpdateWrapper<Project> wrapper = new UpdateWrapper<Project>().eq("id", projId);
        if (req.getProjectName() != null) wrapper.set("project_name", req.getProjectName());
        if (req.getRole() != null) wrapper.set("role", req.getRole());
        if (req.getStartDate() != null) wrapper.set("start_date", req.getStartDate());
        if (req.getEndDate() != null) wrapper.set("end_date", req.getEndDate());
        if (req.getDescription() != null) wrapper.set("description", req.getDescription());
        if (req.getTechStack() != null) wrapper.set("tech_stack", req.getTechStack());
        if (req.getSortOrder() != null) wrapper.set("sort_order", req.getSortOrder());
        projectMapper.update(null, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProject(Long resumeId, Long projId) {
        deleteProject(projId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProject(Long projId) {
        Project project = projectMapper.selectById(projId);
        if (project == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "Project not found");
        }
        checkResumeOwnership(project.getResumeId());
        projectMapper.deleteById(projId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSkills(Long resumeId, List<String> skills) {
        Long userId = UserContextHolder.getUserId();
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "Resume not found");
        }
        if (!resume.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "No permission to access this resume");
        }

        // Delete existing skills
        skillMapper.delete(new LambdaQueryWrapper<Skill>().eq(Skill::getResumeId, resumeId));

        // Insert new skills
        if (skills != null) {
            for (String skillName : skills) {
                if (skillName != null && !skillName.trim().isEmpty()) {
                    Skill skill = new Skill();
                    skill.setResumeId(resumeId);
                    skill.setName(skillName.trim());
                    skillMapper.insert(skill);
                }
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public CompletenessVO getCompleteness(Long resumeId) {
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "Resume not found");
        }

        int score = 0;
        Map<String, Object> details = new HashMap<>();
        List<String> suggestions = new ArrayList<>();

        // Title check - 10 points
        if (resume.getTitle() != null && !resume.getTitle().isEmpty()) {
            score += 10;
            details.put("title", true);
        } else {
            details.put("title", false);
            suggestions.add("请填写简历标题");
        }

        // Self intro check - 20 points
        if (resume.getSelfIntro() != null && !resume.getSelfIntro().isEmpty()) {
            score += 20;
            details.put("selfIntro", true);
        } else {
            details.put("selfIntro", false);
            suggestions.add("请填写个人简介");
        }

        // Photo check - 5 points
        if (resume.getPhotoUrl() != null && !resume.getPhotoUrl().isEmpty()) {
            score += 5;
            details.put("photo", true);
        } else {
            details.put("photo", false);
            suggestions.add("请上传照片");
        }

        // Education check - 25 points
        long eduCount = educationMapper.selectCount(
                new LambdaQueryWrapper<Education>().eq(Education::getResumeId, resumeId));
        if (eduCount > 0) {
            score += 25;
            details.put("education", true);
        } else {
            details.put("education", false);
            suggestions.add("请添加教育经历");
        }

        // Experience check - 20 points
        long expCount = experienceMapper.selectCount(
                new LambdaQueryWrapper<Experience>().eq(Experience::getResumeId, resumeId));
        if (expCount > 0) {
            score += 20;
            details.put("experience", true);
        } else {
            details.put("experience", false);
            suggestions.add("请添加工作/实习经历");
        }

        // Project check - 15 points
        long projCount = projectMapper.selectCount(
                new LambdaQueryWrapper<Project>().eq(Project::getResumeId, resumeId));
        if (projCount > 0) {
            score += 15;
            details.put("project", true);
        } else {
            details.put("project", false);
            suggestions.add("请添加项目经历");
        }

        // Skills check - 5 points
        long skillCount = skillMapper.selectCount(
                new LambdaQueryWrapper<Skill>().eq(Skill::getResumeId, resumeId));
        if (skillCount > 0) {
            score += 5;
            details.put("skills", true);
        } else {
            details.put("skills", false);
            suggestions.add("请添加技能标签");
        }

        // Update resume completeness
        resume.setCompleteness(score);
        resumeMapper.updateById(resume);

        return CompletenessVO.builder()
                .score(score)
                .details(details)
                .suggestions(suggestions)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResumeDetailVO ocrParse(MultipartFile file) {
        Long userId = UserContextHolder.getUserId();
        Student student = studentMapper.selectOne(
                new LambdaQueryWrapper<Student>().eq(Student::getUserId, userId));

        Resume resume = new Resume();
        resume.setUserId(userId);
        resume.setStudentId(student != null ? student.getId() : null);
        resume.setTitle("OCR Parsed Resume");
        resume.setStatus(0);
        resume.setIsDefault(false);
        resume.setCompleteness(0);
        resumeMapper.insert(resume);

        return ResumeDetailVO.builder()
                .id(resume.getId())
                .title(resume.getTitle())
                .completeness(0)
                .isDefault(false)
                .educations(new ArrayList<>())
                .experiences(new ArrayList<>())
                .projects(new ArrayList<>())
                .skills(new ArrayList<>())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public String exportPdf(Long resumeId) {
        ResumeDetailVO detail = getResumeDetail(resumeId);
        StringBuilder html = new StringBuilder();
        html.append("<html><head><meta charset=\"utf-8\"><title>").append(detail.getTitle()).append("</title></head><body>");
        html.append("<h1>").append(detail.getTitle()).append("</h1>");
        if (detail.getStudentName() != null) {
            html.append("<h2>").append(detail.getStudentName()).append("</h2>");
        }
        if (detail.getSelfIntro() != null) {
            html.append("<h3>Personal Introduction</h3><p>").append(detail.getSelfIntro()).append("</p>");
        }
        if (detail.getEducations() != null && !detail.getEducations().isEmpty()) {
            html.append("<h3>Education</h3><ul>");
            for (EducationRequest edu : detail.getEducations()) {
                html.append("<li>").append(edu.getSchoolName())
                        .append(" - ").append(edu.getMajorName())
                        .append(" (").append(edu.getDegree()).append(")</li>");
            }
            html.append("</ul>");
        }
        if (detail.getExperiences() != null && !detail.getExperiences().isEmpty()) {
            html.append("<h3>Experience</h3><ul>");
            for (ExperienceRequest exp : detail.getExperiences()) {
                html.append("<li>").append(exp.getCompanyName())
                        .append(" - ").append(exp.getPositionName()).append("</li>");
            }
            html.append("</ul>");
        }
        if (detail.getProjects() != null && !detail.getProjects().isEmpty()) {
            html.append("<h3>Projects</h3><ul>");
            for (ProjectRequest proj : detail.getProjects()) {
                html.append("<li>").append(proj.getProjectName())
                        .append(" - ").append(proj.getRole()).append("</li>");
            }
            html.append("</ul>");
        }
        if (detail.getSkills() != null && !detail.getSkills().isEmpty()) {
            html.append("<h3>Skills</h3><p>").append(String.join(", ", detail.getSkills())).append("</p>");
        }
        html.append("</body></html>");

        return "PDF export not yet implemented - HTML preview:\n" + html;
    }

    /**
     * Get resume and verify ownership by current user.
     */
    private Resume getResumeAndCheckOwnership(Long resumeId) {
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "Resume not found");
        }
        Long userId = UserContextHolder.getUserId();
        if (!resume.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "No permission to access this resume");
        }
        return resume;
    }

    /**
     * Check resume ownership without returning the entity.
     */
    private void checkResumeOwnership(Long resumeId) {
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "Resume not found");
        }
        Long userId = UserContextHolder.getUserId();
        if (!resume.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "No permission to access this resume");
        }
    }
}
