package model.service;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.dao.mybatis.RoutineRepository;
import model.dto.ExerciseCandidateDTO;
import model.dto.RoutineDTO;
import model.dto.RoutineItemDTO;
import model.dto.RoutinePlanDTO;
import model.service.exception.RoutineNotFoundException;

/*
 * 루틴 관리 API를 사용하는 개발자들이 직접 접근하게 되는 클래스.
 * RoutineDAO 등을 이용하여 데이터베이스 연동 및 처리 작업이 가능하도록 하며,
 * 데이터베이스의 데이터들을 이용하여 비지니스 로직을 수행하는 역할을 한다.
 * 비지니스 로직이 복잡한 경우에는 비지니스 로직만을 전담하는 클래스를 별도로 둘 수 있다.
*/

public class RoutineManager {
    private static RoutineManager routineMan = new RoutineManager();
    private RoutineRepository routineRepo;
    
    public RoutineManager() {
    		try {
    			routineRepo = new RoutineRepository();
        } catch (Exception e) {
            e.printStackTrace();
        }   
    }
    
    public static RoutineManager getInstance() {
        return routineMan;
    }
    
    /* 생성 */
    // 루틴 + 루틴 아이템 생성
    public int createRoutine(RoutineDTO routine, List<Integer> exerciseList) throws SQLException {
        return routineRepo.createRoutine(routine, exerciseList);
    }
    // 루틴 배정 생성
    public int createPlan(int ptContractId, List<RoutinePlanDTO> planList) throws SQLException {
        return routineRepo.createRoutinePlan(ptContractId, planList);
    }
    
    /* 수정 */
    // 루틴 수정, 기존 아이템 삭제, 아이템 순서 변경, 새로운 아이템 생성
    public int updateRoutine(RoutineDTO updateRoutine, List<RoutineItemDTO> updateItemList, List<Integer> deleteItemIds) throws SQLException {
        return routineRepo.updateRoutine(updateRoutine, updateItemList, deleteItemIds);
    }
    // 루틴 배정 수정
    public int updateRoutinePlan(int ptContractId, List<RoutinePlanDTO> planList) throws SQLException {
        return routineRepo.updateRoutinePlan(ptContractId, planList);
    }
    
    // 삭제
    public int deleteRoutine(int routineId, String userId) throws SQLException {
        return routineRepo.deleteRoutine(routineId, userId);
    }
    
    public int deleteRoutineItem(int routineItemId) throws SQLException {
        return routineRepo.deleteRoutineItem(routineItemId);
    }
    public int deleteRoutinePlans(Map<String, Object> param) {
        return routineRepo.deleteRoutinePlans(param);
    }
    
    // select
    public RoutineDTO findRoutine(int routineId) throws SQLException, RoutineNotFoundException {
        RoutineDTO routine = routineRepo.findRoutineById(routineId);
        if (routine == null) {
            throw new RoutineNotFoundException("루틴을 찾을 수 없습니다. id=" + routineId);
        }
        return routine;
    }    
    
    // 역할에 따라 생성 혹은 배정 루틴 조회
    public List<RoutineDTO> findRoutineList(String userId, String role, String keyword) throws SQLException {
        List<RoutineDTO> routines = routineRepo.getAllRoutinesByRole(userId, role, keyword);

        for (RoutineDTO routine: routines) {
            routine.setItems(findRoutineItems(routine.getRoutineId()));
        }
        return routines;
    }
    
    // 루틴 아이템 조회
    public List<RoutineItemDTO> findRoutineItems(int routineId) throws SQLException {
        List<RoutineItemDTO>items = routineRepo.getAllRoutineItems(routineId);
        for (RoutineItemDTO item : items) {
            if (item.getbNames() != null)
                item.setBodyPartList(Arrays.asList(item.getbNames().split(",")));
        }
        return items;
    }
    // 루틴 계획 조회
    public List<RoutinePlanDTO> findRoutinePlans(int routineId, int personalTrainingId) throws SQLException {
        List<RoutinePlanDTO> plans = routineRepo.getAllRoutinePlans(routineId, personalTrainingId);
        for (RoutinePlanDTO plan : plans) {
            if (plan.getbNames() != null)
            	    plan.setBodyPartList(Arrays.asList(plan.getbNames().split(",")));
        }
        return plans;
    }
    
    public Map<Integer, RoutinePlanDTO> findRoutinePlanMap(int routineId, int ptContractId) throws SQLException {

        List<RoutinePlanDTO> planList = findRoutinePlans(routineId, ptContractId);
        Map<Integer, RoutinePlanDTO> plans = new HashMap<>();

        for (RoutinePlanDTO plan : planList) {
            plans.put(plan.getRoutineItemId(), plan);
        }

        return plans;
    }
    
    // 루틴에 배정된 멤버 조회
    public List<Map<String, Object>> findRoutineMembers(int routineId, String trainerId) throws SQLException  {
        return routineRepo.getRoutineMembers(routineId, trainerId);
    }
    public int findRoutineMemberContractId(int routineId, String memberId) {
        return routineRepo.getRoutineMemberContractId(routineId, memberId);
    }
    
    // 모든 운동 조회
    public List<ExerciseCandidateDTO>getAllExcerises() throws SQLException {
        List<ExerciseCandidateDTO> exerciseList = routineRepo.getAllExcerises();
        for (ExerciseCandidateDTO exercise : exerciseList) {
            if (exercise.getbNames() != null)
                exercise.setBodyPartList(Arrays.asList(exercise.getbNames().split(",")));
        }
        return exerciseList;
    }
}