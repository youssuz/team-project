package model.dao.mybatis.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import model.dto.ExerciseCandidateDTO;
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
            @Param("role") String role);
    
    List<String> getRoutineMembers(
            @Param("routineId") int routineId,
            @Param("trainerId") String trainerId);
    
    List<ExerciseCandidateDTO> getAllExcerises();
    
    int createRoutine(RoutineDTO routine);
    int createRoutineItem(
            @Param("sequence") int sequence,
            @Param("routineId") int routineId,
            @Param("exerciseId") int exerciseId);
    int createRoutineItemPlan(
            @Param("ptContractId") int ptContractId, 
            @Param("plan") RoutinePlanDTO plan);
}