package com.hcltraining.member;

import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

// Keep each lookup and subsequent change in the same transaction.
@Service
@Transactional
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> getAllMembers(int page, int size) {
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use page >= 0 and size 1 to 100");
        }
        // A stable order prevents arbitrary changes in page boundaries.
        PageRequest request = PageRequest.of(page, size, Sort.by("id"));
        return memberRepository.findAll(request)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MemberResponse getMemberById(Long id) {
        return toResponse(findMember(id));
    }

    public MemberResponse createMember(MemberRequest request) {
        Member member = new Member(request.getName(), request.getEmail());
        return toResponse(memberRepository.save(member));
    }

    public MemberResponse updateMember(Long id, MemberRequest request) {
        Member member = findMember(id);
        member.setName(request.getName());
        member.setEmail(request.getEmail());
        return toResponse(memberRepository.save(member));
    }

    public void deleteMember(Long id) {
        Member member = findMember(id);
        memberRepository.delete(member);
    }

    private Member findMember(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Member not found with id " + id));
    }

    private MemberResponse toResponse(Member member) {
        return new MemberResponse(member.getId(), member.getName(), member.getEmail());
    }
}
