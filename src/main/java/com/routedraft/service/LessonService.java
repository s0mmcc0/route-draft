package com.routedraft.service;

import com.routedraft.dto.LessonCreateRequest;
import com.routedraft.dto.LessonResponse;
import com.routedraft.dto.MotivationVideo;
import com.routedraft.entity.Lesson;
import com.routedraft.mapper.LessonMapper;
import com.routedraft.repository.LessonRepository;
import com.routedraft.util.PdfGenerator;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class LessonService {
    private final LessonRepository lessonRepository;
    private final MotivationVideoService motivationVideoService;
    private final PdfGenerator pdfGenerator;

    /**
     * 수업 지도안 데이터 생성
     */
    @Transactional
    public LessonResponse saveLesson(LessonCreateRequest request, LessonResponse response) {
        // 1. 교사 입력값과 AI 응답을 엔티티로 변환
        Lesson lesson = LessonMapper.toEntity(request, response);

        // 2. 동기유발 영상 검색 후 엔티티에 반영
        MotivationVideo video = motivationVideoService.findVideo(response.motivationAssets());
        LessonMapper.applyVideo(lesson, video);

        // 3. 저장
        lessonRepository.save(lesson);

        // 4. 실제 영상 정보가 반영된 응답 반환
        return LessonMapper.toResponse(response, video);
    }

    /**
     * 수업 지도안 전체 목록 조회
     */
    @Transactional(readOnly = true)
    public List<Lesson> getAllLessons() {
        return lessonRepository.findAll();
    }

    /**
     * 수업 지도안 개별(상세) 단건 조회
     */
    @Transactional(readOnly = true)
    public Lesson getLessonById(Long id) {
        return lessonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("해당 ID의 수업 지도안을 찾을 수 없습니다. ID: " + id));
    }

    /**
     * 수업 지도안 표준 PDF 생성
     */
    public byte[] generateLessonPdf(Long id) {
        // 1. 엔티티 데이터 조회 책임만 수행
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 수업 지도안이 존재하지 않습니다. ID: " + id));

        // 2. PDF 생성 전담 레이어로 데이터 위임
        return pdfGenerator.generateLessonPlan(lesson);
    }
}