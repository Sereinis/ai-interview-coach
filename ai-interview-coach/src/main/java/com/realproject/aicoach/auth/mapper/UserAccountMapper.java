package com.realproject.aicoach.auth.mapper;

import com.realproject.aicoach.auth.entity.UserAccount;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserAccountMapper {

    UserAccount insertAndReturn(UserAccount user);

    UserAccount findById(Long id);

    UserAccount findByUsername(String username);

    UserAccount findByEmail(String email);

    int updateEmail(@Param("userId") Long userId,
                    @Param("email") String email);

    int updatePasswordHash(@Param("userId") Long userId,
                           @Param("passwordHash") String passwordHash);
}
