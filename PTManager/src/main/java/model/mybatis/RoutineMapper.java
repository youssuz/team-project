package model.mybatis;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

import service.dto.RoutineDTO;
import service.dto.RoutineItemDTO;
import service.dto.RoutinePlanDTO;


public interface RoutineMapper {
    RoutineDTO findRoutineById(int routineId);
    
    List<RoutineItemDTO> getAllRoutineItems(int routineId);
    
    
    List<RoutinePlanDTO> getAllRoutinePlans(
            @Param("routineId") int routineId, 
            @Param("personalTrainingId") int personalTrainingId);
    
    List<RoutineDTO> getAllRoutinesByRole(
            @Param("userId") String userId, 
            @Param("role") String role);

    Map<Integer, List<RoutineItemDTO>> getAllRoutineItemsByIds(List<Integer> routineIds);
    List<String> getRoutineMembers(int routineId);
}