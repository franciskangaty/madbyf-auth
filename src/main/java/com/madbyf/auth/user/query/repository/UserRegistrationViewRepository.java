package com.madbyf.auth.user.query.repository;

import com.madbyf.auth.user.query.model.UserRegistrationView;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRegistrationViewRepository extends JpaRepository<UserRegistrationView, java.util.UUID> {}
