package com.workintech.s19d2.dao;

import com.workintech.s19d2.entity.Member;
import java.util.Optional;

public interface MemberRepository {
    Optional<Member> findByEmail(String email);
}