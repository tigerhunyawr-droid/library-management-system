package com.taimoor.library.controller;

import com.taimoor.library.dto.MemberRequest;
import com.taimoor.library.dto.MemberResponse;
import com.taimoor.library.dto.PageResponse;
import com.taimoor.library.model.Member;
import com.taimoor.library.service.MemberService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/members")
public class MemberController {
    private final MemberService members;

    public MemberController(MemberService members) { this.members = members; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse create(@Valid @RequestBody MemberRequest request) {
        return MemberResponse.from(members.create(request));
    }

    @GetMapping("/{id}")
    public MemberResponse get(@PathVariable long id) {
        return MemberResponse.from(members.get(id));
    }

    @GetMapping
    public PageResponse<MemberResponse> list(@PageableDefault(size = 20) Pageable pageable) {
        return PageResponse.from(members.list(pageable).map(MemberResponse::from));
    }

    @PutMapping("/{id}")
    public MemberResponse update(@PathVariable long id, @Valid @RequestBody MemberRequest request) {
        return MemberResponse.from(members.update(id, request));
    }

    @PatchMapping("/{id}/status")
    public MemberResponse setStatus(@PathVariable long id, @RequestBody Map<String, String> body) {
        Member.Status status = Member.Status.valueOf(body.getOrDefault("status", "ACTIVE").toUpperCase());
        return MemberResponse.from(members.setStatus(id, status));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        members.delete(id);
    }
}
