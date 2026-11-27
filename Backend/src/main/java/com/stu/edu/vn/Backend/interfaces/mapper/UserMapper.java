package com.stu.edu.vn.Backend.interfaces.mapper;

import com.stu.edu.vn.Backend.domain.model.User;
import com.stu.edu.vn.Backend.interfaces.dto.auth.RegisterResquest;
import com.stu.edu.vn.Backend.interfaces.dto.user.UserCreateRequest;
import com.stu.edu.vn.Backend.interfaces.dto.user.UserDetailResponse;
import com.stu.edu.vn.Backend.interfaces.dto.user.UserResponse;
import com.stu.edu.vn.Backend.interfaces.dto.user.UserUpdateRequest;
import org.mapstruct.Mapper;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = {BranchMapper.class, CustomerRankMapper.class})
public interface UserMapper {

    User requestToDomain(UserCreateRequest request);

    User requestToDomain(RegisterResquest request);

    UserResponse domainToResponse(User user);

    UserDetailResponse domainToDetailResponse(User user);

    void updateDomainFromRequest(UserUpdateRequest request, @MappingTarget User user);

    PageResult<UserResponse> listDomainToResponse(PageResult<User> page);

    PageResult<UserDetailResponse> listDomainToDetailResponse(PageResult<User> page);
}
