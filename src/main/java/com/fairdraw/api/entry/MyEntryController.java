package com.fairdraw.api.entry;

import com.fairdraw.api.entry.EntryDtos.MyEntryRow;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 마이페이지용: 공연 하나가 아니라 "내가 응모한 것 전부"를 준다 */
@RestController
@RequestMapping("/api/entries")
@RequiredArgsConstructor
public class MyEntryController {

    private final EntryService entryService;

    @GetMapping("/me")
    public List<MyEntryRow> mine(@AuthenticationPrincipal Jwt jwt) {
        return entryService.listMine(jwt);
    }
}