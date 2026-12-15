package model.dao.mybatis.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

import model.dto.PtContractDTO;
import model.dto.TrainerDTO;

public interface PtContractMapper {
    PtContractDTO getPtContractByKey(Map<String, Object> param);

    List<PtContractDTO> getAllContracts(
            @Param("trainerId") String trainerId, 
            @Param("memberId") String memberId);
    
    List<PtContractDTO> getAllActiveContracts(
    		@Param("trainerId") String trainerId,
    		@Param("memberId") String memberId);
    
    int countPtRelation (
            @Param("trainerId") String trainerId, 
            @Param("memberId") String memberId);
    
    public String getMemberNameByptContractId(int ptContractId);
    
	public TrainerDTO selectTrainerById(String trainerId);
    
    int createContract(PtContractDTO contract);
    int updateContract(PtContractDTO contract);
    int deleteContract(int ptContractId);
}