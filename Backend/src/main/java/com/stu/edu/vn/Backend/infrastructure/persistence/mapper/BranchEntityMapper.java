package com.stu.edu.vn.Backend.infrastructure.persistence.mapper;

import com.stu.edu.vn.Backend.domain.model.Branch;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.BranchEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BranchEntityMapper {

    BranchEntity domainToEntity(Branch domain);

    Branch entityToDomain(BranchEntity entity);

    List<Branch> listEntityToDomain(List<BranchEntity> entities);
}
