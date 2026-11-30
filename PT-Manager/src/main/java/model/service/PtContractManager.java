package model.service;

import java.sql.SQLException;
import java.util.List;

import model.dao.mybatis.PtContractRepository;
import model.dto.PtContractDTO;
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
    
    public PtContractDTO findPtContractById(int ptContractId) throws SQLException, PtContractNotFoundException {
        return contractRepo.findPtContractById(ptContractId);
    }

    public List<PtContractDTO> findContracts(String userId) throws SQLException {
        return contractRepo.getAllContracts(userId);
    }
    
    public int countPtRelation(String trainerId, String memberId) throws SQLException {
        return contractRepo.countPtRelation(trainerId, memberId);
    }
}
