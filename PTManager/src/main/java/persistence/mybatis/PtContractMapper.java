package persistence.mybatis;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import service.dto.PtContractDTO;


public interface PtContractMapper {
    PtContractDTO findPtContractById(int ptContractId);

    List<PtContractDTO> getAllContractsByRole(
            @Param("userId") String userId,
            @Param("role") String role);
    int countPtRelation (
            @Param("trainerId") String trainerId, 
            @Param("memberId") String memberId);
}
