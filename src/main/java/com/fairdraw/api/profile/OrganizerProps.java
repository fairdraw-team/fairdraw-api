package com.fairdraw.api.profile;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** 주최자 등록 관련 설정 값 */
@Component
public class OrganizerProps {

    private final String key;

    public OrganizerProps(@Value("${app.organizer-key:}") String key) {
        this.key = key == null ? "" : key.trim();
    }

    /** 주최자 등록에 쓰는 공용 키 (환경 변수 ORGANIZER_KEY). 비어 있으면 등록을 받지 않음 */
    public String key() {
        return key;
    }
}
