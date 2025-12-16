package com.ecommerce.applicationservice.repository;

import com.ecommerce.applicationservice.model.AppUserInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AppUserInfoRepository extends JpaRepository<AppUserInfo, Long> {
    Optional<AppUserInfo> findByUsername(String username);

    Optional<AppUserInfo> findByPortfolioUrl(String subdomain);

    @Modifying
    @Query("UPDATE AppUserInfo a SET a.resumeJson = :json WHERE a.username = :username")
    void updateResumeJson(@Param("username") String username, @Param("json") String json);
}


