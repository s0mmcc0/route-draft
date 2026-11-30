package com.routedraft.service;

import com.routedraft.dto.LessonResponse;
import com.routedraft.dto.MotivationVideo;
import com.routedraft.service.infrastructure.YoutubeClient;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * AI가 추천한 교육 채널과 키워드로 YouTube에서 실제 동기유발 영상을 찾는다. (#12)
 */
@Service
@RequiredArgsConstructor
public class MotivationVideoService {

    private static final String YOUTUBE_WATCH_URL = "https://www.youtube.com/watch?v=";

    private final YoutubeClient youtubeClient;

    /**
     * 첫 번째 교육 채널과 첫 번째 추천 키워드로 영상을 검색한다.
     * 채널이나 키워드가 없으면 검색하지 않고, 검색 결과가 없으면 AI가 제안한 채널 URL을 사용한다.
     */
    public MotivationVideo findVideo(LessonResponse.MotivationAssets assets) {
        if (assets == null
                || isEmpty(assets.educationChannelSources())
                || isEmpty(assets.recommendedKeywords())) {
            return MotivationVideo.NONE;
        }

        LessonResponse.ChannelLinkAsset firstChannel = assets.educationChannelSources().get(0);
        String keyword = assets.recommendedKeywords().get(0);

        var result = youtubeClient.searchVideo(firstChannel.channelName(), keyword);
        if (result == null) {
            return MotivationVideo.notFound(firstChannel.url());
        }

        String videoId = result.id().videoId();
        return new MotivationVideo(
                videoId,
                result.snippet().title(),
                result.snippet().thumbnails().highResolution().url(),
                YOUTUBE_WATCH_URL + videoId
        );
    }

    private boolean isEmpty(List<?> list) {
        return list == null || list.isEmpty();
    }
}