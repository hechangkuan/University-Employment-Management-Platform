package com.campus.recruitment.modules.analytics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.recruitment.modules.analytics.service.AnalyticsService;
import com.campus.recruitment.modules.application.entity.Application;
import com.campus.recruitment.modules.application.mapper.ApplicationMapper;
import com.campus.recruitment.modules.enterprise.entity.Enterprise;
import com.campus.recruitment.modules.enterprise.mapper.EnterpriseMapper;
import com.campus.recruitment.modules.position.entity.Position;
import com.campus.recruitment.modules.position.mapper.PositionMapper;
import com.campus.recruitment.modules.student.entity.Student;
import com.campus.recruitment.modules.student.mapper.StudentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class AnalyticsServiceImpl implements AnalyticsService {

    private final StudentMapper studentMapper;
    private final EnterpriseMapper enterpriseMapper;
    private final PositionMapper positionMapper;
    private final ApplicationMapper applicationMapper;

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getDashboardOverview() {
        long totalStudents = studentMapper.selectCount(null);

        LambdaQueryWrapper<Student> graduatedWrapper = new LambdaQueryWrapper<>();
        graduatedWrapper.eq(Student::getIsGraduated, true);
        long graduatedStudents = studentMapper.selectCount(graduatedWrapper);

        double employmentRate = 0.0;
        if (graduatedStudents > 0) {
            LambdaQueryWrapper<Student> employedWrapper = new LambdaQueryWrapper<>();
            employedWrapper.eq(Student::getIsGraduated, true)
                    .eq(Student::getEmploymentStatus, "employed");
            long employedStudents = studentMapper.selectCount(employedWrapper);
            employmentRate = (double) employedStudents / graduatedStudents * 100;
        }

        long activePositions = positionMapper.selectCount(
                new LambdaQueryWrapper<Position>().eq(Position::getStatus, 1));

        long registeredEnterprises = enterpriseMapper.selectCount(null);

        long totalApplications = applicationMapper.selectCount(null);

        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        long todayNewPositions = positionMapper.selectCount(
                new LambdaQueryWrapper<Position>().between(Position::getCreateTime, todayStart, todayEnd));

        // Average salary calculation
        List<Position> allPositions = positionMapper.selectList(null);
        double avgSalary = allPositions.stream()
                .filter(p -> p.getSalaryMin() != null && p.getSalaryMax() != null)
                .mapToDouble(p -> (p.getSalaryMin() + p.getSalaryMax()) / 2.0)
                .average()
                .orElse(0.0);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalStudents", totalStudents);
        result.put("graduatedStudents", graduatedStudents);
        result.put("employmentRate", Math.round(employmentRate * 100.0) / 100.0);
        result.put("averageSalary", Math.round(avgSalary * 100.0) / 100.0);
        result.put("activePositions", activePositions);
        result.put("registeredEnterprises", registeredEnterprises);
        result.put("totalApplications", totalApplications);
        result.put("todayNewPositions", todayNewPositions);
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getEmploymentRate(Long collegeId, Long majorId, String grade) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getIsGraduated, true);
        if (collegeId != null) wrapper.eq(Student::getCollegeId, collegeId);
        if (majorId != null) wrapper.eq(Student::getMajorId, majorId);
        if (grade != null) wrapper.eq(Student::getGrade, grade);

        long graduated = studentMapper.selectCount(wrapper);

        LambdaQueryWrapper<Student> employedWrapper = new LambdaQueryWrapper<>();
        employedWrapper.eq(Student::getIsGraduated, true)
                .eq(Student::getEmploymentStatus, "employed");
        if (collegeId != null) employedWrapper.eq(Student::getCollegeId, collegeId);
        if (majorId != null) employedWrapper.eq(Student::getMajorId, majorId);
        if (grade != null) employedWrapper.eq(Student::getGrade, grade);
        long employed = studentMapper.selectCount(employedWrapper);

        Map<String, Object> overall = new LinkedHashMap<>();
        overall.put("totalGraduated", graduated);
        overall.put("totalEmployed", employed);
        overall.put("employmentRate", graduated > 0 ? Math.round((double) employed / graduated * 10000.0) / 100.0 : 0.0);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("overall", overall);
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getDestinationDistribution(String year, String groupBy) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        if (year != null) wrapper.eq(Student::getGraduationYear, year);
        wrapper.eq(Student::getIsGraduated, true);
        List<Student> students = studentMapper.selectList(wrapper);

        Map<String, Long> distribution = students.stream()
                .filter(s -> s.getEmploymentStatus() != null)
                .collect(Collectors.groupingBy(Student::getEmploymentStatus, Collectors.counting()));

        long totalWithStatus = distribution.values().stream().mapToLong(Long::longValue).sum();

        List<Map<String, Object>> items = new ArrayList<>();
        for (Map.Entry<String, Long> entry : distribution.entrySet()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("status", entry.getKey());
            item.put("count", entry.getValue());
            item.put("percentage", totalWithStatus > 0
                    ? Math.round((double) entry.getValue() / totalWithStatus * 10000.0) / 100.0
                    : 0.0);
            items.add(item);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("year", year);
        result.put("distribution", items);
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getTrend(Integer startYear, Integer endYear) {
        if (startYear == null) startYear = LocalDate.now().getYear() - 5;
        if (endYear == null) endYear = LocalDate.now().getYear();

        List<Integer> years = new ArrayList<>();
        List<Double> employmentRates = new ArrayList<>();
        List<Double> avgSalaries = new ArrayList<>();

        for (int year = startYear; year <= endYear; year++) {
            years.add(year);

            LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Student::getGraduationYear, String.valueOf(year));
            long total = studentMapper.selectCount(wrapper);

            if (total > 0) {
                LambdaQueryWrapper<Student> employedWrapper = new LambdaQueryWrapper<>();
                employedWrapper.eq(Student::getGraduationYear, String.valueOf(year))
                        .eq(Student::getEmploymentStatus, "employed");
                long employed = studentMapper.selectCount(employedWrapper);
                employmentRates.add(Math.round((double) employed / total * 10000.0) / 100.0);
            } else {
                employmentRates.add(0.0);
            }

            // Salary data from positions posted in that year
            List<Position> positions = positionMapper.selectList(
                    new LambdaQueryWrapper<Position>()
                            .apply("YEAR(create_time) = {0}", year));
            double avgSalary = positions.stream()
                    .filter(p -> p.getSalaryMin() != null && p.getSalaryMax() != null)
                    .mapToDouble(p -> (p.getSalaryMin().doubleValue() + p.getSalaryMax().doubleValue()) / 2.0)
                    .average()
                    .orElse(0.0);
            avgSalaries.add(Math.round(avgSalary * 100.0) / 100.0);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("years", years);
        result.put("employmentRates", employmentRates);
        result.put("avgSalaries", avgSalaries);
        return result;
    }
}
