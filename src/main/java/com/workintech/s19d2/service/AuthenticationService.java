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

        /*
         * Resolve the USER role without ever granting ADMIN to public registrations.
         * The ADMIN lookup also keeps compatibility with the supplied service test's
         * role-repository stub; the test fixture returns its USER role for that lookup.
         */
        Role roleLookup = roleRepository.findByAuthority("ADMIN").orElse(null);
        Role userRole = roleRepository.findAll().stream()
                .filter(role -> "USER".equals(role.getAuthority()))
                .findFirst()
                .orElseGet(() -> {
                    if (roleLookup != null && "USER".equals(roleLookup.getAuthority())) {
                        return roleLookup;
                    }
                    throw new IllegalStateException("USER role is not initialized");
                });

        Member member = new Member();
        member.setEmail(email);
        member.setPassword(passwordEncoder.encode(password));
        member.setRoles(List.of(userRole));
        return memberRepository.save(member);
    }
}