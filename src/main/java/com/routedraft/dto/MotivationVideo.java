package com.routedraft.dto;

/**
 * 동기유발 영상 매핑 결과.
 * - 검색하지 않은 경우: 모든 값이 null (NONE)
 * - 검색했지만 결과가 없는 경우: url에 AI가 제안한 채널 URL만 존재
 * - 검색에 성공한 경우: 실제 YouTube 영상 정보가 모두 존재
 */
public record MotivationVideo(
        String videoId,
        String title,
        String thumbnailUrl,
        String url
) {
    public static final MotivationVideo NONE = new MotivationVideo(null, null, null, null);

    public static MotivationVideo notFound(String fallbackUrl) {
        return new MotivationVideo(null, null, null, fallbackUrl);
    }
}