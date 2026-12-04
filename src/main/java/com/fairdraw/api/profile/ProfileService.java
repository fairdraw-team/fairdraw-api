package com.fairdraw.api.profile;

import com.fairdraw.api.common.ApiException;
import com.fairdraw.api.common.Phones;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final OrganizerProps organizerProps;

    /** 출입증을 보고 내 프로필을 찾거나 만든다. 출입증에 번호가 있으면 저장한다. */
    @Transactional
    public Profile syncFromToken(Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        Profile profile = profileRepository.findById(userId)
                .orElseGet(() -> new Profile(userId));

        String tokenPhone = jwt.getClaimAsString("phone");
        if (tokenPhone != null && !tokenPhone.isBlank()) {
            String phone = Phones.normalize(tokenPhone);
            if (!phone.equals(profile.getPhone())) {
                profileRepository.findByPhone(phone)
                        .filter(other -> !other.getId().equals(userId))
                        .ifPresent(other -> {
                            throw new ApiException(HttpStatus.CONFLICT, "PHONE_TAKEN", "이미 가입된 번호입니다");
                        });
                profile.setPhone(phone);
            }
        }
        return profileRepository.save(profile);
    }

    @Transactional
    public Profile updateRealName(Jwt jwt, String realName) {
        Profile profile = syncFromToken(jwt);
        profile.setRealName(realName.trim());
        return profile;
    }

    /** 응모·팀 전에: 휴대폰 인증과 실명이 있어야 함 */
    @Transactional
    public Profile requireVerified(Jwt jwt) {
        Profile p = syncFromToken(jwt);
        if (p.getPhone() == null) {
            throw new ApiException(HttpStatus.FORBIDDEN, "PHONE_NOT_VERIFIED", "휴대폰 인증이 필요합니다");
        }
        if (p.getRealName() == null || p.getRealName().isBlank()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "PHONE_NOT_VERIFIED", "실명을 입력해 주세요");
        }
        return p;
    }

    // ===================== 주최자 등록 =====================

    public static boolean isOrganizer(Profile p) {
        return "organizer".equals(p.getRole()) || "admin".equals(p.getRole());
    }

    /** 주최자 키가 맞으면 내 역할을 organizer로 바꾼다. 이미 주최자면 그대로 돌려준다 */
    @Transactional
    public Profile registerOrganizer(Jwt jwt, String key) {
        Profile p = syncFromToken(jwt);
        if (isOrganizer(p)) {
            return p;
        }
        String expected = organizerProps.key();
        if (expected.isBlank()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "ORGANIZER_KEY_NOT_SET",
                    "서버에 주최자 키가 설정되지 않았습니다");
        }
        String given = key == null ? "" : key.trim();
        if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                                   given.getBytes(StandardCharsets.UTF_8))) {
            throw new ApiException(HttpStatus.FORBIDDEN, "INVALID_ORGANIZER_KEY", "주최자 키가 올바르지 않습니다");
        }
        p.setRole("organizer");
        return p;
    }

    /** 공연 만들기 전에: 주최자로 등록된 계정이어야 함 */
    @Transactional
    public Profile requireOrganizer(Jwt jwt) {
        Profile p = syncFromToken(jwt);
        if (!isOrganizer(p)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "NOT_ORGANIZER", "주최자 등록이 필요합니다");
        }
        return p;
    }
}