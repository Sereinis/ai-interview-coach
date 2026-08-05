package com.realproject.aicoach.auth.mapper;

import com.realproject.aicoach.auth.entity.UserAccount;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserAccountMapper {

    UserAccount insertAndReturn(UserAccount user);

    UserAccount findById(Long id);

    UserAccount findByUsername(String username);

    UserAccount findByEmail(String email);
}
