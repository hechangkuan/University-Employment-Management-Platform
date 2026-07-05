package com.campus.recruitment.modules.student.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.common.enums.ResultCode;
import com.campus.recruitment.common.exception.BusinessException;
import com.campus.recruitment.modules.application.entity.Application;
import com.campus.recruitment.modules.application.mapper.ApplicationMapper;
import com.campus.recruitment.modules.position.entity.Position;
import com.campus.recruitment.modules.position.mapper.PositionMapper;
import com.campus.recruitment.modules.student.dto.EmploymentDestinationRequest;
import com.campus.recruitment.modules.student.dto.InterviewRatingRequest;
import com.campus.recruitment.modules.student.dto.StudentDashboardVO;
import com.campus.recruitment.modules.student.dto.StudentProfileUpdateRequest;
import com.campus.recruitment.modules.student.dto.StudentProfileVO;
import com.campus.recruitment.modules.student.dto.UpdateStudentRequest;
import com.campus.recruitment.modules.student.entity.College;
import com.campus.recruitment.modules.student.entity.Major;
import com.campus.recruitment.modules.student.entity.PositionBookmark;
import com.campus.recruitment.modules.student.entity.Student;
import com.campus.recruitment.modules.student.mapper.CollegeMapper;
import com.campus.recruitment.modules.student.mapper.MajorMapper;
import com.campus.recruitment.modules.student.mapper.PositionBookmarkMapper;
import com.campus.recruitment.modules.student.mapper.StudentMapper;
import com.campus.recruitment.modules.student.service.StudentService;
import com.campus.recruitment.security.auth.UserContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(rollbackFor = Exception.class)
public class StudentServiceImpl implements StudentService {

    private final StudentMapper studentMapper;
    private final CollegeMapper collegeMapper;
    private final MajorMapper majorMapper;
    private final PositionBookmarkMapper positionBookmarkMapper;
    private final PositionMapper positionMapper;
    private final ApplicationMapper applicationMapper;

    @Override
    @Transactional(readOnly = true)
    public StudentProfileVO getStudentProfile() {
        Long userId = UserContextHolder.getUserId();
        Student student = findStudentByUserId(userId);

        String collegeName = null;
        if (student.getCollegeId() != null) {
            College college = collegeMapper.selectById(student.getCollegeId());
            if (college != null) {
                collegeName = college.getName();
            }
        }

        String majorName = null;
        if (student.getMajorId() != null) {
            Major major = majorMapper.selectById(student.getMajorId());
            if (major != null) {
                majorName = major.getName();
            }
        }

        return StudentProfileVO.builder()
                .studentId(student.getId())
                .userId(student.getUserId())
                .studentNo(student.getStudentNo())
                .collegeName(collegeName)
                .majorName(majorName)
                .className(student.getClassName())
                .grade(student.getGrade())
                .degree(student.getDegree())
                .gender(student.getGender())
                .birthday(student.getBirthday())
                .enrollmentYear(student.getEnrollmentYear())
                .graduationYear(student.getGraduationYear())
                .employmentStatus(student.getEmploymentStatus())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public void updateStudentProfile(UpdateStudentRequest req) {
        Long userId = UserContextHolder.getUserId();
        Student student = findStudentByUserId(userId);

        UpdateWrapper<Student> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", student.getId());

        if (req.getGender() != null) {
            wrapper.set("gender", req.getGender());
        }
        if (req.getBirthday() != null) {
            wrapper.set("birthday", req.getBirthday());
        }
        if (req.getClassName() != null) {
            wrapper.set("class_name", req.getClassName());
        }
        if (req.getEmploymentStatus() != null) {
            wrapper.set("employment_status", req.getEmploymentStatus());
        }

        studentMapper.update(null, wrapper);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDashboardVO getStudentDashboard() {
        Long userId = UserContextHolder.getUserId();
        Student student = findStudentByUserId(userId);
        Long studentId = student.getId();

        // Query total applications
        LambdaQueryWrapper<Application> totalWrapper = new LambdaQueryWrapper<>();
        totalWrapper.eq(Application::getStudentId, studentId);
        Long totalApplications = applicationMapper.selectCount(totalWrapper);

        // Query viewed count (status >= 1)
        LambdaQueryWrapper<Application> viewedWrapper = new LambdaQueryWrapper<>();
        viewedWrapper.eq(Application::getStudentId, studentId)
                .ge(Application::getStatus, 1);
        Long viewedCount = applicationMapper.selectCount(viewedWrapper);

        // Query interview count (status >= 3)
        LambdaQueryWrapper<Application> interviewWrapper = new LambdaQueryWrapper<>();
        interviewWrapper.eq(Application::getStudentId, studentId)
                .ge(Application::getStatus, 3);
        Long interviewCount = applicationMapper.selectCount(interviewWrapper);

        // Query offer count (status >= 4)
        LambdaQueryWrapper<Application> offerWrapper = new LambdaQueryWrapper<>();
        offerWrapper.eq(Application::getStudentId, studentId)
                .ge(Application::getStatus, 4);
        Long offerCount = applicationMapper.selectCount(offerWrapper);

        // Query recent 5 applications ordered by createTime desc
        LambdaQueryWrapper<Application> recentWrapper = new LambdaQueryWrapper<>();
        recentWrapper.eq(Application::getStudentId, studentId)
                .orderByDesc(Application::getCreateTime)
                .last("LIMIT 5");
        List<Application> recentApps = applicationMapper.selectList(recentWrapper);

        List<Map<String, Object>> recentApplications = new ArrayList<>();
        for (Application app : recentApps) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", app.getId());
            map.put("positionId", app.getPositionId());
            map.put("status", app.getStatus());
            map.put("createTime", app.getCreateTime());
            recentApplications.add(map);
        }

        return StudentDashboardVO.builder()
                .totalApplications(totalApplications)
                .viewedCount(viewedCount)
                .interviewCount(interviewCount)
                .offerCount(offerCount)
                .recentApplications(recentApplications)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Student getEmploymentStatus() {
        Long userId = UserContextHolder.getUserId();
        return findStudentByUserId(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateEmploymentDestination(EmploymentDestinationRequest req) {
        Long userId = UserContextHolder.getUserId();
        Student student = findStudentByUserId(userId);

        // Build employment destination string combining all fields
        StringBuilder destination = new StringBuilder();
        destination.append(req.getDestinationType() != null ? req.getDestinationType() : "");
        destination.append("|").append(req.getCompanyName() != null ? req.getCompanyName() : "");
        destination.append("|").append(req.getPositionName() != null ? req.getPositionName() : "");
        destination.append("|").append(req.getSalary() != null ? req.getSalary() : "");
        destination.append("|").append(req.getWorkProvince() != null ? req.getWorkProvince() : "");
        destination.append("|").append(req.getWorkCity() != null ? req.getWorkCity() : "");
        destination.append("|").append(req.getFurtherSchool() != null ? req.getFurtherSchool() : "");

        UpdateWrapper<Student> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", student.getId())
                .set("employment_status", destination.toString());

        studentMapper.update(null, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bookmarkPosition(Long positionId) {
        Long userId = UserContextHolder.getUserId();
        Student student = findStudentByUserId(userId);

        // Check if already bookmarked
        LambdaQueryWrapper<PositionBookmark> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(PositionBookmark::getStudentId, student.getId())
                .eq(PositionBookmark::getPositionId, positionId);
        Long count = positionBookmarkMapper.selectCount(checkWrapper);
        if (count > 0) {
            throw new BusinessException(409, "already bookmarked");
        }

        PositionBookmark bookmark = new PositionBookmark();
        bookmark.setStudentId(student.getId());
        bookmark.setPositionId(positionId);
        positionBookmarkMapper.insert(bookmark);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unbookmarkPosition(Long positionId) {
        Long userId = UserContextHolder.getUserId();
        Student student = findStudentByUserId(userId);

        LambdaQueryWrapper<PositionBookmark> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PositionBookmark::getStudentId, student.getId())
                .eq(PositionBookmark::getPositionId, positionId);
        positionBookmarkMapper.delete(wrapper);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<Position> getBookmarkedPositions(Page<Position> page) {
        Long userId = UserContextHolder.getUserId();
        Student student = findStudentByUserId(userId);

        // Query all bookmarks by studentId
        LambdaQueryWrapper<PositionBookmark> bookmarkWrapper = new LambdaQueryWrapper<>();
        bookmarkWrapper.eq(PositionBookmark::getStudentId, student.getId());
        List<PositionBookmark> bookmarks = positionBookmarkMapper.selectList(bookmarkWrapper);

        if (bookmarks.isEmpty()) {
            return PageResult.of(new ArrayList<>(), 0, page.getCurrent(), page.getSize());
        }

        // Extract positionIds
        List<Long> positionIds = bookmarks.stream()
                .map(PositionBookmark::getPositionId)
                .collect(Collectors.toList());

        // Query positions by ids
        List<Position> positions = positionMapper.selectBatchIds(positionIds);

        long total = positions.size();
        return PageResult.of(positions, total, page.getCurrent(), page.getSize());
    }

    @Override
    @Transactional(readOnly = true)
    public Student getStudentByUserId(Long userId) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getUserId, userId);
        return studentMapper.selectOne(wrapper);
    }

    // ===== Implementation of methods expected by StudentController =====

    @Override
    @Transactional(readOnly = true)
    public Object getProfile() {
        return getStudentProfile();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(StudentProfileUpdateRequest request) {
        UpdateStudentRequest req = new UpdateStudentRequest();
        req.setGender(request.getGender());
        req.setBirthday(request.getBirthday());
        req.setClassName(request.getClassName());
        req.setEmploymentStatus(request.getEmploymentStatus());
        updateStudentProfile(req);
    }

    @Override
    @Transactional(readOnly = true)
    public Object getDashboard() {
        return getStudentDashboard();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void registerEmploymentDestination(EmploymentDestinationRequest request) {
        updateEmploymentDestination(request);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<?> getBookmarks(int page, int size) {
        Page<Position> pageObj = new Page<>(page, size);
        return getBookmarkedPositions(pageObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addBookmark(Long positionId) {
        bookmarkPosition(positionId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeBookmark(Long positionId) {
        unbookmarkPosition(positionId);
    }

    @Override
    public PageResult<?> getApplications(int page, int size, Integer status) {
        return PageResult.of(new ArrayList<>(), 0L, page, size);
    }

    @Override
    public void withdrawApplication(Long applicationId) {
        log.warn("Stub: withdrawApplication {}", applicationId);
    }

    @Override
    public PageResult<?> getInterviews(int page, int size, Integer status) {
        return PageResult.of(new ArrayList<>(), 0L, page, size);
    }

    @Override
    public Object getInterviewCalendar(String startDate, String endDate) {
        return new ArrayList<>();
    }

    @Override
    public void confirmInterview(Long id) {
        log.warn("Stub: confirmInterview {}", id);
    }

    @Override
    public void rejectInterview(Long id, String reason) {
        log.warn("Stub: rejectInterview {}", id);
    }

    @Override
    public void rateInterview(Long id, InterviewRatingRequest request) {
        log.warn("Stub: rateInterview {}", id);
    }

    @Override
    public PageResult<?> getOffers(int page, int size, Integer status) {
        return PageResult.of(new ArrayList<>(), 0L, page, size);
    }

    @Override
    public void acceptOffer(Long offerId) {
        log.warn("Stub: acceptOffer {}", offerId);
    }

    @Override
    public void rejectOffer(Long offerId, String reason) {
        log.warn("Stub: rejectOffer {}", offerId);
    }

    @Override
    public Object compareOffers(List<Long> offerIds) {
        return new ArrayList<>();
    }

    @Override
    public void registerJobFair(Long fairId) {
        log.warn("Stub: registerJobFair {}", fairId);
    }

    /**
     * Find student by user ID, throw BusinessException if not found
     */
    private Student findStudentByUserId(Long userId) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getUserId, userId);
        Student student = studentMapper.selectOne(wrapper);
        if (student == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND.getCode(), "student not found");
        }
        return student;
    }
}
