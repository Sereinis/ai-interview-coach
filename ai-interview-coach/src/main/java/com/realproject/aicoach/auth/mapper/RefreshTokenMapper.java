package com.realproject.aicoach.auth.mapper;

import com.realproject.aicoach.auth.entity.RefreshToken;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RefreshTokenMapper {

    RefreshToken insertAndReturn(RefreshToken token);

    RefreshToken findByHashForUpdate(String tokenHash);

    int revokeAndReplace(@Param("id") Long id,
                         @Param("replacementId") Long replacementId);

    int revokeByHash(String tokenHash);

    int revokeAllActiveByUserId(Long userId);
}
