package model.dao.mybatis;

import java.io.IOException;
import java.io.InputStream;

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import model.dao.mybatis.mapper.MainMapper;
import model.dao.mybatis.mapper.RoutineMapper;

public class MainRepository {
	private SqlSessionFactory sqlSessionFactory;
	
	public MainRepository() {
		String resource = "mybatis/mybatis-config.xml";
		InputStream inputStream;
		try {
			inputStream = Resources.getResourceAsStream(resource);
		} catch (IOException e) {
			throw new IllegalArgumentException(e);
		}
		sqlSessionFactory = new SqlSessionFactoryBuilder().build(inputStream);
	}
	
	public int getPtMemberCount(String trainerId) {
		SqlSession sqlSession = sqlSessionFactory.openSession();
		try {
			return sqlSession.getMapper(MainMapper.class).selectPtMemberCount(trainerId);
		} finally {
			sqlSession.close();
		}
	}
	
	public int getCountWithoutAnyRoutine(String trainerId) {
		SqlSession sqlSession = sqlSessionFactory.openSession();
		try {
			return sqlSession.getMapper(RoutineMapper.class).getCountWithoutAnyRoutine(trainerId);
		} finally {
			sqlSession.close();
		}
	}
} 
