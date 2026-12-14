package model.service;

import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import model.dao.mybatis.PtContractRepository;
import model.dto.PtContractDTO;
import model.dto.TrainerDTO;
import model.service.exception.PtContractNotFoundException;


public class PtContractManager {
    private static PtContractManager contractMan = new PtContractManager();
    private PtContractRepository contractRepo;
    
    public PtContractManager() {
            try {
                contractRepo = new PtContractRepository();
        } catch (Exception e) {
            e.printStackTrace();
        }   
    }
    
    public static PtContractManager getInstance() {
        return contractMan;
    }
    // 생성
    public int create(PtContractDTO contract) throws SQLException {
        return contractRepo.create(contract);
    }
    
    // 수정
    public int update(PtContractDTO contract) throws SQLException {
        return contractRepo.update(contract);
    }
    
    // 삭제; plan 삭제
    public int delete(int ptContractId) throws SQLException {
        return contractRepo.delete(ptContractId);
    }
    
    // 계약 하나
    public PtContractDTO findPtContractByKey(Map<String, Object> param) throws SQLException, PtContractNotFoundException {
        PtContractDTO contract = contractRepo.getPtContractByKey(param);
        if (contract == null)
            throw new PtContractNotFoundException("해당 PT 계약이 없습니다.");
        return contract;
    }

    // 모든 계약
    public List<PtContractDTO> findContractList(String trainer, String memberId) throws SQLException, PtContractNotFoundException {
        List<PtContractDTO> contractList = contractRepo.getAllContracts(trainer, memberId);
        if (contractList == null)
            throw new PtContractNotFoundException("등록된 PT 계약이 없습니다.");
        return contractList;
    }
    
    public int countPtRelation(String trainerId, String memberId) throws SQLException {
        return contractRepo.countPtRelation(trainerId, memberId);
    }
    
    public String getMemberNameByptContractId(int ptContractId) throws SQLException {
        return contractRepo.getMemberNameByptContractId(ptContractId);
    }
    public TrainerDTO findTrainer(String trainerId) {
		return contractRepo.getTrainerById(trainerId);
	}
    
    public LocalDateTime findNextClassDate(String dayOfTheWeek, LocalDateTime time) {
        DayOfWeek targetDay = getParseDayofWeek(dayOfTheWeek);
        LocalTime targetTime = time.toLocalTime();
        
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        
        // 현재 요일 -> 목표 요일 (1=월)
        int plusDays = (targetDay.getValue() - today.getDayOfWeek().getValue() + 7) % 7;
        LocalDate targetDate = today.plusDays(plusDays);
        LocalDateTime nextClassDateTime = LocalDateTime.of(targetDate, targetTime);
 
        if (now.isAfter(nextClassDateTime)) {
            nextClassDateTime = nextClassDateTime.plusWeeks(1);
        }
        return nextClassDateTime;
    }

    private DayOfWeek getParseDayofWeek(String dayOfTheWeek) {
        return switch (dayOfTheWeek) {
        case "MON" -> DayOfWeek.MONDAY;
        case "TUE" -> DayOfWeek.TUESDAY;
        case "WED" -> DayOfWeek.WEDNESDAY;
        case "THU" -> DayOfWeek.THURSDAY;
        case "FRI" -> DayOfWeek.FRIDAY;
        case "SAT" -> DayOfWeek.SATURDAY;
        case "SUN" -> DayOfWeek.SUNDAY;
        default -> DayOfWeek.valueOf(dayOfTheWeek);
        };
    }
}
