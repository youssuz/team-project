package model.dao.mybatis.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

import model.dto.ExerciseDTO;
import model.dto.RoutineDTO;
import model.dto.RoutineItemDTO;
import model.dto.RoutinePlanDTO;

public interface RoutineMapper {
    RoutineDTO findRoutineById(int routineId);
    
    List<RoutineItemDTO> getAllRoutineItems(int routineId);
    
    List<RoutinePlanDTO> getAllRoutinePlans(
            @Param("routineId") int routineId, 
            @Param("personalTrainingId") int personalTrainingId);
    
    List<RoutineDTO> getAllRoutinesByRole(
            @Param("userId") String userId, 
            @Param("role") String role,
            @Param("keyword") String keyword);
    
    List<Map<String, Object>> getRoutineMembers(
            @Param("routineId") int routineId,
            @Param("trainerId") String trainerId);
    int getRoutineMemberContractId(
            @Param("routineId") int routineId,
            @Param("memberId") String memberId);
    
    int getCountWithoutAnyRoutine(
    		@Param("trainerId") String trainerId);
    
    List<ExerciseDTO> getAllExcerises();
    
    int countItemReferences(int routineItemId);
    
    // 생성
    int createRoutine(RoutineDTO routine);
    int createRoutineItem(
            @Param("sequence") int sequence,
            @Param("routineId") int routineId,
            @Param("exerciseId") int exerciseId);
    int createRoutineItemPlan(
            @Param("ptContractId") int ptContractId, 
            @Param("plan") RoutinePlanDTO plan);
    // 수정
    int updateRoutine(RoutineDTO routine);
    int updateRoutineItemSequence(
            @Param("sequence") int sequence,
            @Param("routineItemId") int routineItemId);
    int updateRoutinePlan(
            @Param("ptContractId") int ptContractId,
            @Param("plan") RoutinePlanDTO plan);
    
    // 삭제
    int deleteRoutine(
            @Param("routineId") int routineId,
            @Param("creatorId") String creatorId);
    /*routineItemId or routineId*/
    int deleteRoutineItem(Map<String, Object> param); 
    int deleteRoutinePlanByItemId(int routineItemId); 
    /*routineId or routineId & ptContractId or ptContractId*/
    int deleteRoutineItemPlans(Map<String, Object> param);
}