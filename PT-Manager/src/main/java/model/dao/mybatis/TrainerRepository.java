package model.dao.mybatis;

import java.io.IOException;
import java.io.InputStream;

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import model.dao.mybatis.mapper.TrainerMapper;
import model.dto.TrainerDTO;

public class TrainerRepository {
	private SqlSessionFactory sqlSessionFactory;
	
	public TrainerRepository() {
		String resource = "mybatis/mybatis-config.xml";
		InputStream inputStream;
		try {
			inputStream = Resources.getResourceAsStream(resource);
		} catch (IOException e) {
			throw new IllegalArgumentException(e);
		}
		sqlSessionFactory = new SqlSessionFactoryBuilder().build(inputStream);
	}
	
	// 트레이너 프로필 조회
	public TrainerDTO getTrainerById(String trainerId) {
		SqlSession sqlSession = sqlSessionFactory.openSession();
		try {
			return sqlSession.getMapper(TrainerMapper.class).selectTrainerById(trainerId);
		} finally {
			sqlSession.close();
		}
	}
	
	// 트레이너 프로필 수정
	public int updateTrainerProfile(TrainerDTO trainer) {
		SqlSession sqlSession = sqlSessionFactory.openSession();
		try {
			int result = sqlSession.getMapper(TrainerMapper.class).updateTrainerProfile(trainer);
			if (result > 0) {
				sqlSession.commit();
			}
			return result;
		} catch (Exception e) {
			sqlSession.rollback();
			e.printStackTrace();
		} finally {
			sqlSession.close();
		}
		return 0;
	}
	
	public TrainerDTO getTrainerByMemberId(String memberId) {
		SqlSession sqlSession = sqlSessionFactory.openSession();
		try {
			return sqlSession.getMapper(TrainerMapper.class).selectTrainerByMemberId(memberId);
		} finally {
			sqlSession.close();
		}
	}
}
