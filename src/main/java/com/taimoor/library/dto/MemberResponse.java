package com.taimoor.library.dto;

import com.taimoor.library.model.Member;

public record MemberResponse(Long id, String name, String email, String phone, String status) {
    public static MemberResponse from(Member member) {
        return new MemberResponse(member.getId(), member.getName(), member.getEmail(),
                member.getPhone(), member.getStatus().name());
    }
}
