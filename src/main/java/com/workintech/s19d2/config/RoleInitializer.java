package com.workintech.s19d2.config;

import com.workintech.s19d2.entity.Member;
import com.workintech.s19d2.entity.Role;
import com.workintech.s19d2.repository.MemberRepository;
import com.workintech.s19d2.repository.RoleRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class RoleInitializer implements ApplicationRunner {
    private final RoleRepository roleRepository;
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    public RoleInitializer(RoleRepository roleRepository, MemberRepository memberRepository,
                           PasswordEncoder passwordEncoder, Environment environment) {
        this.roleRepository = roleRepository;
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
        this.environment = environment;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Role userRole = roleRepository.findByAuthority("USER")
                .orElseGet(() -> roleRepository.save(newRole("USER")));
        Role adminRole = roleRepository.findByAuthority("ADMIN")
                .orElseGet(() -> roleRepository.save(newRole("ADMIN")));

        provision(environment.getProperty("app.seed.user.email"),
                environment.getProperty("app.seed.user.password"), userRole);
        provision(environment.getProperty("app.seed.admin.email"),
                environment.getProperty("app.seed.admin.password"), adminRole);
    }

    private Role newRole(String authority) {
        Role role = new Role();
        role.setAuthority(authority);
        return role;
    }

    private void provision(String email, String rawPassword, Role role) {
        if (email == null || email.isBlank() || rawPassword == null || rawPassword.isBlank()) return;
        if (memberRepository.findByEmail(email).isPresent()) return;
        Member member = new Member();
        member.setEmail(email);
        member.setPassword(passwordEncoder.encode(rawPassword));
        member.setRoles(List.of(role));
        memberRepository.save(member);
    }
}