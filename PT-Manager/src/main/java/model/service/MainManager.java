package model.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import model.dao.mybatis.MainRepository;
import model.dao.mybatis.PtContractRepository;
import model.dto.PtContractDTO;
import model.service.exception.PtContractNotFoundException;

public class MainManager {
	private static MainManager mainMan = new MainManager();
	private MainRepository mainRepo;
	private PtContractRepository contractRepo;
	
	private MainManager() {
		try {
			mainRepo = new MainRepository();
			contractRepo = new PtContractRepository();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public static MainManager getInstance() {
		return mainMan;
	}
	
	public int getPtMemberCount(String trainerId) {
		return mainRepo.getPtMemberCount(trainerId);
	}
	
	// 모든 active 계약
    public List<PtContractDTO> findActiveContractList(String trainer, String memberId) throws SQLException, PtContractNotFoundException {
    	List<PtContractDTO> activeContractList = contractRepo.getAllActiveContracts(trainer, memberId);
    	if (activeContractList == null) {
    		throw new PtContractNotFoundException("현재 진행 중인 PT 계약이 없습니다.");
    	}
    	return activeContractList;
    }
    
    public int getCountWithoutAnyRoutine(String trainerId) {
    	return mainRepo.getCountWithoutAnyRoutine(trainerId);
    }
    
    public int countExpiringSoonMembers(List<PtContractDTO> activeContractList) {
    	if (activeContractList == null || activeContractList.isEmpty()) {
    		return 0;
    	}
    	
    	LocalDate today = LocalDate.now();
    	LocalDate sevenDaysLater = today.plusDays(7);
    	int expiringSoonCount = 0;
    	
    	for (PtContractDTO contract : activeContractList) {
    		LocalDate endDate = contract.getEndDate();
    		
    		if (endDate != null && !endDate.isBefore(today) && !endDate.isAfter(sevenDaysLater)) {
    			expiringSoonCount++;
    		}
    	}
    	
    	return expiringSoonCount;
    }
    
    
}
