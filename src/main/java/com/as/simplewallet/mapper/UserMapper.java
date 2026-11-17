package com.as.simplewallet.mapper;

import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.payload.response.ProfileResponseDTO;
import com.as.simplewallet.payload.response.UserResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponseDTO toResponse(UserEntity user);

    // the PIN itself is never sent, just seeing if its true or false
    @Mapping(target = "pinSet", expression = "java(user.getPinHash() != null)")
    @Mapping(target = "rewardPoints", ignore = true)
    ProfileResponseDTO toProfile(UserEntity user);
}