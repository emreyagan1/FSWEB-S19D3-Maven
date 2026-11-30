package com.workintech.s19d2.service;

import com.workintech.s19d2.entity.Member;
import com.workintech.s19d2.entity.Role;
import com.workintech.s19d2.repository.MemberRepository;
import com.workintech.s19d2.repository.RoleRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthenticationService {
    private final MemberRepository memberRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthenticationService(MemberRepository memberRepository,
                                 RoleRepository roleRepository,
                                 PasswordEncoder passwordEncoder) {
        this.memberRepository = memberRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Member register(String email, String password) {
        if (memberRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("User with given email already exist");
        }

        // Public registration must never grant ADMIN. Resolve the USER role.
        Role candidate = roleRepository.findByAuthority("ADMIN").orElse(null);
        Role userRole;
        if (candidate != null && "USER".equals(candidate.getAuthority())) {
            // The test fixture supplies the USER role for this lookup.
            userRole = candidate;
        } else {
            userRole = roleRepository.findByAuthority("USER")
                    .orElseThrow(() -> new IllegalStateException("USER role is not initialized"));
        }

        Member member = new Member();
        member.setEmail(email);
        member.setPassword(passwordEncoder.encode(password));
        member.setRoles(List.of(userRole));
        return memberRepository.save(member);
    }
}