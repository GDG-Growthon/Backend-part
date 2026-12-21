package com.gdg.textalk.domain.user.repository;

import com.gdg.textalk.domain.user.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
