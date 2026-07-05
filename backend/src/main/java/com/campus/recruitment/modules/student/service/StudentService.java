package com.campus.recruitment.modules.student.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.modules.position.entity.Position;
import com.campus.recruitment.modules.student.dto.EmploymentDestinationRequest;
import com.campus.recruitment.modules.student.dto.StudentDashboardVO;
import com.campus.recruitment.modules.student.dto.StudentProfileVO;
import com.campus.recruitment.modules.student.dto.InterviewRatingRequest;
import com.campus.recruitment.modules.student.dto.StudentProfileUpdateRequest;
import com.campus.recruitment.modules.student.dto.UpdateStudentRequest;
import com.campus.recruitment.modules.student.entity.Student;

import java.util.List;

public interface StudentService {

    StudentProfileVO getStudentProfile();

    void updateStudentProfile(UpdateStudentRequest req);

    StudentDashboardVO getStudentDashboard();

    Student getEmploymentStatus();

    void updateEmploymentDestination(EmploymentDestinationRequest req);

    void bookmarkPosition(Long positionId);

    void unbookmarkPosition(Long positionId);

    PageResult<Position> getBookmarkedPositions(Page<Position> page);

    Student getStudentByUserId(Long userId);

    // ===== Methods expected by StudentController =====

    Object getProfile();

    void updateProfile(StudentProfileUpdateRequest request);

    Object getDashboard();

    void registerEmploymentDestination(EmploymentDestinationRequest request);

    PageResult<?> getBookmarks(int page, int size);

    void addBookmark(Long positionId);

    void removeBookmark(Long positionId);

    PageResult<?> getApplications(int page, int size, Integer status);

    void withdrawApplication(Long applicationId);

    PageResult<?> getInterviews(int page, int size, Integer status);

    Object getInterviewCalendar(String startDate, String endDate);

    void confirmInterview(Long id);

    void rejectInterview(Long id, String reason);

    void rateInterview(Long id, InterviewRatingRequest request);

    PageResult<?> getOffers(int page, int size, Integer status);

    void acceptOffer(Long offerId);

    void rejectOffer(Long offerId, String reason);

    Object compareOffers(List<Long> offerIds);

    void registerJobFair(Long fairId);
}
