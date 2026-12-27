package com.taimoor.library.service;

import com.taimoor.library.dto.MemberRequest;
import com.taimoor.library.model.Member;
import com.taimoor.library.repository.MemberRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MemberService {
    private final MemberRepository members;

    public MemberService(MemberRepository members) { this.members = members; }

    public Member create(MemberRequest request) {
        if (members.existsByEmail(request.email())) {
            throw new LibraryException("A member with email " + request.email() + " already exists.");
        }
        return members.save(new Member(request.name(), request.email(), request.phone()));
    }

    @Transactional(readOnly = true)
    public Member get(long id) {
        return members.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member " + id + " not found."));
    }

    @Transactional(readOnly = true)
    public Page<Member> list(Pageable pageable) {
        return members.findAll(pageable);
    }

    public Member update(long id, MemberRequest request) {
        Member member = get(id);
        if (!member.getEmail().equalsIgnoreCase(request.email()) && members.existsByEmail(request.email())) {
            throw new LibraryException("A member with email " + request.email() + " already exists.");
        }
        member.setName(request.name());
        member.setEmail(request.email());
        member.setPhone(request.phone());
        return members.save(member);
    }

    public Member setStatus(long id, Member.Status status) {
        Member member = get(id);
        member.setStatus(status);
        return members.save(member);
    }

    public void delete(long id) {
        members.delete(get(id));
    }
}
